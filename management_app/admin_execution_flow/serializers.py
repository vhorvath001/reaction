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

    def __init__(self, *args, **kwargs):
        # initialize fields
        super(TaskSerializer, self).__init__(*args, **kwargs)
        # if the task is an EMAIL_SENDING then the recipients, subject and content fields are mandatory
        if type(self.instance) is models.Task:
            if self.instance.internal_task == 'EMAIL_SENDING':
                self.fields['mail_recipients'] = serializers.CharField(trim_whitespace=False, allow_blank=False, allow_null=False)
                self.fields['mail_subject'] = serializers.CharField(trim_whitespace=False, allow_blank=False, allow_null=False)
                self.fields['mail_content'] = serializers.CharField(trim_whitespace=False, allow_blank=False, allow_null=False)
            elif self.instance.internal_task == 'EXTERNAL':
                self.fields['command'] = serializers.CharField(trim_whitespace=False, allow_blank=True, allow_null=True)
                self.fields['host'] = serializers.CharField(allow_blank=False, allow_null=False)
            elif self.instance.internal_task == 'IF_ELSE':
                self.fields['if_value'] = serializers.CharField(trim_whitespace=False, allow_blank=False, allow_null=False)


class ExecutionFlowSerializer(serializers.ModelSerializer):
    name = serializers.CharField(trim_whitespace=False, allow_blank=True, allow_null=True)

    class Meta:
        model = models.ExecutionFlow
        fields = ('id', 'name',)