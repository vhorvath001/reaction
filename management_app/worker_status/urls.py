from django.conf.urls import url
from . import views

urlpatterns = [
	url(r'^worker_status$',             views.index,             name = 'worker_status'),

]