from django.db import models
from admin_system.models import ParentModel, Systm
import admin_workflow.models


# https://docs.djangoproject.com/en/1.9/topics/db/models/#automatic-primary-key-fields
# https://docs.djangoproject.com/en/1.9/ref/models/fields/#field-types


# ################################## ErrorSource ##################################
class ErrorSource(ParentModel):
    error_name = models.CharField(max_length=200, blank=False, unique=True)
    message_pattern = models.CharField(max_length=200)
    activated = models.BooleanField(default=False)
    workflow = models.ForeignKey("admin_workflow.Workflow", on_delete=models.DO_NOTHING)
    systm = models.ForeignKey(Systm, on_delete=models.DO_NOTHING)

    class Meta:
        db_table = 'ERROR_SOURCE'

    def __str__(self):
        return "Name: {}\nMessage pattern: {}\nActivated: {}".format(self.error_name, self.message_pattern, self.activated)
