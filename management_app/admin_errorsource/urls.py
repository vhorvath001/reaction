from django.conf.urls import url
from django.contrib.messages.api import success

from . import views

urlpatterns = [
    url(r'^admin/errorsource(?:/)?$',                                         views.ErrorSourceList.as_view(),                  name = 'admin_errorsource_list'),

    url(r'^admin/errorsource/(?P<pk>[0-9]+)/update$',                         views.ErrorSourceUpdate.as_view(),                name = 'admin_errorsource_update'),

    url(r'^admin/errorsource/create$',                                        views.ErrorSourceCreate.as_view(),                name='admin_errorsource_create'),

    url(r'^admin/errorsource/(?P<pk>[0-9]+)/delete$',                         views.delete_errorsource,                         name = 'admin_errorsource_delete'),

]
