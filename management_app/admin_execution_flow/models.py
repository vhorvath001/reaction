from django.db import models
from admin_system.models import ParentModel, Systm
import admin_errordetector.models

# https://docs.djangoproject.com/en/1.9/topics/db/models/#automatic-primary-key-fields
# https://docs.djangoproject.com/en/1.9/ref/models/fields/#field-types


# ################################## ExecutionFlow ##################################
class ExecutionFlow(ParentModel):
	name = models.CharField(max_length=200)
	time_between_exec = models.IntegerField(blank = True, null = True)
	multiple_events_cnt = models.IntegerField(blank = True, null = True)
	multiple_events_timefr = models.IntegerField(blank = True, null = True)
	confirmation_needed = models.BooleanField(default=False)
	execution_time = models.IntegerField(blank = True, null = True)
	
	class Meta:
		db_table = 'EXECUTION_FLOW'
		
	def __str__(self):
		return "Name: {}\nConfirmation needed: {}\nExecution Time: {}".format(self.name, self.confirmation_needed, self.execution_time)



# ################################## ScheduledExecutionFlow ##################################
class ScheduledExecutionFlow(ParentModel):
	reason = models.CharField(max_length=4000)
	cron_expression = models.CharField(max_length=20)
	execution_flow = models.ForeignKey(ExecutionFlow, on_delete=models.CASCADE)

	class Meta:
		db_table = 'SCHEDULED_EXECUTION_FLOW'


# ################################## Task ##################################
class Task(ParentModel):
	name = models.CharField(max_length=40)
	ordr = models.IntegerField(default=1)
	command = models.CharField(max_length=400, blank = True, null = True)
	os_user = models.CharField(max_length=200, blank=True, null=True)
	host = models.CharField(max_length=100, blank = True, null = True)
	internal_task = models.CharField(choices=ParentModel.INTERNAL_TASKS, max_length = 40)
	sleeping_time = models.IntegerField(blank = True, null = True)
	if_operation = models.CharField(choices=ParentModel.OPERATIONS, max_length = 40, blank = True, null = True)
	if_value = models.CharField(max_length=100, blank = True, null = True)
	output_pattern = models.CharField(max_length=300, blank = True, null = True)
	execution_flow = models.ForeignKey(ExecutionFlow, on_delete=models.CASCADE, blank = True, null = True)
	primary_task = models.ForeignKey('self', on_delete=models.CASCADE, related_name='Task_primary_task', blank = True, null = True)
	secondary_task = models.ForeignKey('self', on_delete=models.CASCADE, related_name='Task_secondary_task', blank = True, null = True)

	class Meta:
		db_table = 'TASK'
		unique_together = ('name', 'execution_flow')
		unique_together = ('name', 'primary_task')
		unique_together = ('name', 'secondary_task')

	def __str__(self):
		return "Name: {}\nOrder: {}\nType: {}\nCommand: {}\nIf condition: {}".format(self.name, self.ordr, self.internal_task, self.command, ("" if self.if_operation==None else self.if_operation)+" "+("" if self.if_value==None else self.if_value))
