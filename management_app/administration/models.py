from platform import mac_ver

from django.db import models

# https://docs.djangoproject.com/en/1.9/topics/db/models/#automatic-primary-key-fields
# https://docs.djangoproject.com/en/1.9/ref/models/fields/#field-types


class ParentModel(models.Model):

	LOG_LEVELS = (
		('TRACE', 'TRACE'),
		('DEBUG', 'DEBUG'),
		('INFO', 'INFO'),
		('WARN', 'WARN'),
		('ERROR', 'ERROR'),
		('FATAL', 'FATAL'),
	)
	SYSTM_TYPES = (
		('APPLICATION', 'Application'),
		('GROUP', 'Group'),
		('LOG_FILE', 'Log file'),
	)
	EVENT_TYPES = (
		('INITIATED_BY_LOG', 'INITIATED_BY_LOG'),
		('START_MANUALLY', 'START_MANUALLY'),
		('SCHEDULED', 'SCHEDULED'),
	)
	INTERNAL_TASKS = (
		('IF_ELSE', 'If-else internal task'),
		('EXTERNAL' , 'External task'),
	)
	OPERATIONS = (
		('GREATER_THAN', '>'),
		('GREATER_THAN_OR_EQUAL_TO' , '>='),
		('EQUAL_TO', '='),
		('LESS_THAN_OR_EQUAL_TO' ,'<='),
		('LESS_THAN' , '<'),
	)
	EVENT_STATUSES = (
		('WAITING_FOR_OTHERS','WAITING_FOR_OTHERS'),
		('STARTED', 'STARTED'),
		('WAITING_FOR_EXECUTION', 'WAITING_FOR_EXECUTION'),
		('EXECUTION_STARTED', 'EXECUTION_STARTED'),
		('INTERNAL_ERROR', 'INTERNAL_ERROR'),
		('FINISHED', 'FINISHED'),
	)

	def __str__(self):
		field_values = []
		for field in self._meta.fields:
			field_values.append(str(field.name) + ":'" + str(getattr(self, str(field.name), '')) + "'" )
		return ', '.join(field_values)

	class Meta:
		abstract = True


# ################################## Workflow ##################################
class Workflow(ParentModel):
	name = models.CharField(max_length=200)
	time_between_exec = models.IntegerField
	multiple_events_cnt = models.IntegerField
	multiple_events_timefr = models.IntegerField

	class Meta:
		db_table = 'WORKFLOW'


# ################################## Systm ##################################
class Systm(ParentModel):
	name = models.CharField(max_length=200)
	host = models.CharField(max_length=100, blank = True, null = True)
	log_path = models.CharField(max_length=1000, blank = True, null = True)
	log_header_pattern = models.CharField(max_length=1000, blank = True, null = True)
	description = models.TextField()
	type = models.CharField(choices=ParentModel.SYSTM_TYPES, max_length = 40)
	log_level = models.CharField(choices=ParentModel.LOG_LEVELS, max_length = 40, blank = True, null = True)
	maintenance_window = models.CharField(max_length=100, blank = True, null = True)
	parent = models.ForeignKey('self', on_delete=models.CASCADE, blank = True, null = True, verbose_name="Parent systm")

	class Meta:
		db_table = 'SYSTM'

	def __str__(self):
		return "%s [%s]" % (self.name, self.type)


# ################################## ErrorSource ##################################
class ErrorSource(ParentModel):
	error_name = models.CharField(max_length=200)
	message_pattern = models.CharField(max_length=200)
	workflow = models.ForeignKey(Workflow, on_delete=models.DO_NOTHING)
	systm = models.ForeignKey(Systm, on_delete=models.DO_NOTHING)

	class Meta:
		db_table = 'ERROR_SOURCE'


# ################################## ScheduledEvent ##################################
class ScheduledEvent(ParentModel):
	reason = models.CharField(max_length=4000)
	cron_expression = models.CharField(max_length=20)
	workflow = models.ForeignKey(Workflow, on_delete=models.CASCADE)

	class Meta:
		db_table = 'SCHEDULED_EVENT'


# ################################## Task ##################################
class Task(ParentModel):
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
	error_source = models.ForeignKey(ErrorSource, on_delete=models.DO_NOTHING)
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