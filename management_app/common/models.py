from django.db import models
from django.contrib.auth.models import User

class Profile(models.Model):
    user = models.OneToOneField(User, on_delete=models.CASCADE)
    access_groups = models.TextField(blank=True)

    class Meta:
        db_table = 'PROFILE'
        default_permissions = ()