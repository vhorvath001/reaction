from django.db import models
from admin_system.models import ParentModel, Systm

# https://docs.djangoproject.com/en/1.9/topics/db/models/#automatic-primary-key-fields
# https://docs.djangoproject.com/en/1.9/ref/models/fields/#field-types


# ################################## ExecutionFlow ##################################
class ExecutionFlow(ParentModel):
	name = models.CharField(max_length=200, unique=True)
	time_between_exec = models.IntegerField(blank = True, null = True)
	multiple_events_cnt = models.IntegerField(blank = True, null = True)
	multiple_events_timefr = models.IntegerField(blank = True, null = True)
	confirmation_needed = models.BooleanField(default=False)
	execution_time = models.IntegerField(blank = True, null = True)
	status = models.CharField(choices=ParentModel.EXECUTION_FLOW_STATUSES, max_length=40, blank = True, null = True)
	access_group = models.CharField(max_length=1000, blank = True, null = True)
	error_mail_sending_active = models.BooleanField(default=False)
	error_mail_sending_recipients = models.CharField(max_length=4000, blank = True, null = True)
	start_mail_sending_active = models.BooleanField(default=False)
	start_mail_sending_recipients = models.CharField(max_length=4000, blank = True, null = True)
	hosts  = models.CharField(max_length=2000, blank = True, null = True)
	
	class Meta:
		db_table = 'EXECUTION_FLOW'
		default_permissions = ()
		
	def __str__(self):
		return "Name: {}\nConfirmation needed: {}\nExecution Time: {}\nStatus: {}".format(self.name,
		                                                                                  self.confirmation_needed,
		                                                                                  "" if self.execution_time is None else self.execution_time,
		                                                                                  self.status)


# ################################## Task ##################################
class Task(ParentModel):
	name = models.CharField(max_length=200)
	ordr = models.IntegerField(default=1)
	command = models.CharField(max_length=400, blank = True, null = True)
	os_user = models.CharField(max_length=200, blank=True, null=True)
	host = models.CharField(max_length=100, blank = True, null = True)
	internal_task = models.CharField(choices=ParentModel.INTERNAL_TASKS, max_length = 40)
	if_operation = models.CharField(choices=ParentModel.OPERATIONS, max_length = 40, blank = True, null = True)
	if_value = models.CharField(max_length=100, blank = True, null = True)
	if_value_number = models.NullBooleanField(blank = True, null = True)
	output_pattern = models.CharField(max_length=300, blank = True, null = True)
	mail_recipients = models.CharField(max_length=1000, blank = True, null = True)
	mail_subject = models.CharField(max_length=300, blank = True, null = True)
	mail_content = models.CharField(max_length=10000, blank=True, null=True)
	execution_flow = models.ForeignKey(ExecutionFlow, on_delete=models.CASCADE, blank = True, null = True)
	primary_task = models.ForeignKey('self', on_delete=models.CASCADE, related_name='Task_primary_task', blank = True, null = True)
	secondary_task = models.ForeignKey('self', on_delete=models.CASCADE, related_name='Task_secondary_task', blank = True, null = True)

	class Meta:
		db_table = 'TASK'
		default_permissions = ()
		unique_together = (('name', 'execution_flow'),
		                   ('name', 'primary_task'),
		                   ('name', 'secondary_task'))

	def __str__(self):
		return "Name: {}\nType: {}\nCommand: {}\nHost: {}\nOS user: {}\nIf condition: {}\nMail recipients: {}\nMail subject {}\nMail content: {}"\
			.format(self.name,
		            self.internal_task,
		            ("" if self.command is None else self.command),
		            ("" if self.host is None else self.host),
		            ("" if self.os_user is None else self.os_user),
		            ("" if self.if_operation is None else self.if_operation)+" "+("" if self.if_value==None else self.if_value),
		            ("" if self.mail_recipients is None else self.mail_recipients),
		            ("" if self.mail_subject is None else self.mail_subject),
		            ("" if self.mail_content is None else self.mail_content))
