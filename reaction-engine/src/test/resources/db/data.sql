-- WORKFLOW
insert into WORKFLOW (ID, NAME) values 
(0, 'some workflow for Melius');
insert into WORKFLOW (ID, NAME) values 
(1, 'Melius restart due to NullPointerException');

-- SYSTEM
insert into SYSTEM (ID, NAME, HOST, LOG_PATH, TYP, DESCRIPTION, PARENT_ID) values
(0, 'Melius', null, null, 'APPLICATION', 'Melius SOA application', null);
insert into SYSTEM (ID, NAME, HOST, LOG_PATH, TYP, DESCRIPTION, PARENT_ID) values
(1, 'Melius / soa_server1 / out.file', 'ormlprap60', '/user_projects/.../soa_server1.out', 'LOG_FILE', 'the .out file of the SOA_SERVER1 managed server in Melius', 0);

-- ERROR_SOURCE
insert into ERROR_SOURCE (ID, ERROR_NAME, MESSAGE, WORKFLOW_ID, SYSTEM_ID) values
(0, 'something else',  
'[P][o][o][l][ ][a-z]*[ ][i][s][ ][S][u][s][p][e][n][d][e][d][,][ ][c][a][n][n][o][t][ ][a][l][l][o][c][a][t][e][ ][r][e][s][o][u][r][c][e][s][ ][t][o][ ][a][p][p][l][i][c][a][t][i][o][n][s]',
0, 1);
insert into ERROR_SOURCE (ID, ERROR_NAME, SYSTEM, HOST, MESSAGE, WORKFLOW_ID, SYSTEM_ID) values
(1, 'Melius-suspended-datasource',  
'[P][o][o][l][ ][a-zA-Z]*[ ][i][s][ ][S][u][s][p][e][n][d][e][d][,][ ][c][a][n][n][o][t][ ][a][l][l][o][c][a][t][e][ ][r][e][s][o][u][r][c][e][s][ ][t][o][ ][a][p][p][l][i][c][a][t][i][o][n][s]',
1, 1);

-- TASK
/*
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID)
values (           0, 0,     '/home/oracle/rc_weblogic/wls_ss.sh stop', 'ormlprap60', 'EXTERNAL',    null,          null,         null,     1,            null,             null);
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID)
values (           1, 1,     '/home/oracle/rc_weblogic/wls_ss.sh stop', 'ormlprap62', 'EXTERNAL',    null,          null,         null,     1,            null,             null);
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID)
values (           2, 2,     '/home/oracle/rc_weblogic/wls_ss.sh start','ormlprap60', 'EXTERNAL',    null,          null,         null,     1,            null,             null);
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID)
values (           3, 3,     '/home/oracle/rc_weblogic/wls_ss.sh start','ormlprap62', 'EXTERNAL',    null,          null,         null,     1,            null,             null);
*/
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID)
values (           0, 0,     'df -kh',                                  'ormlprap60', 'EXTERNAL',    null,          null,         null,     1,            null,             null);
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID)
values (           1, 1,     null,                                      null,         'IF_ELSE',     null,          '>',          '90',     1,            null,             null);
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID)
values (           2, 0,     'rm *',                                    'ormlprap60', 'EXTERNAL',    null,          null,         null,     null,         1,                null);
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID)
values (           3, 1,     null,                                      null,         'SLEEPING',    5000,          null,         null,     null,         1,                null);
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID)
values (           4, 2,     'restart.sh',                              'ormlprap60', 'EXTERNAL',    null,          null,         null,     null,         1,                null);
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID)
values (           5, 0,     'df -kh',                                  'ormlprap60', 'EXTERNAL',    null,          null,         null,     null,         null,             1);
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID)
values (           6, 1,     null,                                      null,         'IF_ELSE',     null,          '<=',         '50',     null,         null,             1);
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID)
values (           7, 0,     null,                                      null,         'SLEEPING',    6000,          null,         null,     null,         6,                null);
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID)
values (           8, 1,     'send_sms.sh',                             'mail.group', 'EXTERNAL',    null,          null,         null,     null,         6,                null);
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID)
values (           9, 2,     null,                                      null,         'SLEEPING',    4000,          null,         null,     1,            null,             null);
insert into TASK (ID, ORDR, COMMAND,                                    HOST,        INTERNAL_TASK, SLEEPING_TIME, IF_OPERATION, IF_VALUE, WORKFLOW_ID, PRIMARY_TASK_ID, SECONDARY_TASK_ID)
values (          10, 3,     'send_mail.sh',                            'sms.g.net',  'EXTERNAL',    null,          null,         null,     1,            null,             null);
