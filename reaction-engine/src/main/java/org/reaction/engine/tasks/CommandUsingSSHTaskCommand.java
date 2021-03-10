package org.reaction.engine.tasks;

import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import lombok.ToString;
import org.reaction.common.contants.EventStatusEnum;
import org.reaction.common.domain.EventLife;
import org.reaction.common.domain.task.CommandUsingSSHTask;
import org.reaction.common.domain.task.SuperTask;
import org.reaction.common.exception.ReactionExecutionFlowException;
import org.reaction.common.exception.ReactionRuntimeException;
import org.reaction.common.queue.LimitedList;
import org.reaction.engine.errors.ErrorHandler;
import org.reaction.engine.persistence.service.CommandsToBeExecutedService;
import org.reaction.engine.persistence.service.EventLifeService;
import org.reaction.engine.persistence.service.EventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Base64;
import java.util.Calendar;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


@ToString(exclude = {"commandsToBeExecutedService", "eventLifeService", "eventService", "executorCommandUsingSSH", "errorHandler", "jsch", "encryptionKeyFile"})
public class CommandUsingSSHTaskCommand extends SuperNextCommand {


	private static final Logger LOGGER = LoggerFactory.getLogger(CommandUsingSSHTaskCommand.class);
	private static final String REG_EXP_HOST = ".+\\:[0-9]+$";
	private static final int DEFAULT_SSH_PORT = 22;

	private CommandUsingSSHTask commandUsingSSHTask;

	@Autowired
	private CommandsToBeExecutedService commandsToBeExecutedService;
	@Autowired
	private EventLifeService eventLifeService;
	@Autowired
	private EventService eventService;
	@Autowired
    private ThreadPoolTaskExecutor executorCommandUsingSSH;
	@Autowired
	private ErrorHandler errorHandler;
	@Autowired
	private JSch jsch;
	@Value("${reaction.security.password_encryption.key_file}")
	private String encryptionKeyFile;

	public CommandUsingSSHTaskCommand(CommandUsingSSHTask commandUsingSSHTask) {
		this.commandUsingSSHTask = commandUsingSSHTask;
	}
	
	
	@Override
	protected void _execute(EventLife eventLife) throws ReactionExecutionFlowException {
		LOGGER.info("Executing the command using SSH in a separate thread...");
		try {
			executorCommandUsingSSH.execute(() -> this.internalExecute(eventLife));
		} catch(Exception e) {
			errorHandler.handleErrorInCommand(eventLife, e);
		}
	}


	void internalExecute(EventLife eventLife) {
		LOGGER.info ("\n+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++"+
		             "\n  COMMAND EXECUTION: Executing an COMMAND_USING_SSH command\n{}"+
		             "\n+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++", eventLife);
		try {
			checkCommandProperties();

			updateStatusExecutionStarted(eventLife);
			// 1st element is the extracted value, the 2nd is the full output, the 3rd is if it was successful
			Object[] result = executeCommandUsingSSH();
			if ((boolean) result[3]) {
				updateStatusFinished(eventLife, (String) result[0], (String) result[1], (boolean) result[3]);
			} else {
				saveOutput(eventLife, (String) result[1]);
				throw new ReactionExecutionFlowException((String) result[2]);
			}

			next(null);
		} catch(Exception e) {
			errorHandler.handleErrorInCommand(eventLife, e);
		}
	}


	private Object[] executeCommandUsingSSH() throws ReactionExecutionFlowException {
		String host = getHost(commandUsingSSHTask.getHost());
		int port = getPort(commandUsingSSHTask.getHost());
		String username = commandUsingSSHTask.getOsUser();
		String password = decrypt(commandUsingSSHTask.getOsPassword());
		String command = commandUsingSSHTask.getCommand();
		String outputPattern = commandUsingSSHTask.getOutputPattern();
		try {
			return viaSSH(host, port, username, password, command, outputPattern);
		} catch (JSchException | IOException e) {
			throw new ReactionExecutionFlowException("Exception occurred when trying to execute a command using SSH! - " + e.getLocalizedMessage(), e);
		}
	}

