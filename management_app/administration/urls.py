from django.conf.urls import url
from django.contrib.messages.api import success

from . import views

urlpatterns = [
    url(r'^admin/systm(?:/)?$',                 views.SystmList.as_view(),                                   name = 'admin_systm_list'),
    url(r'^admin/systm(?:/(?P<parent_id>[0-9]*))?$',                 views.SystmList.as_view(),                                   name = 'admin_systm_list'),



    url(r'^admin/systm/(?P<pk>[0-9]+)/update$',
        views.SystmUpdate.as_view(),
        name = 'admin_systm_update'),

    url(r'^admin/systm/(?P<parent_id>[0-9]+)/create$',
        views.SystmCreate.as_view(),
        name = 'admin_systm_create'),
    url(r'^admin/systm/create$',
        views.SystmCreate.as_view(),
        name='admin_systm_create'),

    url(r'^admin/systm/(?P<pk>[0-9]+)/delete$',
        views.delete_systm,
        name = 'admin_systm_delete'),

    url(r'^admin/systm/tree$',
        views.SystmTreeList.as_view(),
        name='admin_systm_tree')

]
