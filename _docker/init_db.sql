create database reaction_db CHARACTER SET = 'latin1';
use reaction_db;
CREATE USER 'reaction'@'%' IDENTIFIED BY 'reaction';
GRANT ALL PRIVILEGES ON * . * TO 'reaction'@'%';
FLUSH PRIVILEGES;
