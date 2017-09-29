from django.conf.urls import url
from . import views

urlpatterns = [
	url(r'^statistics/by_flow$',                views.index,             name = 'stat_by_flow'),

]