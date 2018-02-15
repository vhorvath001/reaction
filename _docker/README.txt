
docker build --build-arg  http_proxy=http://proxy.adnovum.hu:3128 --build-arg  https_proxy=http://proxy.adnovum.hu:3128 -t reaction/ubuntu:v1 .

docker run -u reaction -e http_proxy=http://proxy.adnovum.hu:3128 -e  https_proxy=http://proxy.adnovum.hu:3128 -it reaction/ubuntu:v1 /bin/bash

start the services in the docker image with the following command:
/local/reaction/start_reaction_services.sh