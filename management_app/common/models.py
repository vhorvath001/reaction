from django.db import models
from django.contrib.auth.models import User

class Profile(models.Model):
    user = models.OneToOneField(User, on_delete=models.CASCADE)
    access_groups = models.CharField(max_length=500, blank=True)

    class Meta:
        db_table = 'PROFILE'
        default_permissions = ()


class Token(models.Model):
    uid = models.CharField(max_length=40, blank=False)
    username = models.CharField(max_length=400, blank=False)
    already_used = models.BooleanField()
    endpoint = models.CharField(max_length=4000, blank=False)
    session_key = models.CharField(max_length=40, blank=False)

    class Meta:
        db_table = 'TOKEN'
        default_permissions = ()
