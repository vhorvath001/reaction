-- WORKFLOW
insert into WORKFLOW (ID, NAME) values 
	(0, 'some workflow for Melius');
insert into WORKFLOW (ID, NAME) values 
	(1, 'Melius restart - suspended datasource - one event is needed');
insert into WORKFLOW (ID, NAME, 													TIME_BETWEEN_EXEC, MULTIPLE_EVENTS_CNT, MULTIPLE_EVENTS_TIMEFR) values 
	(2, 'Melius restart due to NullPointerException - multiple events are needed',                 60,                   3,                      5);

	
-- SYSTEM
insert into SYSTM (ID, NAME, HOST, LOG_PATH, TYPE, DESCRIPTION, PARENT_ID, LOG_HEADER_PATTERN, LOG_LEVEL) values
	(0, 'Melius', null, null, 'APPLICATION', 'Melius SOA application', null, '<[~DATE:dd-MMM-yyyy HH:mm:ss] o''clock BST> <[~LOGLEVEL]> <[~COMPONENT]> <[~ERRORCODE]> <[~MESSAGE]>', 'ERROR');
insert into SYSTM (ID, NAME, HOST, LOG_PATH, TYPE, DESCRIPTION, PARENT_ID) values
	(1, 'Melius / soa_server1', 'ormlprap60', null, 'GROUP', 'The soa_server1 WL managed server', 0);
insert into SYSTM (ID, NAME, HOST, LOG_PATH, TYPE, DESCRIPTION, PARENT_ID) values
	(2, 'Melius / soa_server1 / out file', null, '/user_projects/.../soa_server1.out', 'LOG_FILE', 'the .out file of the SOA_SERVER1 managed server in Melius', 1);
insert into SYSTM (ID, NAME, HOST, LOG_PATH, TYPE, DESCRIPTION, PARENT_ID) values
	(3, 'Melius / soa_server1 / log file', null, '/user_projects/.../soa_server1.log', 'LOG_FILE', 'the .log file of the SOA_SERVER1 managed server in Melius', 1);


-- ERROR_SOURCE
insert into ERROR_SOURCE (ID, ERROR_NAME, MESSAGE_PATTERN, WORKFLOW_ID, SYSTM_ID) values
	(0, 'something else',
	'[P][o][o][l][ ][a-z]*[ ][i][s][ ][S][u][s][p][e][n][d][e][d][,][ ][c][a][n][n][o][t][ ][a][l][l][o][c][a][t][e][ ][r][e][s][o][u][r][c][e][s][ ][t][o][ ][a][p][p][l][i][c][a][t][i][o][n][s]',
	0, 1);
insert into ERROR_SOURCE (ID, ERROR_NAME, MESSAGE_PATTERN, WORKFLOW_ID, SYSTM_ID) values
	(1, 'Melius-suspended-datasource',
	'[P][o][o][l][ ][a-zA-Z]*[ ][i][s][ ][S][u][s][p][e][n][d][e][d][,][ ][c][a][n][n][o][t][ ][a][l][l][o][c][a][t][e][ ][r][e][s][o][u][r][c][e][s][ ][t][o][ ][a][p][p][l][i][c][a][t][i][o][n][s]',
	1, 1);
insert into ERROR_SOURCE (ID, ERROR_NAME, MESSAGE_PATTERN, WORKFLOW_ID, SYSTM_ID) values
	(2, 'Melius-NullpointerException',
	'[j][a][v][a][.][l][a][n][g][.][N][u][l][l][P][o][i][n][t][e][r][E][x][c][e][p][t][i][o][n]',
	2, 1);


-- TASK
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID, NAME)
	values (       0, 0,     'df -kh',                                  'ormlprap60', 'EXTERNAL',    null,          null,           null,     1,            null,             null,         'Execute the df -kh command');
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID, NAME)
	values (       1, 1,     null,                                      null,         'IF_ELSE',     null,          'GREATER_THAN','90',      1,            null,             null,         'If greater then 90');

insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID, NAME)
	values (       2, 0,     'rm *',                                    'ormlprap60', 'EXTERNAL',    null,          null,         null,     null,              1,             null,         'Remove everything');
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID, NAME)
	values (       3, 1,     'restart.sh',                              'ormlprap60', 'EXTERNAL',    null,          null,         null,     null,              1,             null,         'Restart the server');

insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID, NAME)
	values (       4, 0,     'df -kh',                                  'ormlprap60', 'EXTERNAL',    null,          null,         null,     null,           null,                1,         'Execute the df -kh command again');
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID, NAME)
	values (       5, 1,     null,                                      null,         'IF_ELSE',     null,        'LESS_THAN_OR_EQUAL_TO','50',    null,    null,                1,         'If less than or equal to 50');

insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID, NAME)
	values (       6, 1,     'send_sms.sh',                             'sms-g-net', 'EXTERNAL',    null,          null,         null,     null,               5,             null,         'Send a text message');

insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID, NAME)
	values (       8, 1,     'send_sms.sh',                             'sms-g-net', 'EXTERNAL',    null,          null,         null,     null,               null,             5,         'Send a text message with failure');

insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID, NAME)
	values (       7, 2,     'send_mail.sh',                            'mail-group',  'EXTERNAL',    null,          null,         null,     1,             null,             null,         'Send a mail');


insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID, NAME)
	values (      11, 0,     'restart.sh',                              'ormlprap60', 'EXTERNAL',            null,         null,     null,           2,            null,              null, 'Restart the server');
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID, NAME)
	values (      12, 1,     'send_mail.sh',                            'mail-group', 'EXTERNAL',    		 null,         null,     null,           2,            null,              null, 'Send a mail');
