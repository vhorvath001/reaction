from django.db import models
from django.utils.six import with_metaclass


class SimpleEnumField(with_metaclass(models.SubfieldBase, models.IntegerField)):
    def __init__(self, enum_type, **kwargs):
        self.enum = enum_type
        choices = [(e.value, e.name) for e in enum_type]
        super(SimpleEnumField, self).__init__(choices=choices, **kwargs)

    def deconstruct(self):
        name, path, args, kwargs = super(SimpleEnumField, self).deconstruct()
        kwargs['enum_type'] = self.enum
        kwargs.pop('choices', None)
        return name, path, args, kwargs

    def get_prep_value(self, value):
        return value.value

    def to_python(self, value):
        return self.enum(value)
