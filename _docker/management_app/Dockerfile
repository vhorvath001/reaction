FROM docker.io/ubuntu:18.04
MAINTAINER Viktor Horvath <reaction.engine.sup@gmail.com>

ENV DEBIAN_FRONTEND=noninteractive \
    MYSQL_PASSWORD=reaction123

# create folder for the reaction components
RUN mkdir /local && \
    mkdir /local/reaction && \
    mkdir /local/reaction/install && \
    mkdir /local/reaction/install/management_app && \
    mkdir /local/reaction/management_app_log

# update the repositories and install vim, wget, unzip and curl
RUN apt-get update -y && \
    apt-get install -y vim wget unzip curl
# install sudo && change the pwd of root
RUN apt-get install -y sudo && \
    echo root:root | chpasswd

#############################################################################
#                   1. install management app GUI
#############################################################################

# install python3
RUN apt-get install -y libssl-dev zlib1g-dev build-essential
RUN apt-get install -y python3-venv python3-dev python3-pip
# create virtual environment
RUN python3.6 -m venv /local/reaction/venv

# install Apache2 with mod_wsgi
RUN apt-get install -y apache2 apache2-dev
RUN /bin/bash -c "source /local/reaction/venv/bin/activate && pip install --upgrade pip && pip install wheel && pip install -I mod_wsgi==4.6.4"
# Apache ENVs
ENV APACHE_RUN_USER www-data
ENV APACHE_RUN_GROUP www-data
ENV APACHE_LOCK_DIR /var/lock/apache2
ENV APACHE_LOG_DIR /var/log/apache2
ENV APACHE_PID_FILE /var/run/apache2/apache2.pid
ENV APACHE_SERVER_NAME localhost
ENV APACHE_RUN_DIR /var/run/apache2

# install Oracle client
RUN apt-get -y install libaio1
RUN wget https://bitbucket.org/ric_flair_wcw/reaction-storage-v1_1/downloads/oracle-instantclient12.2-basic-12.2.0.1.0-1.x86_64.rpm -P /local/reaction/install/management_app
RUN apt-get -y install alien && \
    alien -i /local/reaction/install/management_app/oracle-instantclient12.2-basic-12.2.0.1.0-1.x86_64.rpm

# download & unzip the management app install ZIP
RUN wget https://bitbucket.org/ric_flair_wcw/reaction-storage-v1_2/downloads/reaction_management_app_v1_2.zip -P /local/reaction/install/management_app
RUN unzip /local/reaction/install/management_app/reaction_management_app_v1_2.zip -d /local/reaction/install/management_app

# install python's dependencies
RUN apt-get install -y libssl-dev libffi-dev && \
    apt-get install -y language-pack-en
RUN /bin/bash -c "source /local/reaction/venv/bin/activate && export LC_ALL=en_US.UTF-8 && export LC_CTYPE=en_US.UTF-8 && pip install wheel && pip install -r /local/reaction/install/management_app/requirements.txt"

# unzip the management app source ZIP
RUN unzip /local/reaction/install/management_app/management_app-1.2.zip -d /local/reaction/management_app

# setting the log location of management app
RUN sed -i "s|'filename' : 'reaction_debug.log'|'filename' : '/local/reaction/management_app_log/reaction_debug.log'|g" /local/reaction/management_app/management_app/settings_reaction.py
# setting the correct JDBC URL to the Docker MariaDB container
RUN sed -i "s|'PASSWORD': 'reaction'|'PASSWORD': 'os.environ.get(\"MYSQL_PASSWORD\")'|g" /local/reaction/management_app/management_app/settings_reaction.py && \
    sed -i "s|'HOST': 'localhost'|'HOST': 'mariadb'|g" /local/reaction/management_app/management_app/settings_reaction.py
# setting the correct endpoint to the Docker engine container
RUN sed -i "s|REACTION_ENGINE_REST_URL = 'http://localhost:8080/reaction-engine'|REACTION_ENGINE_REST_URL = 'http://engine:8080/reaction-engine'|g" /local/reaction/management_app/management_app/settings_reaction.py

# configure Apache2
COPY files/000-default.conf /etc/apache2/sites-available/
RUN echo "export REACTION_SUBDOMAIN=reaction-management" >> /etc/apache2/envvars && \
    echo "export LD_LIBRARY_PATH=/usr/lib/oracle/12.2/client64/lib" >> /etc/apache2/envvars
# adding permission to the user who runs apache2 to write to /local/reaction/management_app_log
RUN chown -R www-data:www-data /local/reaction/management_app_log

# cleaning up
RUN rm -rf /local/reaction/install && \
    apt-get remove -y alien

HEALTHCHECK --interval=10s --retries=10 CMD curl --fail http://localhost/reaction-management/accounts/login/

CMD ["/usr/sbin/apache2ctl", "-DFOREGROUND"]

EXPOSE 80