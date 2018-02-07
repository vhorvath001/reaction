FROM docker.io/ubuntu:latest
MAINTAINER Viktor Horvath <reaction.engine.sup@gmail.com>

ARG DATABASE_ROOT_PASSW

RUN mkdir /local && mkdir /local/reaction

# create user reaction
RUN useradd -m -p $1$oqsJdAwa$m4W9ArsVZnXIXlru90y/e. reaction
RUN echo reaction:reaction | chpasswd
RUN gpasswd -a reaction sudo

# update the repositories
RUN apt-get update -y

# !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!! don't forget to remove this if ready
RUN apt-get install -y vim

# wget
RUN apt-get install -y wget

# apache2
RUN apt-get install -y apache2 apache2-dev

# sudo && change the pwd of root
RUN apt-get install -y sudo && echo root:rooT1! | chpasswd

# tomcat
RUN apt-get -y install default-jdk && echo "export JAVA_HOME=/usr/lib/jvm/java-8-openjdk-amd64" >> /home/reaction/.bashrc
#RUN apt-get -y install tomcat8 tomcat8-admin
RUN groupadd tomcat && useradd -s /bin/false -g tomcat -d /opt/tomcat tomcat
RUN wget http://apache.mirrors.ionfish.org/tomcat/tomcat-8/v8.5.27/bin/apache-tomcat-8.5.27.tar.gz -P /tmp/ && mkdir /opt/tomcat && tar xzvf /tmp/apache-tomcat-8*tar.gz -C /opt/tomcat --strip-components=1
# set the permissions
RUN cd /opt/tomcat && chgrp -R tomcat /opt/tomcat && chmod -R g+r conf && chmod g+x conf && chown -R tomcat webapps/ work/ temp/ logs/

# mariadb
RUN apt-get install -y mariadb-server
# executing the content of mysql_secure_installation
RUN service mysql start && mysqladmin -u root password "$DATABASE_ROOT_PASSW" \
    && mysql -u root -p"$DATABASE_ROOT_PASSW" -e "UPDATE mysql.user SET Password=PASSWORD('$DATABASE_ROOT_PASSW') WHERE User='root'" \
    && mysql -u root -p"$DATABASE_ROOT_PASSW" -e "DELETE FROM mysql.user WHERE User='root' AND Host NOT IN ('localhost', '127.0.0.1', '::1')" \
    && mysql -u root -p"$DATABASE_ROOT_PASSW" -e "DELETE FROM mysql.user WHERE User=''" \
    && mysql -u root -p"$DATABASE_ROOT_PASSW" -e "DELETE FROM mysql.db WHERE Db='test' OR Db='test\_%'" \
    && mysql -u root -p"$DATABASE_ROOT_PASSW" -e "FLUSH PRIVILEGES"
# set to start automatically
#RUN update-rc.d mysql defaults
# allow remote access and using case-insensitive table names
RUN sed -i 's/bind-address/#bind-address/g' /etc/mysql/mariadb.conf.d/50-server.cnf && sed -i "s/myisam-recover         = BACKUP/myisam-recover          = BACKUP\nlower_case_table_names  = 1/g" /etc/mysql/mariadb.conf.d/50-server.cnf
# Copy the database schema to the /data directory
RUN mkdir /local/reaction/db
COPY init_db.sql /local/reaction/db/init_db.sql
RUN service mysql start && mysql -u root < /local/reaction/db/init_db.sql

# python3
RUN apt-get install -y software-properties-common python-software-properties && add-apt-repository ppa:jonathonf/python-3.6
RUN apt-get update -y && apt-get install -y python3.6
# setting python3.6 to run when python3 is executed
RUN update-alternatives --install /usr/bin/python3 python3 /usr/bin/python3.5 1
RUN update-alternatives --install /usr/bin/python3 python3 /usr/bin/python3.6 2
RUN echo "0" | update-alternatives --config python3
# python3.6-venv
RUN apt-get install -y python3.6-venv
# pip
RUN wget https://bootstrap.pypa.io/get-pip.py && python3 get-pip.py

# creating a virtual environment 
RUN mkdir /local/reaction/environments && cd /local/reaction/environments/ && python3 -m venv reaction-venv

# download the reaction files
#   1. reaction engine
RUN wget https://bitbucket.org/ric_flair_wcw/reaction-storage/downloads/reaction-engine-tomcat-1.0.war -P /local/reaction
RUN mkdir /local/reaction/reaction-engine
RUN wget https://bitbucket.org/ric_flair_wcw/reaction-storage/downloads/reaction-engine-application.yml -P /local/reaction/reaction-engine
RUN wget https://bitbucket.org/ric_flair_wcw/reaction-storage/downloads/logback-include.xml -P /local/reaction/reaction-engine
#   2. worker
RUN wget https://bitbucket.org/ric_flair_wcw/reaction-storage/downloads/worker-1.0.zip -P /local/reaction
#   3. management app GUI
RUN wget https://bitbucket.org/ric_flair_wcw/reaction-storage/downloads/management_app-1.0.zip -P /local/reaction
RUN wget https://bitbucket.org/ric_flair_wcw/reaction-storage/downloads/reaction_mysql.sql -P /local/reaction
RUN wget https://bitbucket.org/ric_flair_wcw/reaction-storage/downloads/requirements.txt -P /local/reaction

