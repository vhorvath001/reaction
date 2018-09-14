It is a Docker image (based on Ubunti) that contains all the component of Reaction
  - database: mariadb
  - management app: Apache2, python3
  - engine: Tomcat 8, openjdk 8
  - worker
  
Starting all the services after the docker container started: /local/reaction/start_reaction_services.sh
  


docker build --build-arg  http_proxy=http://proxy.adnovum.hu:3128 --build-arg  https_proxy=http://proxy.adnovum.hu:3128 -t reaction/ubuntu:v1 .

docker run -u reaction -e http_proxy=http://proxy.adnovum.hu:3128 -e  https_proxy=http://proxy.adnovum.hu:3128 -it reaction/ubuntu:v1 /bin/bash

start the services in the docker image with the following command:
/local/reaction/start_reaction_services.sh


######################## install Weblogic to reaction/ubunt image ############################
      http://cemdogan.com/2014/10/07/weblogic-12-1-3-silent-mode-installation/
groupadd wls
useradd -g -m wls wls
passwd wls
su - wls
sudo apt-get update -y && sudo apt-get install openssh-client -y
vi /etc/oraInst.loc        // as root
vi /local/reaction/response.file.rsp         // as root
scp vikhor@192.168.64.158:/home/vikhor/Downloads/fmw_12.2.1.3.0_wls.jar /local/reaction
scp vikhor@192.168.64.158:/home/vikhor/Downloads/jdk-8u161-linux-x64.tar.gz /local/reaction    // as root
mkdir /opt/java
tar -zxf /local/reaction/jdk-8u161-linux-x64.tar.gz -C /opt/java/
su wls
export JAVA_HOME=/opt/java/jdk1.8.0_161
cd /local/reaction
/opt/java/jdk1.8.0_161/bin/java -jar -d64 /local/reaction/fmw_12.2.1.3.0_wls.jar -silent -invPtrLoc /etc/oraInst.loc -responseFile /local/reaction/response.file.rsp
export WL_HOME=/home/wls/12.2.1.3.0/wlserver/
wls@d0b603d369c5:~/12.2.1.3.0$ ./oracle_common/common/bin/commEnv.sh
wls@d0b603d369c5:~/12.2.1.3.0$ ./wlserver/common/bin/wlst.sh
readTemplate('/home/wls/12.2.1.3.0/wlserver/common/templates/wls/wls.jar')
// the WAR is deployed to the AdminServer => the startup arguments have to be added to startWeblogic.sh
