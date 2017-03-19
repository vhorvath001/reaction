from django.db import models
from admin_system.models import ParentModel
from admin_execution_flow.models import ExecutionFlow

# ################################## ScheduledExecutionFlow ##################################
class ScheduledExecutionFlow(ParentModel):
    name = models.CharField(max_length=200)
    reason = models.CharField(max_length=4000)
    cron_expression = models.CharField(max_length=20)
    execution_flow = models.ForeignKey(ExecutionFlow, on_delete=models.CASCADE)

    class Meta:
        db_table = 'SCHEDULED_EXECUTION_FLOW'