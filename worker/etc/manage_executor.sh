#! /bin/sh
#  /etc/init.d/reaction-worker-executor-daemon

# ########################################################################################################
# ##################################### VALUES TO BE CHANGED #############################################
# ########################################################################################################

# The path to Jsvc
EXEC=/usr/bin/jsvc

# The folder where the worker resides
export BASE_FOLDER=/local/vikhor/reaction/worker/ADNLT653

# The path to the folder containing the java runtime
JAVA_HOME=/usr/lib/jvm/java-oracle

# The user to run the daemon as
USER=root

# The name of the host that is used in the execution flows
HOST=ADNLT653

# ########################################################################################################
# ############################ VALUES THAT DON'T NEED TO BE CHANGED ######################################
# ########################################################################################################

NAME=reaction-worker-executor-daemon-$HOST
DESC="Reaction Executor Daemon service - $HOST"

# Our classpath including our jar file and the Apache Commons Daemon library
LIB_PATH=$BASE_FOLDER/lib
CLASS_PATH="$(echo "$LIB_PATH"/*.jar | tr ' ' ':')"
CLASS_PATH=$CLASS_PATH:$BASE_FOLDER/conf

# The fully qualified name of the class to execute
CLASS=org.reaction.worker.DaemonLauncer

# The file that will contain our process identification number (pid) for other scripts/programs that need to access it.
PID_FILE=/var/run/$NAME.pid
if [ -f "$PID_FILE" ]; then
    PID="$(sudo cat $PID_FILE)"
fi

# System.out writes to this file...
LOG_OUT=$BASE_FOLDER/logs/$NAME.out

# System.err writes to this file...
LOG_ERR=$BASE_FOLDER/logs/$NAME.err

jsvc_exec()
{
    $EXEC -Xss2m -home $JAVA_HOME -cp $CLASS_PATH -user $USER -outfile $LOG_OUT -errfile $LOG_ERR -wait 10 -pidfile $PID_FILE $1 $CLASS "executor"
}

# check the first argument (start/stop/restart/status)
case "$1" in
    start)
        if [ -f "$PID_FILE" ]; then
            echo "The $DESC is running already, no action taken."
        else
            echo "Starting the $DESC..."
            # Start the service
            jsvc_exec "" "$2"
            if [ $? -eq 0 ]; then
                echo "The $DESC has started."
            else
                echo "The $DESC has NOT started successfully!"
            fi
        fi
    ;;
    stop)
        if [ -f "$PID_FILE" ]; then
            echo "Stopping the $DESC..."
            # Stop the service
            jsvc_exec "-stop" "$2"
            if [ $? -eq 0 ]; then
                echo "The $DESC has stopped."
            else
                echo "The $DESC has NOT stopped successfully!"
            fi
        else
            echo "The $DESC is not running, no action taken."
            exit 1
        fi
    ;;
    restart)
        if [ -f "$PID_FILE" ]; then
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
            echo "The $DESC is not running, no action taken."
            exit 1
        fi
    ;;
    status)
        if [ -f "$PID_FILE" ]; then
            echo "The $DESC is running (PID=$PID)."
        else
            echo "The $DESC is NOT running."
        fi
    ;;
    *)
    echo "Usage: /etc/init.d/$NAME {start|stop|restart|status}" >&2
    exit 3
    ;;
esac
