from django.conf.urls import url
from . import views

urlpatterns = [
    url(r'^statistics/by_system$',                views.index,             name = 'stat_by_system'),
]