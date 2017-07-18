from django.conf.urls import url
from . import views

urlpatterns = [

    url(r'^authentication/check/(?P<token>.+)$',           views.check_token,                     name='authentication_check'),
]
