from django.conf.urls import url
from . import views

urlpatterns = [
	url(r'^monitoring/list$',            views.MonitoringList.as_view(),             name = 'monitoring_list'),
]