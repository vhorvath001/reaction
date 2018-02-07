
docker build --build-arg DATABASE_ROOT_PASSW='changeme123' --build-arg  http_proxy=http://proxy.adnovum.hu:3128 --build-arg  https_proxy=http://proxy.adnovum.hu:3128 -t reaction/ubuntu:v1 .

docker run -u reaction -e http_proxy=http://proxy.adnovum.hu:3128 -e  https_proxy=http://proxy.adnovum.hu:3128 -it reaction/ubuntu:v1 /bin/bash

start the services in the docker image with the following command:
echo reaction | sudo --stdin service mysql start && sudo service apache2 start && sudo /opt/tomcat/bin/startup.sh && echo "Sleeping for 20 sec in order to give time Reaction Engine to start" && sleep 20 && sudo /local/reaction/worker/manage_reader.sh start && sudo /local/reaction/worker/manage_executor.sh start