#! /bin/sh
#  /etc/init.d/reaction-daemon

### BEGIN INIT INFO
# Provides:          mydaemon
# Required-Start:    $remote_fs $syslog
# Required-Stop:     $remote_fs $syslog
# Short-Description: Starts the MyDaemon service
# Description:       This file is used to start the daemon
#                    and should be placed in /etc/init.d
### END INIT INFO

NAME="reaction-worker-daemon"
DESC="Reaction Daemon service"

# The path to Jsvc
EXEC="/usr/bin/jsvc"

# The path to the folder containing the java runtime
JAVA_HOME="/usr/lib/jvm/java-oracle"

# Our classpath including our jar file and the Apache Commons Daemon library
LIB_PATH="./lib"
CLASS_PATH="$(echo "$LIB_PATH"/*.jar | tr ' ' ':')"

# The fully qualified name of the class to execute
CLASS="org.reaction.worker.DaemonLauncer"

# Any command line arguments to be passed to the our Java Daemon implementations init() method
#ARGS="myArg1 myArg2 myArg3"

#The user to run the daemon as
USER="root"

# The file that will contain our process identification number (pid) for other scripts/programs that need to access it.
PID="/var/run/$NAME.pid"

# System.out writes to this file...
LOG_OUT="/home/vikhor/work/reaction/src/git/reaction/worker/etc/logs/$NAME.out"

# System.err writes to this file...
LOG_ERR="/home/vikhor/work/reaction/src/git/reaction/worker/etc/logs/$NAME.err"

jsvc_exec()
{
	echo $EXEC -home $JAVA_HOME -cp $CLASS_PATH -user $USER -outfile $LOG_OUT -errfile $LOG_ERR -pidfile $PID $1 $CLASS $ARGS
    $EXEC -debug -home $JAVA_HOME -cp $CLASS_PATH -user $USER -outfile $LOG_OUT -errfile $LOG_ERR -pidfile $PID $1 $CLASS $ARGS
}

case "$1" in
    start)
        echo "Starting the $DESC..."
        # Start the service
        jsvc_exec
		if [ $? -eq 0 ]; then
            echo "The $DESC has started."
		fi
    ;;
    stop)
		if [ -f "$PID" ]; then
            echo "Stopping the $DESC..."
            # Stop the service
            jsvc_exec "-stop"
    		if [ $? -eq 0 ]; then
            	echo "The $DESC has stopped."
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
				fi
			fi
        else
            echo "Daemon not running, no action taken"
            exit 1
        fi
            ;;
    *)
    echo "Usage: /etc/init.d/$NAME {start|stop|restart}" >&2
    exit 3
    ;;
esac
