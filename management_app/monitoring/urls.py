from django.conf.urls import url
from . import views

urlpatterns = [
	url(r'^monitoring$',                                              views.MonitoringList.as_view(),                name = 'monitoring_list'),
	url(r'^monitoring/details/(?P<pk>[0-9]+)$',                       views.MonitoringDetailsView.as_view(),         name = 'monitoring_details'),

    url(r'^monitoring/restart/(?P<pk>[0-9]+)$',                       views.restart_eventlife,                       name = 'monitoring_restart'),
	
	# for REST service
	url(r'^monitoring/event_life/(?P<pk>[0-9]+)/history$',  		  views.get_history_of_event_life,               name = 'monitoring_event_life_history'),
	url(r'^monitoring/event_life/(?P<pk>[0-9]+)/(?P<what>[a-z ]+)$',  views.get_full_text_of_event_life,             name = 'monitoring_event_life_full'),

]