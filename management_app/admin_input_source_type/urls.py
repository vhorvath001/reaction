from django.conf.urls import url

from . import views
urlpatterns = [
    url(r'^administration/input_source_type$',                                         views.InputSourceTypeList.as_view(),                  name = 'admin_input_source_type_list'),

    url(r'^administration/input_source_type/(?P<pk>[0-9]+)/update$',                   views.InputSourceTypeUpdate.as_view(),                name = 'admin_input_source_type_update'),

    url(r'^administration/input_source_type/create$',                                  views.InputSourceTypeCreate.as_view(),                name = 'admin_input_source_type_create'),

    url(r'^administration/input_source_type/(?P<pk>[0-9]+)/delete$',                   views.delete_input_source_type,                       name = 'admin_input_source_type_delete'),

    # for REST service
    url(r'^administration/input_source_type/check$',                                   views.send_identifiers_to_be_tested,                  name='send_identifiers_to_be_tested'),

]
