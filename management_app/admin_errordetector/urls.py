from django.conf.urls import url

from . import views

urlpatterns = [
    url(r'^admin/errordetector$',                                         views.ErrorDetectorList.as_view(),                  name = 'admin_errordetector_list'),

    url(r'^admin/errordetector/(?P<pk>[0-9]+)/update$',                   views.ErrorDetectorUpdate.as_view(),                name = 'admin_errordetector_update'),

    url(r'^admin/errordetector/create$',                                  views.ErrorDetectorCreate.as_view(),                name = 'admin_errordetector_create'),

    url(r'^admin/errordetector/(?P<pk>[0-9]+)/delete$',                   views.delete_errordetector,                         name = 'admin_errordetector_delete'),

]
