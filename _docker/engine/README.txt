Building
    docker build --build-arg http_proxy=http://proxy.adnovum.hu:3128 --build-arg  https_proxy=http://proxy.adnovum.hu:3128 -t reaction/engine:1.1 -t reaction/engine:latest .
Running
    docker run -u reaction -e http_proxy=http://proxy.adnovum.hu:3128 -e  https_proxy=http://proxy.adnovum.hu:3128 -it reaction/engine:1.1 /bin/bash
    
the Docker image
--------------------
Tomcat version:                                     9.0.8
The engine's log file location:                     /local/reaction/engine/log/reaction-engine.log
Starting the Tomcat:                                sudo /opt/tomcat/bin/startup.sh
The engine's config files location:                 /local/reaction/engine
Starting Tomcat with tomcat user:                   sudo -u tomcat /opt/tomcat/bin/startup.sh
Tomcat log file location:                           /opt/tomcat/logs/catalina.out