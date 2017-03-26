@ECHO OFF

SET NAME=reaction-worker-executor-daemon
SET DESC="Reaction Executor Daemon service"

REM The path to Jsvc
REM see http://stackoverflow.com/questions/15543053/prunsrv-exe-service-not-starting-up/22093622#22093622
SET EXEC="c:/work/reaction/git/reaction/worker/etc/bin/reaction-worker-executor-daemon.exe"

REM The path to the folder containing the java runtime
SET JAVA_HOME="c:/Program Files/Java/jdk1.8.0_111/jre"

REM Our classpath including our jar file and the Apache Commons Daemon library
SET LIB_PATH="c:/work/reaction/git/reaction/worker/etc/lib"
SET CLASS_PATH=
FOR /R ./lib %%a in (*.jar) DO CALL :AddToPath %%a

REM The fully qualified name of the class to execute
SET CLASS=org.reaction.worker.DaemonLauncer

REM Log path
SET LOG_PATH=c:/work/reaction/git/reaction/worker/etc/logs
REM System.out writes to this file...
SET LOG_OUT=%LOG_PATH%/%NAME%.out
REM System.err writes to this file...
SET LOG_ERROR=%LOG_PATH%/%NAME%.err

REM Service startup mode can be either auto or manual
SET STARTUP_MODE=manual


REM for details see at https://commons.apache.org/proper/commons-daemon/procrun.html
IF "%1" == "install" (
	REM Install the service 
	ECHO Installing the reaction worker service
	%EXEC% install %NAME% --Install=%EXEC% --DisplayName=%NAME% --Jvm="c:\Program Files\Java\jre1.8.0_111\bin\server\jvm.dll" --StartMode=jvm --StartClass=org.reaction.worker.DaemonLauncer --StartMethod=startWindowService --StartParams=executor --StopMode=jvm --StopClass=org.reaction.worker.DaemonLauncer --StopMethod=stopWindowService --StopParams=executor --LogPrefix=%NAME% --LogPath="%LOG_PATH%" --StdError="%LOG_ERROR%" --StdOutput="%LOG_OUT%" --Classpath=%CLASS_PATH% --JavaHome=%JAVA_HOME% --Startup=%STARTUP_MODE%
) ELSE IF "%1" == "deinstall" (
	REM Deinstall the service 
	ECHO Deleting the reaction worker service
	%EXEC% delete %NAME%
) ELSE IF "%1" == "start" (
	REM Start the service

	%EXEC% start %NAME%
) ELSE IF "%1" == "stop" (
	REM Stop the service
	ECHO Stopping the reaction worker service
	%EXEC% stop %NAME%
) ELSE (
	ECHO Usage: manage_executor.bat {install|deinstall|start|stop}
)
GOTO :EOF

:AddToPath
SET CLASS_PATH=%1;%CLASS_PATH%
GOTO :EOF