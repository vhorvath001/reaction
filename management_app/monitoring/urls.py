from django.conf.urls import url
from . import views

urlpatterns = [
	url(r'^monitoring$',            views.Monitoring.as_view(),             name = 'monitoring_list'),
]