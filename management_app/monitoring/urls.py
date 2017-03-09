from django.conf.urls import url
from . import views

urlpatterns = [
	url(r'^monitoring/list$',                                views.MonitoringList.as_view(),                name = 'monitoring_list'),
	url(r'^monitoring/details/(?P<pk>[0-9]+)$',              views.MonitoringDetailsView.as_view(),         name = 'monitoring_details'),
]