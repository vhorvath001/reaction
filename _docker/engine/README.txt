Building
    docker build --build-arg http_proxy=http://proxy.adnovum.hu:3128 --build-arg  https_proxy=http://proxy.adnovum.hu:3128 -t reactionengine/engine:1.1 -t reactionengine/engine:latest .
Running
	docker run -d reactionengine/engine:1.1
    
the Docker image
--------------------
Tomcat version:                                     9.0.8
The engine's log file location:                     /local/reaction/engine/log/reaction-engine.log
Starting the Tomcat:                                /opt/tomcat/logs/catalina.sh run
The engine's config files location:                 /local/reaction/engine
Tomcat log file location:                           /opt/tomcat/logs/catalina.out
