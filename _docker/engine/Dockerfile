FROM docker.io/ubuntu:22.04
MAINTAINER Viktor Horvath <reaction.engine.sup@gmail.com>

ENV MYSQL_PASSWORD=reaction123

# create folders for the reaction components
RUN mkdir /local && \
    mkdir /local/reaction && \
    mkdir /local/reaction/install && \
    mkdir /local/reaction/install/engine && \
    mkdir /local/reaction/engine && \
    mkdir /local/reaction/engine/log

# update the repositories and install vim, wget, unzip, sudo amd curl
RUN apt-get update -y && \
    apt-get install -y vim wget unzip curl sudo

# install sudo && change the pwd of root
RUN echo root:root | chpasswd

#############################################################################
#                   1. install engine
#############################################################################
# installing jdk
RUN apt-get -y install openjdk-17-jdk

# install Oracle client
RUN apt-get -y install libaio1
RUN wget https://bitbucket.org/ric_flair_wcw/reaction-storage-v1_2/downloads/oracle-instantclient12.2-basic-12.2.0.1.0-1.x86_64.rpm -P /local/reaction/install/management_app
RUN apt-get -y install alien && \
    alien -i /local/reaction/install/management_app/oracle-instantclient12.2-basic-12.2.0.1.0-1.x86_64.rpm

# creating Linux user for Tomcat
RUN groupadd tomcat && \
    useradd -s /bin/false -g tomcat -d /opt/tomcat tomcat
# getting the ZIP and unzip it
RUN wget https://archive.apache.org/dist/tomcat/tomcat-9/v9.0.55/bin/apache-tomcat-9.0.55.tar.gz -P /tmp/ && \
    mkdir /opt/tomcat && \
    tar xzvf /tmp/apache-tomcat-9.0.55.tar.gz -C /opt/tomcat --strip-components=1
# setting the permissions
RUN chgrp -R tomcat /opt/tomcat && \
    chmod -R g+r /opt/tomcat/conf && chmod g+x /opt/tomcat/conf && \
    chown -R tomcat:tomcat /opt/tomcat
# setting write permission to /local/reaction/engine/log for tomcat user and root group
RUN chown -R tomcat:tomcat /local/reaction/engine/log && \
    chmod g+w /local/reaction/engine/log

# downloading the WAR, config file, log config file
RUN wget https://bitbucket.org/ric_flair_wcw/reaction-storage-v1_2/downloads/reaction-engine-tomcat-1.2.war -P /local/reaction/install/engine
RUN wget https://bitbucket.org/ric_flair_wcw/reaction-storage-v1_2/downloads/reaction-engine-config-1.2.zip -P /local/reaction/install/engine
RUN unzip /local/reaction/install/engine/reaction-engine-config-1.2.zip -d /local/reaction/engine

# copying the WAR file to tomcat/webapps
RUN mv /local/reaction/install/engine/reaction-engine-tomcat-1.2.war /local/reaction/install/engine/reaction-engine.war && \
    chmod a+w /local/reaction/install/engine/reaction-engine.war && \
    chown tomcat:tomcat /local/reaction/install/engine/reaction-engine.war && \
    mv /local/reaction/install/engine/reaction-engine.war /opt/tomcat/webapps
# setting the starting parameter of reaction engine to tomcat (altering /opt/tomcat/bin/setenv.sh)
RUN touch /opt/tomcat/bin/setenv.sh && \
    echo 'CATALINA_OPTS="-Dspring.profiles.active=threadPool -Dspring.config.location=/local/reaction/engine/reaction-engine-application.yml -Dreaction.logback.config=/local/reaction/engine/logback-include.xml"' >> /opt/tomcat/bin/setenv.sh && \
    chmod a+x /opt/tomcat/bin/setenv.sh
# altering the reaction engine config file (setting the location of the credentials file)
RUN sed -i "s|credentials_file: file:/local/reaction/engine/security/credentials|credentials_file: file:/local/reaction/engine/credentials|g" /local/reaction/engine/reaction-engine-application.yml
# setting the log file location
RUN sed -i "s|<file>reaction-engine.log</file>|<file>/local/reaction/engine/log/reaction-engine.log</file>|g" /local/reaction/engine/logback-include.xml
# copying the credentials for authentication
COPY files/credentials /local/reaction/engine/
# setting the correct JDBC URL to the Docker MariaDB container
RUN sed -i "s|url: jdbc:mysql://localhost:3306/reactionStore?autoReconnect=true|url: jdbc:mysql://mariadb:3306/reactionstore?autoReconnect=true|g" /local/reaction/engine/reaction-engine-application.yml
RUN sed -i "s|password: reaction|password: ${MYSQL_PASSWORD}|g" /local/reaction/engine/reaction-engine-application.yml
# setting the correct endpoint to the Docker management app container
RUN sed -i "s|endpoint: http://localhost:7000|endpoint: http://management_app:80|g" /local/reaction/engine/reaction-engine-application.yml
RUN sed -i "s|key_file: file:/home/vikhor/work/reaction/src/reaction/management_app/management_app/password_encryption.key|key_file: file:/local/reaction/engine/password_encryption.key|g" /local/reaction/engine/reaction-engine-application.yml

# cleaning up
RUN rm -rf /local/reaction/install && \
    apt-get remove -y alien && \
    rm -f /tmp/apache-tomcat-9.0.55.tar.gz

HEALTHCHECK --interval=10s --retries=10 CMD curl --fail curl --fail http://localhost:8080/reaction-engine/status

CMD ["sudo", "-u", "tomcat", "/opt/tomcat/bin/catalina.sh", "run"]

EXPOSE 8080 8443
