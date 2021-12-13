FROM mariadb:10.6.4-focal
MAINTAINER Viktor Horvath <reaction.engine.sup@gmail.com>

ENV MARIADB_DATABASE=reactionstore \
    MARIADB_ALLOW_EMPTY_ROOT_PASSWORD=false \
    MARIADB_USER=reaction \
    MYSQL_ROOT_PASSWORD=root \
    MYSQL_PASSWORD=reaction123 \
    TZ='Europe/London'

RUN apt-get update -y && apt-get install -y wget

COPY files/my.cnf /etc/
COPY files/0-create_user.sql /docker-entrypoint-initdb.d/

RUN wget https://bitbucket.org/ric_flair_wcw/reaction-storage-v1_2/downloads/create_tables_mysql.sql -P /docker-entrypoint-initdb.d/ ; \
    mv /docker-entrypoint-initdb.d/create_tables_mysql.sql /docker-entrypoint-initdb.d/1-create_tables_mysql.sql

RUN touch /tmp/healthy

HEALTHCHECK --interval=10s --retries=30 CMD cat /tmp/healthy

EXPOSE 3306