# setting up worker
RUN apt-get install -y unzip jsvc
RUN unzip /local/reaction/worker-1.0.zip -d /local/reaction/ && mv /local/reaction/worker-1.0 /local/reaction/worker && chmod a+x /local/reaction/worker/manage_*.sh
RUN sed -i 's/type: CERTIFICATE_BASED/type: CREDENTIAL_BASED/g' /local/reaction/worker/conf/worker.yml && sed -i 's|J_HOME=$JAVA_HOME|J_HOME=/usr/lib/jvm/java-8-openjdk-amd64|g' /local/reaction/worker/manage_reader.sh && sed -i 's|J_HOME=$JAVA_HOME|J_HOME=/usr/lib/jvm/java-8-openjdk-amd64|g' /local/reaction/worker/manage_executor.sh

# setting up management GUI
RUN unzip /local/reaction/management_app-1.0.zip -d /local/reaction/
RUN apt-get install -y python3.6-dev libmysqlclient-dev && apt-get install -y language-pack-en
RUN /bin/bash -c "source /local/reaction/environments/reaction-venv/bin/activate && export LC_ALL=en_US.UTF-8 && export LC_CTYPE=en_US.UTF-8 && pip install -r /local/reaction/requirements.txt"
# mod_wsgi
RUN wget https://github.com/GrahamDumpleton/mod_wsgi/archive/4.5.20.tar.gz -P /tmp && tar -xvzf /tmp/4.5.20.tar.gz -C /tmp
RUN /bin/bash -c "source /local/reaction/environments/reaction-venv/bin/activate" && cd /tmp/mod_wsgi-4.5.20 && ./configure --with-python=/local/reaction/environments/reaction-venv/bin/python --with-apxs=/usr/bin/apxs && /bin/bash -c "make" && /bin/bash -c "make install"
# configure settings_local.py
RUN sed -i "s/'NAME': 'xe'/'NAME': 'reaction_db'/g" /local/reaction/management_app/management_app/settings_local.py && sed -i "s/'ENGINE': 'django.db.backends.oracle'/'ENGINE': 'django.db.backends.mysql'/g" /local/reaction/management_app/management_app/settings_local.py && sed -i "s/'PORT': '1521',/'PORT': '3306','OPTIONS': {'autocommit': False,},/g" /local/reaction/management_app/management_app/settings_local.py && sed -i "s|'filename' : 'reaction_debug.log'|'filename' : '/tmp/reaction_debug.log'|g" /local/reaction/management_app/management_app/settings_local.py
# initializing database
RUN /bin/bash -c "export REACTION_ENVIRONMENT=local && source /local/reaction/environments/reaction-venv/bin/activate && service mysql start && cd /local/reaction/management_app && python manage.py makemigrations admin_system admin_execution_flow admin_errordetector monitoring scheduler common worker_status && python manage.py migrate"
COPY init_tables.sql /local/reaction/init_tables.sql
RUN service mysql start && mysql -h "localhost" -u "reaction" "-preaction" "reaction_db" < "/local/reaction/reaction_mysql.sql" && mysql -h "localhost" -u "reaction" "-preaction" "reaction_db" < "/local/reaction/init_tables.sql"
# configuring apache
COPY 000-default.conf /etc/apache2/sites-available/000-default.conf
RUN echo "ServerName localhost" >> /etc/apache2/apache2.conf && touch /tmp/reaction_debug.log && chmod a+wr /tmp/reaction_debug.log
RUN echo "export REACTION_SUBDOMAIN=reaction-management" >> /etc/apache2/envvars && echo "export REACTION_ENVIRONMENT=local" >> /etc/apache2/envvars

# setting up engine
RUN mv /local/reaction/reaction-engine-tomcat-1.0.war /local/reaction/reaction-engine.war && chmod a+w /local/reaction/reaction-engine.war && cp /local/reaction/reaction-engine.war /opt/tomcat/webapps
RUN touch /opt/tomcat/bin/setenv.sh && echo 'CATALINA_OPTS="-Dspring.profiles.active=threadPool -Dspring.config.location=/local/reaction/reaction-engine/reaction-engine-application.yml -Dreaction.logback.config=/local/reaction/reaction-engine/logback-include.xml"' >> /opt/tomcat/bin/setenv.sh && chmod a+x /opt/tomcat/bin/setenv.sh
RUN sed -i "s|url: jdbc:oracle:thin:@localhost:1521:xe|url: jdbc:mysql://localhost:3306/reaction_db?autoReconnect=true|g" /local/reaction/reaction-engine/reaction-engine-application.yml && sed -i "s/database-platform: org.hibernate.dialect.Oracle10gDialect/database-platform: org.hibernate.dialect.MySQL5Dialect/g" /local/reaction/reaction-engine/reaction-engine-application.yml && sed -i "s|location: /local/reaction/reaction-engine/serverkeystore.jck|location:|g" /local/reaction/reaction-engine/reaction-engine-application.yml && sed -i "s|location: /local/reaction/reaction-engine/servertruststore.jck|location:|g" /local/reaction/reaction-engine/reaction-engine-application.yml
RUN sed -i "s|<file>reaction-engine.log</file>|<file>/tmp/reaction-engine.log</file>|g" /local/reaction/reaction-engine/logback-include.xml
RUN touch /local/reaction/reaction-engine/credentials && echo "localhost=f0dedb78-3eb6-4a56-8428-e8e40584a01c" >> /local/reaction/reaction-engine/credentials && echo "reaction-management-web-app=e5574bf1-13c5-476a-b1d3-500bc640564d" >> /local/reaction/reaction-engine/credentials

#CMD sudo service mysql start && sudo service apache2 start 
#&& /opt/tomcat/bin/startup.sh && sudo /local/reaction/worker/manage_reader.sh start && sudo /local/reaction/worker/manage_executor.sh start
EXPOSE 80
EXPOSE 8080
EXPOSE 3306
