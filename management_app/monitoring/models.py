from django.db import models
from admin_system.models import ParentModel, Systm
import admin_errordetector.models
from admin_execution_flow.models import ExecutionFlow, Task
from scheduler.models import ScheduledExecutionFlow
from admin_system.models import ParentModel


# ################################## Event ##################################
class Event(ParentModel):
	identifier = models.CharField(max_length = 40)
	log_level = models.CharField(choices = ParentModel.LOG_LEVELS, max_length = 40, blank = True, null = True)
	initiated_by = models.CharField(choices = ParentModel.INITIATORS, max_length = 40, default='BY_LOG')
	status = models.CharField(choices = ParentModel.EVENT_STATUSES, max_length = 40)
	message = models.TextField(blank = True, null = True)
	start_date = models.DateTimeField(blank = True, null = True)
	end_date = models.DateTimeField(blank = True, null = True)
	first_event_arrived = models.DateTimeField(blank = True, null = True)
	multiple_events_counter = models.IntegerField(blank = True, null = True)
	successful = models.NullBooleanField(blank = True, null = True)
	reason = models.CharField(max_length=4000, blank=True, null=True)
	execution_flow = models.ForeignKey(ExecutionFlow, on_delete=models.DO_NOTHING, blank=True, null=True)
	error_detector = models.ForeignKey("admin_errordetector.ErrorDetector", on_delete=models.DO_NOTHING, blank=True, null=True)
	systm = models.ForeignKey(Systm, on_delete=models.DO_NOTHING, blank = True, null = True)
	scheduled_execution_flow = models.ForeignKey(ScheduledExecutionFlow, on_delete=models.DO_NOTHING, blank=True, null=True)

	class Meta:
		db_table = 'EVENT'


# ################################## EventLife ##################################
class EventLife(ParentModel):
	date = models.DateTimeField(blank = True, null = True)
	ordr = models.IntegerField(default=1)
	output = models.TextField(blank = True, null = True)
	extracted_value = models.CharField(max_length = 500, blank = True, null = True)
	ext_command_successful = models.NullBooleanField(blank = True, null = True)
	status = models.CharField(choices = ParentModel.EVENT_STATUSES, max_length = 40)
	history = models.CharField(max_length=2000, blank = True, null = True)
	error_message = models.TextField(blank = True, null = True)
	event = models.ForeignKey(Event, on_delete = models.CASCADE)
	task = models.ForeignKey(Task, on_delete = models.DO_NOTHING, blank = True, null = True)

	class Meta:
		db_table = 'EVENT_LIFE'
		
		
# ################################## CommandsToBeExecuted ##################################
class CommandsToBeExecuted(ParentModel):
	is_executed = models.BooleanField(default=False)
	event_life = models.ForeignKey(EventLife, on_delete = models.CASCADE)

	class Meta:
		db_table = 'COMMANDS_TO_BE_EXECUTED'


# ################################## ScheduledEvent ##################################
class ScheduledEvent(ParentModel):
	scheduled_start_date = models.DateTimeField(blank = True, null = True)
	is_started = models.BooleanField(default=False)
	event = models.ForeignKey(Event, on_delete = models.CASCADE)

	class Meta:
		db_table = 'SCHEDULED_EVENT'