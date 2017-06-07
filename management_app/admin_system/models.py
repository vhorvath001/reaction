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
	INITIATORS = (
		('BY_LOG', 'BY_LOG'),
		('MANUALLY', 'MANUALLY'),
		('BY_SCHEDULER', 'BY_SCHEDULER'),
	)
	INTERNAL_TASKS = (
		('IF_ELSE', 'If-else internal task'),
		('EXTERNAL' , 'External task'),
		('EMAIL_SENDING', 'Email sending task'),
	)
	OPERATIONS = (
		('GREATER_THAN', '>'),
		('GREATER_THAN_OR_EQUAL_TO' , '>='),
		('EQUAL_TO', '='),
		('LESS_THAN_OR_EQUAL_TO' ,'<='),
		('LESS_THAN' , '<'),
	)
	EVENT_STATUSES = (
		('CONFIRMATION_NEEDED', 'CONFIRMATION_NEEDED'),
		('CONFIRMED', 'CONFIRMED'),
		('REJECTED', 'REJECTED'),
		('SCHEDULED', 'SCHEDULED'),
		('WAITING_FOR_OTHERS', 'WAITING_FOR_OTHERS'),
		('IGNORED', 'IGNORED'),
		('STARTED', 'STARTED'),
		('WAITING_FOR_EXECUTION', 'WAITING_FOR_EXECUTION'),
		('EXECUTION_STARTED', 'EXECUTION_STARTED'),
		('INTERNAL_ERROR', 'INTERNAL_ERROR'),
		('FAILED', 'FAILED'),
		('FINISHED', 'FINISHED'),
		('CANCELLED', 'CANCELLED')
	)
	EXECUTION_FLOW_STATUSES = (
		('INVALID', 'INVALID'),
		('VALID', 'VALID'),
		('FROZEN', 'FROZEN')
	)

	def __str__(self):
		field_values = []
		for field in self._meta.fields:
			field_values.append(str(field.name) + ":'" + str(getattr(self, str(field.name), '')) + "'" )
		return self.__class__.__name__ + '{' + ', '.join(field_values) + '}'

	class Meta:
		abstract = True


# ################################## Systm ##################################
class Systm(ParentModel):
	name = models.CharField(max_length=200, blank=False, unique=True)
	host = models.CharField(max_length=100, blank=True, null=True)
	log_path = models.CharField(max_length=1000, blank=True, null=True)
	log_header_pattern = models.CharField(max_length=1000, blank=True, null=True)
	description = models.TextField(blank = True, null = True)
	type = models.CharField(choices=ParentModel.SYSTM_TYPES, max_length=40)
	log_level = models.CharField(choices=ParentModel.LOG_LEVELS, max_length=40, blank=True, null=True)
	maintenance_window = models.CharField(max_length=1000, blank=True, null=True)
	parent = models.ForeignKey('self', on_delete=models.CASCADE, blank=True, null=True, related_name="children")

	class Meta:
		db_table = 'SYSTM'
		default_permissions = ()
	
	def __str__(self):
		return "%s [%s]" % (self.name, self.type)
