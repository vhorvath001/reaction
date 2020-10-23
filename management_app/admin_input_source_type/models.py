from django.db import models
from admin_system.models import ParentModel

# ################################## InputSourceType ##################################

class InputSourceType(ParentModel):
    DATA_TYPES = (
        ('XML', 'XML'),
        ('JSON', 'JSON')
    )
    AUTHENTICATION_TYPE = (
        ('NONE', 'None'),
        ('SECRET', 'Secret'),
        ('BASIC_AUTH', 'Basic Auth')
    )

    name = models.CharField(max_length=200, blank=False, unique=True)
    code = models.CharField(max_length=40, blank=False, unique=True)
    data_type = models.CharField(choices=DATA_TYPES, max_length=4, blank=False)
    path_to_error_message = models.CharField(max_length=300, blank=False)
    namespaces = models.CharField(max_length=2000, blank=True, null=True)
    path_to_identifiers = models.CharField(max_length=3000, blank=True, null=True)
    enforce_ssl = models.BooleanField(default=False)
    authentication_type = models.CharField(choices=AUTHENTICATION_TYPE, max_length=10, blank=False, default='NONE')
    secret = models.CharField(max_length=100, blank=True, null=True)
    user = models.CharField(max_length=100, blank=True, null=True)

    class Meta:
        db_table = 'INPUT_SOURCE_TYPE'
        default_permissions = ()

    def __str__(self):
        return "Name: {}\nCode: {}\nTransformation code: {}\nData tyoe: {}".format(self.name,
                                                                    self.code,
                                                                    self.data_type)
