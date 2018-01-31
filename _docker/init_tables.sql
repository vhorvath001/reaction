Insert into auth_user (ID,PASSWORD,LAST_LOGIN,IS_SUPERUSER,USERNAME,FIRST_NAME,LAST_NAME,EMAIL,IS_STAFF,IS_ACTIVE,DATE_JOINED) values (1,'pbkdf2_sha256$36000$0wiIGzLUqA6F$zbXJtOusiguLxhQFL2fRSIyzwDBMr6fRlZwvYaJU0EU=','2018-01-04 16:12:03.184455000',1,'admin','admin','admin','reaction.engine.sup@gmail.com',1,1,'2017-12-20 08:19:09.627678000');
Insert into auth_user (ID,PASSWORD,LAST_LOGIN,IS_SUPERUSER,USERNAME,FIRST_NAME,LAST_NAME,EMAIL,IS_STAFF,IS_ACTIVE,DATE_JOINED) values (2,'pbkdf2_sha256$36000$wgsj0hspLMFu$1AGetxF84Wo6blffmF+sr+4kgB7cnwQr+NRXzIJ5Jl8=','2018-01-10 07:58:55.600277000',0,'vikhor','Viktor','Horvath','viktor.horvath@adnovum.hu',0,1,'2017-12-20 08:20:55.000000000');


Insert into PROFILE (ID,ACCESS_GROUPS,USER_ID) values (1,'Middleware',2);


Insert into auth_user_user_permissions (ID,USER_ID,PERMISSION_ID) values (1,2,19);
Insert into auth_user_user_permissions (ID,USER_ID,PERMISSION_ID) values (2,2,20);
Insert into auth_user_user_permissions (ID,USER_ID,PERMISSION_ID) values (3,2,21);
Insert into auth_user_user_permissions (ID,USER_ID,PERMISSION_ID) values (4,2,22);
Insert into auth_user_user_permissions (ID,USER_ID,PERMISSION_ID) values (5,2,23);
Insert into auth_user_user_permissions (ID,USER_ID,PERMISSION_ID) values (6,2,24);
Insert into auth_user_user_permissions (ID,USER_ID,PERMISSION_ID) values (7,2,25);
Insert into auth_user_user_permissions (ID,USER_ID,PERMISSION_ID) values (8,2,26);
Insert into auth_user_user_permissions (ID,USER_ID,PERMISSION_ID) values (9,2,27);


Insert into SYSTM (ID,NAME,HOST,LOG_PATH,LOG_HEADER_PATTERN,LOG_HEADER_PATTERN_ENABLED,TYPE,LOG_LEVEL,MAINTENANCE_WINDOW,PARENT_ID) values (27,'Hermes CRM',null,'/home/vikhor/Downloads/wls-12/wls12213/user_projects/domains/base_domain/servers/managed/logs/managed.out',null,0,'APPLICATION',null,'{"Mon": ["19:45-05:00"], "Tue": ["19:00-05:00"], "Wed": ["14:00-05:00"], "Thu": ["19:00-05:00"], "Fri": ["19:00-05:00"], "Sat": ["19:00-05:00"], "Sun": ["19:00-05:00"]}',null);
Insert into SYSTM (ID,NAME,HOST,LOG_PATH,LOG_HEADER_PATTERN,LOG_HEADER_PATTERN_ENABLED,TYPE,LOG_LEVEL,MAINTENANCE_WINDOW,PARENT_ID) values (29,'Hermes - ADNLT654','ADNLT654',null,null,0,'LOG_FILE',null,'{}',27);
Insert into SYSTM (ID,NAME,HOST,LOG_PATH,LOG_HEADER_PATTERN,LOG_HEADER_PATTERN_ENABLED,TYPE,LOG_LEVEL,MAINTENANCE_WINDOW,PARENT_ID) values (28,'Hermes - ADNLT653','ADNLT653',null,null,0,'LOG_FILE',null,'{}',27);


