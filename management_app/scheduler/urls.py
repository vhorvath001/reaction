from django.conf.urls import url
from . import views

urlpatterns = [
    url(r'^scheduler/list$',                  views.SchedulerList.as_view(),          'scheduler_list')
]
