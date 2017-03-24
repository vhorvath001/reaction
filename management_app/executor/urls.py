from django.conf.urls import url
from . import views

urlpatterns = [
	url(r'^executor',                                                 views.index,                                  name = 'executor'),

]