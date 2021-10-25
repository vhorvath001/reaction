from rest_framework import serializers
from . import models
from admin_input_source_type.models import InputSourceType

class RecursiveField(serializers.Serializer):
    def to_representation(self, value):
        serializer = self.parent.parent.__class__(value, context=self.context)
        return serializer.data


class SystemSerializer(serializers.ModelSerializer):
    children = RecursiveField(many = True, read_only = True)
    log_header_pattern = serializers.CharField(trim_whitespace=False)

    class Meta:
        model = models.Systm
        fields = ('id', 'name', 'type', 'host', 'log_path', 'log_header_pattern', 'description', 'log_level',
                  'maintenance_window', 'children', 'input_source_type')


class InputSourceTypeSerializer(serializers.ModelSerializer):

    class Meta:
        model = InputSourceType
        fields = ('name', 'code', 'data_type', 'namespaces', 'path_to_identifiers')
