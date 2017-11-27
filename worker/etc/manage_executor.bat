@ECHO OFF
	
REM ########################################################################################################
REM ##################################### VALUES TO BE CHANGED #############################################
REM ########################################################################################################

REM The folder where the worker resides
SET BASE_FOLDER=c:/work/reaction/src/reaction/worker/etc

REM The path to the folder containing the java runtime
REM SET JAVA_HOME=c:/Program Files/Java/jdk1.8.0_111/jre

REM The name of the host that is used in the execution flows
SET HOST=ADNLT653

REM ########################################################################################################
REM ############################ VALUES THAT DON'T NEED TO BE CHANGED ######################################
REM ########################################################################################################

SET NAME=reaction-worker-executor-daemon-%HOST%
SET DESC="Reaction Executor Daemon service - %HOST%"

REM Our classpath including our jar file and the Apache Commons Daemon library
SET LIB_PATH=%BASE_FOLDER%/lib
SET CLASS_PATH=
FOR /R ./lib %%a in (*.jar) DO CALL :AddToPath %%a
SET CLASS_PATH=%CLASS_PATH%;%BASE_FOLDER%/conf

REM The fully qualified name of the class to execute
SET CLASS=org.reaction.worker.DaemonLauncer

REM Log path
SET LOG_PATH=%BASE_FOLDER%/logs
REM System.out writes to this file...
SET LOG_OUT=%LOG_PATH%/%NAME%.out
REM System.err writes to this file...
SET LOG_ERROR=%LOG_PATH%/%NAME%.err

REM The path to Jsvc
REM   Note: if the exe is put into a subfolder (e.g. bin/) then the logs folder will be created in that subfolder...
SET EXEC=%BASE_FOLDER%/prunsrv.exe

REM Service startup mode can be either auto or manual
SET STARTUP_MODE=manual

REM For JMX: https://stackoverflow.com/questions/856881/how-to-activate-jmx-on-my-jvm-for-access-with-jconsole

REM for details see at https://commons.apache.org/proper/commons-daemon/procrun.html
IF "%1" == "install" (
	REM Install the service 
	ECHO "Installing the reaction worker service"
	REM %EXEC% install %NAME% --Install=%EXEC% --DisplayName=%NAME% --Jvm=auto --StartMode=jvm --StartClass=%CLASS% --StartMethod=startWindowService --StartParams=executor --StopMode=jvm --StopClass=org.reaction.worker.DaemonLauncer --StopMethod=stopWindowService --StopParams=executor ++Environment="BASE_FOLDER=%BASE_FOLDER%" --JvmOptions="-Dapp.home=%LIB_PATH%/..;-Dcom.sun.management.jmxremote=true;-Dcom.sun.management.jmxremote.port=9010;-Dcom.sun.management.jmxremote.local.only=false;-Dcom.sun.management.jmxremote.authenticate=false;-Dcom.sun.management.jmxremote.ssl=false;-Djava.rmi.server.hostname=127.0.0.1" --LogPrefix=%NAME% --LogPath="%LOG_PATH%" --StdError="%LOG_ERROR%" --StdOutput="%LOG_OUT%" --Classpath=%CLASS_PATH% --JavaHome=%JAVA_HOME% --Startup=%STARTUP_MODE%
	%EXEC% install %NAME% --Install=%EXEC% --DisplayName=%NAME% --Jvm=auto --StartMode=jvm --StartClass=%CLASS% --StartMethod=startWindowService --StartParams=executor --StopMode=jvm --StopClass=org.reaction.worker.DaemonLauncer --StopMethod=stopWindowService --StopParams=executor ++Environment="BASE_FOLDER=%BASE_FOLDER%" --JvmOptions="-Dapp.home=%LIB_PATH%/.." --LogPrefix=%NAME% --LogPath="%LOG_PATH%" --StdError="%LOG_ERROR%" --StdOutput="%LOG_OUT%" --Classpath=%CLASS_PATH% --JavaHome=%JAVA_HOME% --Startup=%STARTUP_MODE%
) ELSE IF "%1" == "deinstall" (
	REM Deinstall the service 
	ECHO "Deleting the reaction worker service"
	%EXEC% delete %NAME%
) ELSE IF "%1" == "start" (
	REM Start the service
	ECHO "Starting the reaction worker service"
	%EXEC% start %NAME%
) ELSE IF "%1" == "stop" (
	REM Stop the service
	ECHO "Stopping the reaction worker service"
	%EXEC% stop %NAME%
) ELSE (
	ECHO "Usage: manage_executor.bat {install|deinstall|start|stop}"
)
GOTO :EOF

:AddToPath
SET CLASS_PATH=%1;%CLASS_PATH%
GOTO :EOF