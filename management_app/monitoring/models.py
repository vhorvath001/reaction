from django.db import models
from admin_system.models import ParentModel, Systm
import admin_errorsource.models
from admin_workflow.models import Workflow, ScheduledEvent, Task
from admin_system.models import ParentModel


# ################################## Event ##################################
class Event(ParentModel):
	identifier = models.CharField(max_length = 40)
	log_level = models.CharField(choices = ParentModel.LOG_LEVELS, max_length = 40)
	event_type = models.CharField(choices = ParentModel.EVENT_TYPES, max_length = 40)
	message = models.TextField(blank = True, null = True)
	start_date = models.DateTimeField(blank = True, null = True)
	end_date = models.DateTimeField(blank = True, null = True)
	first_event_arrived = models.DateTimeField(blank = True, null = True)
	successful = models.BooleanField(default=False)
	reason = models.CharField(max_length=4000)
	workflow = models.ForeignKey(Workflow, on_delete=models.DO_NOTHING)
	error_source = models.ForeignKey("admin_errorsource.ErrorSource", on_delete=models.DO_NOTHING)
	systm = models.ForeignKey(Systm, on_delete=models.DO_NOTHING)
	scheduled_event = models.ForeignKey(ScheduledEvent, on_delete=models.DO_NOTHING, blank=True, null=True)

	class Meta:
		db_table = 'EVENT'


# ################################## EventLife ##################################
class EventLife(ParentModel):
	date = models.DateTimeField(blank = True, null = True)
	ordr = models.IntegerField(default=1)
	result = models.TextField(blank = True, null = True)
	ext_command_successful = models.BooleanField(default=False)
	status = models.CharField(choices = ParentModel.EVENT_STATUSES, max_length = 40)
	history = models.TextField(max_length=8000, blank=True, null=True)
	error_message = models.TextField(blank = True, null = True)
	event = models.ForeignKey(Event, on_delete = models.CASCADE)
	task = models.ForeignKey(Task, on_delete = models.DO_NOTHING)

	class Meta:
		db_table = 'EVENT_LIFE'
		
		
# ################################## CommandsToBeExecuted ##################################
class CommandsToBeExecuted(ParentModel):
	is_executed = models.BooleanField(default=False)
	event_life = models.ForeignKey(EventLife, on_delete = models.CASCADE)

	class Meta:
		db_table = 'COMMANDS_TO_BE_EXECUTED'


# ################################## ScheduledTask ##################################
class ScheduledTask(ParentModel):
	scheduled_start_date = models.DateTimeField(blank = True, null = True)
	is_started = models.BooleanField(default=False)
	event = models.ForeignKey(Event, on_delete = models.CASCADE)

	class Meta:
		db_table = 'SCHEDULED_TASK'