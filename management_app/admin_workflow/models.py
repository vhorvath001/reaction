from django.db import models
from admin_system.models import ParentModel, Systm
import admin_errorsource.models

# https://docs.djangoproject.com/en/1.9/topics/db/models/#automatic-primary-key-fields
# https://docs.djangoproject.com/en/1.9/ref/models/fields/#field-types


# ################################## Workflow ##################################
class Workflow(ParentModel):
	name = models.CharField(max_length=200)
	time_between_exec = models.IntegerField
	multiple_events_cnt = models.IntegerField
	multiple_events_timefr = models.IntegerField

	class Meta:
		db_table = 'WORKFLOW'


# ################################## ScheduledEvent ##################################
class ScheduledEvent(ParentModel):
	reason = models.CharField(max_length=4000)
	cron_expression = models.CharField(max_length=20)
	workflow = models.ForeignKey(Workflow, on_delete=models.CASCADE)

	class Meta:
		db_table = 'SCHEDULED_EVENT'


# ################################## Task ##################################
class Task(ParentModel):
	name = models.CharField(max_length=40, unique=True)
	ordr = models.IntegerField
	command = models.CharField(max_length=400)
	host = models.CharField(max_length=100)
	internal_task = models.CharField(choices=ParentModel.INTERNAL_TASKS, max_length = 40)
	sleeping_time = models.IntegerField
	if_operation = models.CharField(choices=ParentModel.OPERATIONS, max_length = 40)
	if_value = models.CharField(max_length=100)
	workflow = models.ForeignKey(Workflow, on_delete=models.CASCADE)
	primary_task = models.ForeignKey('self', on_delete=models.CASCADE, related_name='Task_primary_task')
	secondary_task = models.ForeignKey('self', on_delete=models.CASCADE, related_name='Task_secondary_task')

	class Meta:
		db_table = 'TASK'


# ################################## Event ##################################
class Event(ParentModel):
	identifier = models.CharField(max_length = 40)
	log_level = models.CharField(choices = ParentModel.LOG_LEVELS, max_length = 40)
	event_type = models.CharField(choices = ParentModel.EVENT_TYPES, max_length = 40)
	message = models.TextField()
	start_date = models.DateTimeField
	end_date = models.DateTimeField
	first_event_arrived = models.DateTimeField
	successful = models.BooleanField
	reason = models.CharField(max_length=4000)
	workflow = models.ForeignKey(Workflow, on_delete=models.DO_NOTHING)
	error_source = models.ForeignKey("admin_errorsource.ErrorSource", on_delete=models.DO_NOTHING)
	systm = models.ForeignKey(Systm, on_delete=models.DO_NOTHING)
	scheduled_event = models.ForeignKey(ScheduledEvent, on_delete=models.DO_NOTHING)

	class Meta:
		db_table = 'EVENT'


# ################################## EventLife ##################################
class EventLife(ParentModel):
	date = models.DateTimeField
	ordr = models.IntegerField
	result = models.TextField
	ext_command_successful = models.BooleanField
	status = models.CharField(choices = ParentModel.EVENT_STATUSES, max_length = 40)
	history = models.TextField(max_length=8000)
	error_message = models.TextField
	event = models.ForeignKey(Event, on_delete = models.CASCADE)
	task = models.ForeignKey(Task, on_delete = models.DO_NOTHING)

	class Meta:
		db_table = 'EVENT_LIFE'


# ################################## CommandsToBeExecuted ##################################
class CommandsToBeExecuted(ParentModel):
	is_executed = models.BooleanField
	event_life = models.ForeignKey(EventLife, on_delete = models.CASCADE)

	class Meta:
		db_table = 'COMMANDS_TO_BE_EXECUTED'


# ################################## ScheduledTask ##################################
class ScheduledTask(ParentModel):
	scheduled_start_date = models.DateTimeField
	is_started = models.BooleanField
	event = models.ForeignKey(Event, on_delete = models.CASCADE)

	class Meta:
		db_table = 'SCHEDULED_TASK'