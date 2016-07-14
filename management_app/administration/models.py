from django.db import models
from django_enumfield import enum
from . import const
from . import utils


class Systm(models.Model):
# https://docs.djangoproject.com/en/1.9/topics/db/models/#automatic-primary-key-fields
#	id = models.
# https://docs.djangoproject.com/en/1.9/ref/models/fields/#field-types
	name = models.CharField(max_length = 200)
	host = models.CharField(max_length = 100)
	log_path = models.CharField(max_length = 1000)
	log_header_pattern = models.CharField(max_length = 1000)
	description = models.TextField()
	type = utils.SimpleEnumField(const.SystmTypeStyle)
#	log_level = enum.EnumField(const.LogLevelStyle)