Insert into EXECUTION_FLOW (ID,NAME,TIME_BETWEEN_EXEC,EXECUTION_TIME,STATUS,ACCESS_GROUP) values (43,'Hermes restart if out of memory error occurs',1200,60,'FROZEN','Middleware');


Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (93,'Stop managed server on ADNLT653',1,'. /home/vikhor/Downloads/wls-12/wls12213/user_projects/domains/base_domain/bin/setDomainEnv.sh && (echo "connect(''weblogic'',''Marcius29'',''t3://localhost:7001'')"; echo "shutdown(''managed'',''Server'',''true'',1000,force=''true'', block=''true'')") | java weblogic.WLST','vikhor','ADNLT653','EXTERNAL',null,null,null,null,null,43,null,null);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (94,'check if managed server stopped correctly on ADNLT653',2,'. /home/vikhor/Downloads/wls-12/wls12213/user_projects/domains/base_domain/bin/setDomainEnv.sh && (echo "nmConnect(''weblogic'',''Marcius29'',''localhost'',''5556'',''base_domain'',''/home/vikhor/Downloads/wls-12/wls12213/user_projects/domains/base_domain'',''plain'')"; echo "nmServerStatus(''managed'')") | java weblogic.WLST','vikhor','ADNLT653','EXTERNAL',null,null,null,'SHUT(?<VALUETOBEEXTRACTED>[A-Z]+)',null,43,null,null);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (95,'If managed server stopped correctly on ADNLT653',3,null,null,null,'IF_ELSE','EQUAL_TO','DOWN',0,null,null,43,null,null);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (98,'Send mail that managed server did not stop on ADNLT653',1,null,null,null,'EMAIL_SENDING',null,null,null,null,'WARNING! managed server did not stop on ADNLT653',null,null,95);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (99,'Fail the flow as managed server did not stop on ADNLT653',2,null,null,null,'FAILURE',null,null,null,null,null,null,null,95);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (121,'__FAULTY_COMMAND__',1,'slepptt 3',null,'ADNLT653','EXTERNAL',null,null,null,null,null,null,95,null);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (96,'Start managed server on ADNLT653',2,'. /home/vikhor/Downloads/wls-12/wls12213/user_projects/domains/base_domain/bin/setDomainEnv.sh && (echo "connect(''weblogic'',''Marcius29'',''t3://localhost:7001'')"; echo "start(''managed'',''Server'')") | java weblogic.WLST','vikhor','ADNLT653','EXTERNAL',null,null,null,'Server with name managed started (?<VALUETOBEEXTRACTED>[a-z]+)fully',null,null,95,null);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (100,'If managed server started correctly on ADNLT653',3,null,null,null,'IF_ELSE','EQUAL_TO','success',0,null,null,null,95,null);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (119,'wait for 1 min',1,'sleep 60','vikhor','ADNLT653','EXTERNAL',null,null,null,null,null,null,100,null);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (105,'Stop managed server on ADNLT654',2,'. /home/vikhor/Downloads/wls-12/wls12213/user_projects/domains/base_domain/bin/setDomainEnv.sh && (echo "connect(''weblogic'',''Marcius29'',''t3://localhost:7001'')"; echo "shutdown(''managed'',''Server'',''true'',1000,force=''true'', block=''true'')") | java weblogic.WLST','vikhor','ADNLT654','EXTERNAL',null,null,null,null,null,null,100,null);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (106,'Check if managed server stopped correctly on ADNLT654',3,'. /home/vikhor/Downloads/wls-12/wls12213/user_projects/domains/base_domain/bin/setDomainEnv.sh && (echo "nmConnect(''weblogic'',''Marcius29'',''localhost'',''5556'',''base_domain'',''/home/vikhor/Downloads/wls-12/wls12213/user_projects/domains/base_domain'',''plain'')"; echo "nmServerStatus(''managed'')") | java weblogic.WLST','vikhor','ADNLT654','EXTERNAL',null,null,null,'SHUT(?<VALUETOBEEXTRACTED>[A-Z]+)',null,null,100,null);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (107,'If managed server stopped correctly on ADNLT654',4,null,null,null,'IF_ELSE','EQUAL_TO','DOWN',0,null,null,null,100,null);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (103,'Send mail that managed server did not start on ADNLT653',1,null,null,null,'EMAIL_SENDING',null,null,null,null,'WARNING! managed server did not start on ADNLT653',null,null,100);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (104,'Fail the flow as managed server did not start on ADNLT653',2,null,null,null,'FAILURE',null,null,null,null,null,null,null,100);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (113,'If managed server started correctly on ADNLT654',2,null,null,null,'IF_ELSE','EQUAL_TO','success',0,null,null,null,107,null);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (112,'Start managed server on ADNLT654',1,'. /home/vikhor/Downloads/wls-12/wls12213/user_projects/domains/base_domain/bin/setDomainEnv.sh && (echo "connect(''weblogic'',''Marcius29'',''t3://localhost:7001'')"; echo "start(''managed'',''Server'')") | java weblogic.WLST','vikhor','ADNLT654','EXTERNAL',null,null,null,'Server with name managed started (?<VALUETOBEEXTRACTED>[a-z]+)fully',null,null,107,null);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (110,'Send mail that managed server did not stop on ADNLT654',1,null,null,null,'EMAIL_SENDING',null,null,null,null,'WARNING! managed server did not stop on ADNLT654',null,null,107);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (111,'Fail the flow as managed server did not stop on ADNLT654',2,null,null,null,'FAILURE',null,null,null,null,null,null,null,107);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (118,'Fail the flow as managed server did not start on ADNLT654',2,null,null,null,'FAILURE',null,null,null,null,null,null,null,113);
Insert into TASK (ID,NAME,ORDR,COMMAND,OS_USER,HOST,INTERNAL_TASK,IF_OPERATION,IF_VALUE,IF_VALUE_NUMBER,OUTPUT_PATTERN,MAIL_SUBJECT,EXECUTION_FLOW_ID,PRIMARY_TASK_ID,SECONDARY_TASK_ID) values (116,'Send mail that managed server did not start on ADNLT654',1,null,null,null,'EMAIL_SENDING',null,null,null,null,'WARNING! managed server did not start on ADNLT654',null,null,113);


