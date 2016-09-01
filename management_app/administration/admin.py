from django.contrib import admin
from administration.models import Systm


class SystmAdmin(admin.ModelAdmin):
    pass

admin.site.register(Systm, SystmAdmin)