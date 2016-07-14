from django_enumfield import enum
from django.utils.deconstruct import deconstructible

# ############################# enum classes ########################################


@deconstructible
class SystmTypeStyle(enum.Enum):

	APPLICATION = 'Application'
	GROUP = 'Group'
	LOG_FILE = 'Log file'

#	labels = {
#		APPLICATION: 'Application',
#		GROUP: 'Group',
#		LOG_FILE: 'Log file'
#	}

	def __init__(self, value):
		self.decontruct = type.MethodType(deconstruct_enum, self)


@deconstructible
class LogLevelStyle(enum.Enum):

	TRACE = 'TRACE'

#	labels = {
#		TRACE: 'TRACE',
#		DEBUG: 'DEBUG',
#		INFO: 'INFO',
#		WARN: 'WARN',
#		ERROR: 'ERROR',
#		FATAL: 'FATAL'
#	}

	def __init__(self, value):
		self.decontruct = type.MethodType(deconstruct_enum, self)

# ############################# util methods ########################################
def deconstruct_enum(self):
	return(
		'%s.%s' % (self.__class__.__module__, self.__class__.__name__), (self.value, ), {}
	)