Insert into ERROR_DETECTOR (ID,NAME,MESSAGE_PATTERN,ACTIVATED,CONFIRMATION_NEEDED,MULTIPLE_EVENTS_CNT,MULTIPLE_EVENTS_TIMEFR,EXECUTION_FLOW_ID,SYSTM_ID) values (21,'Restart Hermes if out of memory error occurs','.*java\.lang\.OutOfMemoryError: Java heap space.*',1,1,null,null,43,27);


Insert into EVENT (ID,IDENTIFIER,LOG_LEVEL,INITIATED_BY,STATUS,START_DATE,END_DATE,FIRST_EVENT_ARRIVED,MULTIPLE_EVENTS_COUNTER,ERROR_DETECTOR_ID,EXECUTION_FLOW_ID,SCHEDULED_EXECUTION_FLOW_ID,SYSTM_ID) values (494,'30ae7849-ce92-4ff7-8724-db69bd7d7f00',null,'BY_LOG','IGNORED','2018-01-10 08:32:24.352000000','2018-01-10 08:32:24.352000000',null,null,21,43,null,28);
Insert into EVENT (ID,IDENTIFIER,LOG_LEVEL,INITIATED_BY,STATUS,START_DATE,END_DATE,FIRST_EVENT_ARRIVED,MULTIPLE_EVENTS_COUNTER,ERROR_DETECTOR_ID,EXECUTION_FLOW_ID,SCHEDULED_EXECUTION_FLOW_ID,SYSTM_ID) values (479,'cdd57d61-f987-4718-bf14-d57bcdf9eb9c',null,'BY_LOG','FINISHED','2018-01-10 08:28:34.945000000','2018-01-10 08.35.58.602000000',null,null,21,43,null,28);


