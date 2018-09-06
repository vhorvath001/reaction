FROM docker.io/ubuntu:latest
MAINTAINER Viktor Horvath <reaction.engine.sup@gmail.com>

#ENV http_proxy=http://proxy.adnovum.hu:3128
#ENV https_proxy=http://proxy.adnovum.hu:3128

#RUN yum -y install epel-release && yum clean all
#RUN yum install -y https://centos7.iuscommunity.org/ius-release.rpm && yum update -y
#RUN yum install sudo -y

RUN apt-get update -y && apt-get install -y vim unzip
RUN apt-get install -y sudo && echo root:root | chpasswd

RUN useradd -m -p $1$oqsJdAwa$m4W9ArsVZnXIXlru90y/e. reaction && echo reaction:reaction | chpasswd && gpasswd -a reaction sudo
RUN echo 'Defaults env_keep += "http_proxy https_proxy"' >> /etc/sudoers
