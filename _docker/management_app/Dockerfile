FROM docker.io/ubuntu:18.10
MAINTAINER Viktor Horvath <reaction.engine.sup@gmail.com>

# create folder for the reaction components
RUN mkdir /local && mkdir /local/reaction && mkdir /local/reaction/install && /local/reaction/install/management_app

# create the 'reaction' Linux user
RUN useradd -m -p $1$oqsJdAwa$m4W9ArsVZnXIXlru90y/e. reaction && echo reaction:reaction | chpasswd && gpasswd -a reaction sudo

# update the repositories and install vim, wget and unzip
RUN apt-get update -y && apt-get install -y vim wget unzip

# install sudo && change the pwd of root
RUN apt-get install -y sudo && echo root:root | chpasswd

#############################################################################
#                   1. install management app GUI
#############################################################################

# install python3
RUN apt-get install -y software-properties-common python-software-properties && add-apt-repository ppa:jonathonf/python-3.6 && apt-get update -y && apt-get install -y python3.6 python3.6-venv python3.6-dev
RUN update-alternatives --install /usr/bin/python3 python3 /usr/bin/python3.5 1 && update-alternatives --install /usr/bin/python3 python3 /usr/bin/python3.6 2 && echo "0" | update-alternatives --config python3
RUN apt-get install -y python3-pip

# create virtual environment
RUN /usr/bin/python3.6 -m venv /local/reaction/venv

# install Apache2 with mod_wsgi
RUN apt-get install -y apache2 apache2-dev
RUN apt-get install build-essential && /bin/bash -c "source /local/reaction/venv/bin/activate && pip install -I mod_wsgi==4.6.4"

# ????????????????????????????????????????????????????????????????????????????????????????? Oracle client
#RUN apt-get -y install libaio1
#COPY oracle-instantclient12.2-basic-12.2.0.1.0-1.x86_64.rpm /local/reaction/oracle-instantclient12.2-basic-12.2.0.1.0-1.x86_64.rpm
#RUN apt-get install alien && alien -i /local/reaction/oracle-instantclient12.2-basic-12.2.0.1.0-1.x86_64.rpm

# download & unzip the management app install ZIP
RUN wget https://bitbucket.org/ric_flair_wcw/reaction-storage-1_1/downloads/management_app_install-1.1.zip -P /local/reaction/install/management_app
RUN unzip /local/reaction/install/management_app/management_app_install-1.1.zip -d /local/reaction/install/management_app && rm -f /local/reaction/install/management_app_install-1.1.zip

# install python's dependencies
RUN apt-get install -y libssl-dev libffi-dev && apt-get install -y language-pack-en
RUN /bin/bash -c "source /local/reaction/venv/bin/activate && export LC_ALL=en_US.UTF-8 && export LC_CTYPE=en_US.UTF-8 && pip install wheel && pip install -r /local/reaction/install/management_app/requirements.txt"

# unzip the management app source ZIP
RUN unzip /local/reaction/install/management_app/management_app_src-1.1.zip -d /local/reaction/management_app

# configure Apache2 
RUN echo '<VirtualHost *:80>\n\
  LoadModule wsgi_module /local/reaction/venv/lib/python3.6/site-packages/mod_wsgi/server/mod_wsgi-py36.cpython-36m-x86_64-linux-gnu.so\n\
  Alias /reaction-management/static /local/reaction/management_app/static\n\
  <Directory /local/reaction/management_app/static>\n\
    Allow from all\n\
    Require all granted\n\
  </Directory>\n\
  <Directory /local/reaction/management_app/management_app>\n\
    <Files wsgi.py>\n\
      Require all granted\n\
    </Files>\n\
  </Directory>\n\
  WSGIDaemonProcess management-app python-path=/local/reaction/management_app:/local/reaction/venv/lib/python3.6/site-packages\n\
  WSGIProcessGroup management-app\n\
  WSGIScriptAlias /reaction-management /local/reaction/management_app/management_app/wsgi.py process-group=management-app\n\
  PassEnv LD_LIBRARY_PATH\n\
  PassEnv REACTION_SUBDOMAIN\n\
  PassEnv REACTION_ENVIRONMENT\n\
</VirtualHost>' > /etc/apache2/sites-available/000-default.conf
RUN echo "export REACTION_ENVIRONMENT=production" >> /etc/apache2/envvars && echo "export REACTION_SUBDOMAIN=reaction-management" >> /etc/apache2/envvars


EXPOSE 80

