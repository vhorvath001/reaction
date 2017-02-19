from django.db import models
from admin_system.models import ParentModel, Systm
import admin_errorsource.models

# https://docs.djangoproject.com/en/1.9/topics/db/models/#automatic-primary-key-fields
# https://docs.djangoproject.com/en/1.9/ref/models/fields/#field-types


# ################################## Workflow ##################################
class Workflow(ParentModel):
	name = models.CharField(max_length=200)
	time_between_exec = models.IntegerField(blank = True, null = True)
	multiple_events_cnt = models.IntegerField(blank = True, null = True)
	multiple_events_timefr = models.IntegerField(blank = True, null = True)
	confirmation_needed = models.BooleanField(default=False)
	class Meta:
		db_table = 'WORKFLOW'
	def __str__(self):
		return "{0}".format(self.name)



# ################################## ScheduledEvent ##################################
class ScheduledEvent(ParentModel):
	reason = models.CharField(max_length=4000)
	cron_expression = models.CharField(max_length=20)
	workflow = models.ForeignKey(Workflow, on_delete=models.CASCADE)

	class Meta:
		db_table = 'SCHEDULED_EVENT'


# ################################## Task ##################################
class Task(ParentModel):
	name = models.CharField(max_length=40)
	ordr = models.IntegerField(default=1)
	command = models.CharField(max_length=400, blank = True, null = True)
	host = models.CharField(max_length=100, blank = True, null = True)
	internal_task = models.CharField(choices=ParentModel.INTERNAL_TASKS, max_length = 40)
	sleeping_time = models.IntegerField(blank = True, null = True)
	if_operation = models.CharField(choices=ParentModel.OPERATIONS, max_length = 40, blank = True, null = True)
	if_value = models.CharField(max_length=100, blank = True, null = True)
	output_pattern = models.CharField(max_length=300, blank = True, null = True)
	workflow = models.ForeignKey(Workflow, on_delete=models.CASCADE, blank = True, null = True)
	primary_task = models.ForeignKey('self', on_delete=models.CASCADE, related_name='Task_primary_task', blank = True, null = True)
	secondary_task = models.ForeignKey('self', on_delete=models.CASCADE, related_name='Task_secondary_task', blank = True, null = True)

	class Meta:
		db_table = 'TASK'
		unique_together = ('name', 'workflow')
		unique_together = ('name', 'primary_task')
		unique_together = ('name', 'secondary_task')