from rest_framework import serializers
from . import models

class RecursiveField(serializers.Serializer):
    def to_representation(self, value):
        print('    .................................')
        print('    value: %s - %s' % (value,type(value)))
        print(' ')
        print('    self: %s' % self)
        print(' ')
        print('    self.parent: %s' % self.parent)
        print(' ')
        print('    self.parent.parent: %s' % self.parent.parent)
        print(' ')
        print('    self.parent.parent.__class__: %s' % self.parent.parent.__class__)
        print(' ')
        print('    self.parent.parent.__class__(value, context=self.context): %s' % self.parent.parent.__class__(value, context=self.context))
        print(' ')
        serializer = self.parent.parent.__class__(value, context=self.context)
        print('    serializer.data: %s' % serializer.data)
        print(' ')
        return serializer.data


class SystmSerializer(serializers.ModelSerializer):
    children = RecursiveField(many = True, read_only = True)

    class Meta:
        model = models.Systm
        fields = ('id', 'name', 'type', 'host', 'log_path', 'log_header_pattern', 'description', 'log_level', 'maintenance_window', 'children')
