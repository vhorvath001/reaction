@ECHO OFF

SET NAME=reaction-worker-reader-daemon
SET DESC="Reaction Reader Daemon service"

SET BASE_FOLDER=c:/work/reaction/src/reaction/worker/etc

REM The path to the folder containing the java runtime
REM SET JAVA_HOME="/usr/lib/jvm/java-oracle"

REM Our classpath including our jar file and the Apache Commons Daemon library
SET LIB_PATH=%BASE_FOLDER%/lib
SET CLASS_PATH=
FOR /R ./lib %%a in (*.jar) DO CALL :AddToPath %%a

REM The fully qualified name of the class to execute
SET CLASS=org.reaction.worker.DaemonLauncer

REM Log path
SET LOG_PATH=%BASE_FOLDER%/logs
REM System.out writes to this file...
SET LOG_OUT=%LOG_PATH%/%NAME%.out
REM System.err writes to this file...
SET LOG_ERROR=%LOG_PATH%/%NAME%.err

REM The path to Jsvc
SET EXEC=%BASE_FOLDER%/prunsrv.exe

SET JVM_OPTIONS=-Dapp.home=%LIB_PATH%/..

REM Service startup mode can be either auto or manual
SET STARTUP_MODE=manual

REM for details see at https://commons.apache.org/proper/commons-daemon/procrun.html
IF "%1" == "install" (
	REM Install the service 
	ECHO "Installing the reaction worker service"
	%EXEC% install %NAME% --Install=%EXEC% --DisplayName=%NAME% --Jvm=auto --StartMode=jvm --StartClass=%CLASS% --StartMethod=startWindowService --StartParams=reader --StopMode=jvm --StopClass=org.reaction.worker.DaemonLauncer --StopMethod=stopWindowService --StopParams=reader --LogPrefix=%NAME% --LogPath="%LOG_PATH%" --StdError="%LOG_ERROR%" --StdOutput="%LOG_OUT%" --Classpath=%CLASS_PATH% --JavaHome=%JAVA_HOME% --Startup=%STARTUP_MODE% ++JvmOptions=%JVM_OPTIONS%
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
	ECHO "Usage: manage_reader.bat {install|deinstall|start|stop}"
)
GOTO :EOF

:AddToPath
SET CLASS_PATH=%1;%CLASS_PATH%
GOTO :EOF




jsvc_exec()
{
    #$EXEC -debug -home $JAVA_HOME -cp $CLASS_PATH -user $USER -outfile $LOG_OUT -errfile $LOG_ERR -wait 10 -pidfile $PID $1 $CLASS "reader"
	$EXEC -home $JAVA_HOME -cp $CLASS_PATH -user $USER -outfile $LOG_OUT -errfile $LOG_ERR -wait 10 -pidfile $PID $1 $CLASS "reader"
}

# check the first argument (start/stop/restart/status)
case "$1" in
    start)
        echo "Starting the $DESC..."
        # Start the service
        jsvc_exec "" "$2"
        if [ $? -eq 0 ]; then
            echo "The $DESC has started."
        else
            echo "The $DESC has NOT started successfully!"
        fi
    ;;
    stop)
        if [ -f "$PID" ]; then
            echo "Stopping the $DESC..."
            # Stop the service
            jsvc_exec "-stop" "$2"
            if [ $? -eq 0 ]; then
                echo "The $DESC has stopped."
            else
                echo "The $DESC has NOT stopped successfully!"
            fi
        else
            echo "Daemon not running, no action taken"
            exit 1
        fi
    ;;
    restart)
        if [ -f "$PID" ]; then
            echo "Restarting the $DESC..."
            # Stop the service
            jsvc_exec "-stop"
            if [ $? -eq 0 ]; then
                # Start the service
                jsvc_exec
                if [ $? -eq 0 ]; then
                    echo "The $DESC has restarted."
                else
                    echo "The $DESC has NOT restarted successfully!"
                fi
            else
                echo "The $DESC has NOT stopped successfully!"
            fi
        else
            echo "Daemon not running, no action taken"
            exit 1
        fi
    ;;
    status)
        if [ -f "$PID" ]; then
            echo "The $DESC is running"
        else
            echo "The $DESC is NOT running"
        fi
    ;;
    *)
    echo "Usage: /etc/init.d/$NAME {start|stop|restart|status}" >&2
    exit 3
    ;;
esac
