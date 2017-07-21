from django.conf.urls import url
from . import views

urlpatterns = [

    url(r'^authentication/check$',           views.check_token,                     name='authentication_check'),
]