	// from https://github.com/ijl20/python_java_crypto/blob/master/java/AESCrypt.java
	private String decrypt(String osPassword) throws ReactionExecutionFlowException {
		try {
			byte[] cipherbytes = Base64.getDecoder().decode(osPassword);
			byte[] initVector = Arrays.copyOfRange(cipherbytes, 0, 16);
			byte[] messagebytes = Arrays.copyOfRange(cipherbytes, 16, cipherbytes.length);

			IvParameterSpec iv = new IvParameterSpec(initVector);
			SecretKeySpec skeySpec = new SecretKeySpec(getKeyForPasswordEncryption().getBytes("UTF-8"), "AES");

			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
			cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv);

			byte[] byte_array = cipher.doFinal(messagebytes);

			return new String(byte_array, StandardCharsets.UTF_8);
		} catch(NoSuchPaddingException | NoSuchAlgorithmException | InvalidAlgorithmParameterException | InvalidKeyException | BadPaddingException | IllegalBlockSizeException | IOException e) {
			throw new ReactionExecutionFlowException("Exception occurred when trying to decrypt the password of the OS user to execute a command using SSH!", e);
		}
	}

	private int getPort(String host) {
		if (host.matches(REG_EXP_HOST)) {
			return Integer.parseInt(host.substring(host.lastIndexOf(":")+1));
		} else {
			return DEFAULT_SSH_PORT;
		}

	}

	private String getHost(String host) {
		if (host.matches(REG_EXP_HOST)) {
			return host.substring(0, host.lastIndexOf(":"));
		} else {
			return host;
		}
	}


	private Object[] viaSSH(String host, int port, String username, String password, String command, String outputPattern) throws JSchException, IOException {
		Session session = null;
		ChannelExec channel = null;

		try {
			session = jsch.getSession(username, host, port);
			session.setPassword(password.getBytes(StandardCharsets.UTF_8));
			session.setConfig("StrictHostKeyChecking", "no");
			session.connect();

			channel = (ChannelExec) session.openChannel("exec");  // session.openChannel("shell");
			// adding ;echo $? at the end of the command to retrieve the exit status
			channel.setCommand((command + "; echo $?").getBytes(StandardCharsets.UTF_8));
			BufferedReader inputReader = new BufferedReader(new InputStreamReader(channel.getInputStream()));
			BufferedReader errorReader = new BufferedReader(new InputStreamReader(channel.getErrStream()));
			channel.connect();

			return extractOutputValue(channel, inputReader, errorReader, outputPattern);
		} finally {
			if (session != null) {
				session.disconnect();
			}
			if (channel != null) {
				channel.disconnect();
			}
		}
	}

	private Object[] extractOutputValue(ChannelExec channel, BufferedReader inputReader, BufferedReader errorReader, String outputPattern) throws IOException {
		Object[] result = new Object[4];
		Pattern pattern = Pattern.compile(outputPattern);
		String line;
		String extractedOutput = null;
		LimitedList<String> limitedQueueInput = new LimitedList<>(15);
		String exitStatus = null;
		// TODO it can be an infinite loop...
		while (true) {
			while ((line = inputReader.readLine()) != null) {
				limitedQueueInput.add(line);
				if (StringUtils.isEmpty(outputPattern)) {
					extractedOutput = line;
				} else {
					Matcher matcher = pattern.matcher(line);
					if (matcher.find()) {
						extractedOutput = matcher.group("VALUETOBEEXTRACTED");
					}
				}
				exitStatus = line;
			}
			if (channel.isClosed()){
				break;
			}
			try{Thread.sleep(100);}catch(Exception ee){}
		}
		LOGGER.debug("limitedQueueInput: {}", limitedQueueInput.stream().collect(Collectors.joining("\n")));

		LimitedList<String> limitedQueueError = new LimitedList<>(15);
		// TODO it can be an infinite loop...
		while(true){
			while ((line = errorReader.readLine()) != null) {
				limitedQueueError.add(line);
			}
			if (channel.isClosed()){
				break;
			}
			try{Thread.sleep(100);}catch(Exception ee){}
		}
		LOGGER.debug("limitedQueueError: {}", limitedQueueError.stream().collect(Collectors.joining("\n")));
		LOGGER.debug("exit-status: {}", channel.getExitStatus());

		result[0] = extractedOutput;
		result[1] = limitedQueueInput.stream().collect(Collectors.joining("\n"));
		result[2] = limitedQueueError.stream().collect(Collectors.joining("\n"));
		result[3] = exitStatus.equals("0");
		return result;
	}

	private void updateStatusFinished(EventLife eventLife, String extractedValue, String fullOutput, boolean successful) {
		eventLife.setEventDate(Calendar.getInstance());
		eventLife.setEventStatus(EventStatusEnum.FINISHED);
		eventLife.setOutput(fullOutput);
		eventLife.setExtractedValue(extractedValue);
		eventLife.setExtCommandSuccesful(successful);
		eventLife.addToHistory();
		EventLife savedEventLife = eventLifeService.save(eventLife);
		LOGGER.debug("The EvenLife is updated: {}", savedEventLife);
	}

	private void saveOutput(EventLife eventLife, String fullOutput) {
		eventLife.setOutput(fullOutput);
		EventLife savedEventLife = eventLifeService.save(eventLife);
	}


	private void updateStatusExecutionStarted(EventLife eventLife) {
		eventLife.setEventDate(Calendar.getInstance());
		eventLife.setEventStatus(EventStatusEnum.EXECUTION_STARTED);
		eventLife.addToHistory();
		EventLife savedEventLife = eventLifeService.save(eventLife);
		LOGGER.debug("The EvenLife is updated: {}", savedEventLife);
	}


	private void checkCommandProperties() {
		if (StringUtils.isEmpty(commandUsingSSHTask.getCommand())) {
			throw new ReactionRuntimeException("Command of the COMMAND_USING_SSH task is not defined!");
		}
		if (StringUtils.isEmpty(commandUsingSSHTask.getHost())) {
			throw new ReactionRuntimeException("Host of the COMMAND_USING_SSH task is not defined!");
		}
		if (StringUtils.isEmpty(commandUsingSSHTask.getOsUser())) {
			throw new ReactionRuntimeException("OS user of the COMMAND_USING_SSH task is not defined!");
		}
		if (StringUtils.isEmpty(commandUsingSSHTask.getOsPassword())) {
			throw new ReactionRuntimeException("OS password of the COMMAND_USING_SSH task is not defined!");
		}
	}

	public String getKeyForPasswordEncryption() throws IOException {
		return StreamUtils.copyToString(new FileInputStream(encryptionKeyFile), Charset.defaultCharset());
	}

	@Override
	public SuperTask getSuperTask() {
		return commandUsingSSHTask;
	}

		
}