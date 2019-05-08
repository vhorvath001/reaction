FROM mariadb:10.4.4-bionic
MAINTAINER Viktor Horvath <support@reaction-engine.org>

ENV MYSQL_ROOT_PASSWORD=root \
    MYSQL_DATABASE=reactionstore \
    TZ='Europe/London'

# instaling wget
RUN apt-get update -y && apt-get install -y wget

# create SQL file to create reaction DB user and do the job of mysql_secure_installation
RUN echo 'CREATE USER "reaction"@"%" IDENTIFIED BY "reactionengine";\
GRANT ALL PRIVILEGES ON reactionstore.* TO "reaction"@"%";\
DELETE FROM mysql.user WHERE User="";\
DELETE FROM mysql.user WHERE User="root" AND Host NOT IN ("localhost", "127.0.0.1", "::1");\
DROP DATABASE IF EXISTS test;\
DELETE FROM mysql.db WHERE Db="test" OR Db="test\\_%";\
FLUSH PRIVILEGES;' > /tmp/create_user.sql

# getting the scheme SQL file
RUN wget https://bitbucket.org/ric_flair_wcw/reaction-storage-v1_1/downloads/create_tables_mysql.sql  -P /tmp

# execute the SQL files at initializing
RUN echo '#!/bin/bash\n\
 mysql -h "localhost" -u "root" "-proot" "reactionstore" < "/tmp/create_tables_mysql.sql"\n\
 mysql -h "localhost" -u "root" "-proot" "reactionstore" < "/tmp/create_user.sql"\n\
 touch /tmp/healthy' > /docker-entrypoint-initdb.d/create-reaction-db.sh

HEALTHCHECK --interval=10s --retries=30 CMD cat /tmp/healthy

EXPOSE 3306
