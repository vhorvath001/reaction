from django.db import models
from admin_system.models import ParentModel, Systm
from concurrency.fields import IntegerVersionField

# ################################## ErrorDetector ##################################
class ErrorDetector(ParentModel):
    name = models.CharField(max_length=200, blank=False, unique=True)
    message_pattern = models.CharField(max_length=200)
    activated = models.BooleanField(default=False)
    confirmation_needed = models.BooleanField(default=False)
    multiple_events_cnt = models.IntegerField(blank=True, null=True)
    multiple_events_timefr = models.IntegerField(blank=True, null=True)
    execution_flow = models.ForeignKey("admin_execution_flow.ExecutionFlow", on_delete=models.DO_NOTHING)
    systm = models.ForeignKey(Systm, on_delete=models.DO_NOTHING)
    version = IntegerVersionField()

    class Meta:
        db_table = 'ERROR_DETECTOR'
        default_permissions = ()

    def __str__(self):
        return "Name: {}\nMessage pattern: {}\nConfirmation needed: {}\nActivated: {}".format(self.name,
                                                                                              self.message_pattern,
                                                                                              self.confirmation_needed,
                                                                                              self.activated)
