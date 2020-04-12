from django.db import models
from admin_system.models import ParentModel

# ################################## InputSourceType ##################################
class InputSourceType(ParentModel):
    name = models.CharField(max_length=200, blank=False, unique=True)
    code = models.CharField(max_length=40, blank=False, unique=True)
    transformation_code = models.CharField(max_length=4000, blank=True, null=True)

    class Meta:
        db_table = 'INPUT_SOURCE_TYPE'
        default_permissions = ()

    def __str__(self):
        return "Name: {}\nCode: {}\nTransformation code: {}".format(self.name,
                                                                    self.code,
                                                                    self.transformation_code)
