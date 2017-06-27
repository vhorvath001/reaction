from rest_framework import serializers
from . import models

class TaskSerializer(serializers.ModelSerializer):
    output_pattern = serializers.CharField(trim_whitespace=False, allow_blank=True, allow_null=True)
    command = serializers.CharField(trim_whitespace=False, allow_blank=True, allow_null=True)
    if_value = serializers.CharField(trim_whitespace=False, allow_blank=True, allow_null=True)
    if_value_number = serializers.NullBooleanField
    mail_recipients = serializers.CharField(trim_whitespace=False, allow_blank=True, allow_null=True)
    mail_subject = serializers.CharField(trim_whitespace=False, allow_blank=True, allow_null=True)
    mail_content = serializers.CharField(trim_whitespace=False, allow_blank=True, allow_null=True)
    
    class Meta:
        model = models.Task
        fields = ('id', 'name', 'command', 'os_user', 'host', 'internal_task', 'if_operation', 'if_value', 'if_value_number', 'execution_flow', 'primary_task', 'secondary_task', 'output_pattern',
                  'mail_recipients', 'mail_subject', 'mail_content')