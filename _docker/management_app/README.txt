Building
    docker build --build-arg http_proxy=http://proxy.adnovum.hu:3128 --build-arg  https_proxy=http://proxy.adnovum.hu:3128 -t reactionengine/management_app:1.1 -t reactionengine/management_app:latest .
Running
    docker run -u reaction -e http_proxy=http://proxy.adnovum.hu:3128 -e  https_proxy=http://proxy.adnovum.hu:3128 -it reactionengine/management_app:1.1 /bin/bash
    
the Docker image
--------------------
Management app config file:                         /local/reaction/management_app/management_app/settings_reaction.py
Start apache2:                                      sudo service apache2 start
Apache2 log file location:                          /var/log/apache2/
Management app config file location:                /local/reaction/management_app_log/
