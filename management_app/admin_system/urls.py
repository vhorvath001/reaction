from django.conf.urls import url

from . import views

urlpatterns = [
    url(r'^administration/system(?:/)?$',                                                     views.SystemList.as_view(),            name = 'admin_system_list'),
    url(r'^administration/system(?:/(?P<parent_id>[0-9]*))?$',                                views.SystemList.as_view(),            name = 'admin_system_list'),

    url(r'^administration/system/(?P<pk>[0-9]+)/update$',                                     views.SystemUpdate.as_view(),          name = 'admin_system_update'),

    url(r'^administration/system/(?P<parent_id>[0-9]+)/create$',                              views.SystemCreate.as_view(),          name = 'admin_system_create'),
    url(r'^administration/system/create$',                                                    views.SystemCreate.as_view(),          name = 'admin_system_create'),

    url(r'^administration/system/(?P<pk>[0-9]+)/delete$',                                     views.delete_system,                   name = 'admin_system_delete'),

    url(r'^administration/system/tree$',                                                      views.SystemTreeList.as_view(),        name = 'admin_system_tree'),
    
    url(r'^administration/system/log_header_pattern/(?P<pk>[0-9]+)/(?P<logentry>.*)$',        views.check_header_pattern,            name = 'admin_system_check_header_pattern'),

    # for REST service
    url(r'^administration/system/list$',                                                      views.get_systems,                     name = 'admin_system'),
    url(r'^administration/system/input_source_type/(?P<pk>[0-9]+)$',                          views.get_input_source_type,           name = 'admin_system_input_source_type'),
]
