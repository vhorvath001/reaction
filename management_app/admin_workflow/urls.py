from django.conf.urls import url
from django.contrib.messages.api import success

from . import views

urlpatterns = [
    url(r'^admin/workflow?$',                                         views.WorkflowList.as_view(),            name = 'admin_workflow_list'),

    url(r'^admin/workflow/(?P<pk>[0-9]+)/update$',                    views.WorkflowUpdate.as_view(),          name = 'admin_workflow_update'),

    url(r'^admin/workflow/create$',                                   views.WorkflowCreate.as_view(),          name = 'admin_workflow_create'),

    url(r'^admin/workflow/(?P<pk>[0-9]+)/delete$',                    views.delete_workflow,                   name = 'admin_workflow_delete'),

    url(r'^admin/workflow/task/(?P<pk>[0-9]+)$',                      views.WorkflowTask.as_view(),            name = 'admin_workflow_task'),
]
