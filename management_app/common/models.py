from django.db import models
from django.contrib.auth.models import User

class Profile(models.Model):
    user = models.OneToOneField(User, on_delete=models.CASCADE)
    access_groups = models.TextField(blank=True)
    dashboard_autorefresh = models.CharField(max_length=50, blank=True, null=True)
    dashboard_p1_dateperiod = models.CharField(max_length=50, blank=True, null=True)
    dashboard_p2_dateperiod = models.CharField(max_length=50, blank=True, null=True)
    dashboard_p3_dateperiod = models.CharField(max_length=50, blank=True, null=True)
    dashboard_p4_dateperiod = models.CharField(max_length=50, blank=True, null=True)

    class Meta:
        db_table = 'PROFILE'
        default_permissions = ()