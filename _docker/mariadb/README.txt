docker build --build-arg http_proxy=http://proxy.adnovum.hu:3128 --build-arg  https_proxy=http://proxy.adnovum.hu:3128 -t reactionengine/mariadb:1.1 -t reactionengine/mariadb:latest .

docker run -d reactionengine/mariadb:1.1


docker network list
docker inspect bridge
