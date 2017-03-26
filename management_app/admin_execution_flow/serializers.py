from rest_framework import serializers
from . import models

class TaskSerializer(serializers.ModelSerializer):

    class Meta:
        model = models.Task
        fields = ('id', 'name', 'command', 'os_user', 'host', 'internal_task', 'if_operation', 'if_value', 'execution_flow', 'primary_task', 'secondary_task', 'output_pattern')