Insert into EVENT_LIFE (ID,EVENT_DATE,ORDR,EXTRACTED_VALUE,EXT_COMMAND_SUCCESSFUL,STATUS,BY_WHOM,EVENT_ID,TASK_ID) values (480,'2018-01-10 08:27:50.607000000',-2,null,null,'CONFIRMATION_NEEDED',null,479,null);
Insert into EVENT_LIFE (ID,EVENT_DATE,ORDR,EXTRACTED_VALUE,EXT_COMMAND_SUCCESSFUL,STATUS,BY_WHOM,EVENT_ID,TASK_ID) values (481,'2018-01-10 08:28:34.937000000',-2,null,null,'CONFIRMED_AND_FORCED_START','vikhor',479,null);
Insert into EVENT_LIFE (ID,EVENT_DATE,ORDR,EXTRACTED_VALUE,EXT_COMMAND_SUCCESSFUL,STATUS,BY_WHOM,EVENT_ID,TASK_ID) values (482,'2018-01-10 08:29:04.233000000',0,'wls:/base_domain/serverConfig/> ',1,'FINISHED',null,479,93);
Insert into EVENT_LIFE (ID,EVENT_DATE,ORDR,EXTRACTED_VALUE,EXT_COMMAND_SUCCESSFUL,STATUS,BY_WHOM,EVENT_ID,TASK_ID) values (484,'2018-01-10 08:29:25.996000000',1,'DOWN',1,'FINISHED',null,479,94);
Insert into EVENT_LIFE (ID,EVENT_DATE,ORDR,EXTRACTED_VALUE,EXT_COMMAND_SUCCESSFUL,STATUS,BY_WHOM,EVENT_ID,TASK_ID) values (486,'2018-01-10 08:29:26.060000000',2,null,null,'FINISHED',null,479,95);
Insert into EVENT_LIFE (ID,EVENT_DATE,ORDR,EXTRACTED_VALUE,EXT_COMMAND_SUCCESSFUL,STATUS,BY_WHOM,EVENT_ID,TASK_ID) values (487,'2018-01-10 08:30:38.492000000',3,null,0,'FAILED_AND_SKIPPED','vikhor',479,121);
Insert into EVENT_LIFE (ID,EVENT_DATE,ORDR,EXTRACTED_VALUE,EXT_COMMAND_SUCCESSFUL,STATUS,BY_WHOM,EVENT_ID,TASK_ID) values (492,'2018-01-10 08:32:51.154000000',6,null,1,'FINISHED',null,479,119);
Insert into EVENT_LIFE (ID,EVENT_DATE,ORDR,EXTRACTED_VALUE,EXT_COMMAND_SUCCESSFUL,STATUS,BY_WHOM,EVENT_ID,TASK_ID) values (495,'2018-01-10 08:33:38.375000000',7,'wls:/base_domain/serverConfig/> ',1,'FINISHED',null,479,105);
Insert into EVENT_LIFE (ID,EVENT_DATE,ORDR,EXTRACTED_VALUE,EXT_COMMAND_SUCCESSFUL,STATUS,BY_WHOM,EVENT_ID,TASK_ID) values (489,'2018-01-10 08:31:46.534000000',4,'success',1,'FINISHED',null,479,96);
Insert into EVENT_LIFE (ID,EVENT_DATE,ORDR,EXTRACTED_VALUE,EXT_COMMAND_SUCCESSFUL,STATUS,BY_WHOM,EVENT_ID,TASK_ID) values (491,'2018-01-10 08:31:46.800000000',5,null,null,'FINISHED',null,479,100);
Insert into EVENT_LIFE (ID,EVENT_DATE,ORDR,EXTRACTED_VALUE,EXT_COMMAND_SUCCESSFUL,STATUS,BY_WHOM,EVENT_ID,TASK_ID) values (497,'2018-01-10 08:33:57.283000000',8,'DOWN',1,'FINISHED',null,479,106);
Insert into EVENT_LIFE (ID,EVENT_DATE,ORDR,EXTRACTED_VALUE,EXT_COMMAND_SUCCESSFUL,STATUS,BY_WHOM,EVENT_ID,TASK_ID) values (499,'2018-01-10 08:33:57.380000000',9,null,null,'FINISHED',null,479,107);
Insert into EVENT_LIFE (ID,EVENT_DATE,ORDR,EXTRACTED_VALUE,EXT_COMMAND_SUCCESSFUL,STATUS,BY_WHOM,EVENT_ID,TASK_ID) values (500,'2018-01-10 08:35:58.143000000',10,'success',1,'FINISHED',null,479,112);
Insert into EVENT_LIFE (ID,EVENT_DATE,ORDR,EXTRACTED_VALUE,EXT_COMMAND_SUCCESSFUL,STATUS,BY_WHOM,EVENT_ID,TASK_ID) values (502,'2018-01-10 08:35:58.282000000',11,null,null,'FINISHED',null,479,113);


Insert into COMMANDS_TO_BE_EXECUTED (ID,IS_EXECUTED,EVENT_LIFE_ID) values (485,1,484);
Insert into COMMANDS_TO_BE_EXECUTED (ID,IS_EXECUTED,EVENT_LIFE_ID) values (488,1,487);
Insert into COMMANDS_TO_BE_EXECUTED (ID,IS_EXECUTED,EVENT_LIFE_ID) values (490,1,489);
Insert into COMMANDS_TO_BE_EXECUTED (ID,IS_EXECUTED,EVENT_LIFE_ID) values (483,1,482);
Insert into COMMANDS_TO_BE_EXECUTED (ID,IS_EXECUTED,EVENT_LIFE_ID) values (493,1,492);
Insert into COMMANDS_TO_BE_EXECUTED (ID,IS_EXECUTED,EVENT_LIFE_ID) values (496,1,495);
Insert into COMMANDS_TO_BE_EXECUTED (ID,IS_EXECUTED,EVENT_LIFE_ID) values (498,1,497);
Insert into COMMANDS_TO_BE_EXECUTED (ID,IS_EXECUTED,EVENT_LIFE_ID) values (501,1,500);


Insert into WORKER_STATUS (ID,HOST,REFRESH_SYSTEMS,REPORT_EVENT,CHECK_COMMANDS,SEND_COMMAND_RESULT) values (1,'ADNLT653','2018-01-10 08:24:06.103000000','2018-01-10 08:32:24.264000000','2018-01-10 08:42:14.837000000','2018-01-10 08:32:51.115000000');
Insert into WORKER_STATUS (ID,HOST,REFRESH_SYSTEMS,REPORT_EVENT,CHECK_COMMANDS,SEND_COMMAND_RESULT) values (92,'ADNLT654',null,null,'2018-01-10 08:42:16.438000000','2018-01-10 08:35:58.103000000');

