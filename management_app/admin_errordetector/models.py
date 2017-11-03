from django.db import models
from admin_system.models import ParentModel, Systm
import admin_execution_flow.models


# https://docs.djangoproject.com/en/1.9/topics/db/models/#automatic-primary-key-fields
# https://docs.djangoproject.com/en/1.9/ref/models/fields/#field-types


# ################################## ErrorDetector ##################################
class ErrorDetector(ParentModel):
    name = models.CharField(max_length=200, blank=False, unique=True)
    message_pattern = models.CharField(max_length=200)
    activated = models.BooleanField(default=False)
    multiple_events_cnt = models.IntegerField(blank=True, null=True)
    multiple_events_timefr = models.IntegerField(blank=True, null=True)
    execution_flow = models.ForeignKey("admin_execution_flow.ExecutionFlow", on_delete=models.DO_NOTHING)
    systm = models.ForeignKey(Systm, on_delete=models.DO_NOTHING)

    class Meta:
        db_table = 'ERROR_DETECTOR'
        default_permissions = ()

    def __str__(self):
        return "Name: {}\nMessage pattern: {}\nActivated: {}".format(self.name, self.message_pattern, self.activated)
