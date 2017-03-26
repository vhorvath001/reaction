from django.conf.urls import url
from . import views

urlpatterns = [
	url(r'^executor$',                                          views.index,                 name = 'executor'),

    url(r'^executor/view_or_start$',            views.view_or_start,     name = 'executor_view_or_start'),


]