from django.conf.urls import url
from django.contrib.messages.api import success

from . import views

urlpatterns = [
	# for managing the workflow entities
    url(r'^admin/workflow?$',                                         views.WorkflowList.as_view(),            name = 'admin_workflow_list'),
    url(r'^admin/workflow/(?P<pk>[0-9]+)/update$',                    views.WorkflowUpdate.as_view(),          name = 'admin_workflow_update'),
    url(r'^admin/workflow/create$',                                   views.WorkflowCreate.as_view(),          name = 'admin_workflow_create'),
    url(r'^admin/workflow/(?P<pk>[0-9]+)/delete$',                    views.delete_workflow,                   name = 'admin_workflow_delete'),

	# for REST service
    url(r'^admin/workflow/task/(?P<pk>[0-9]+)$',                      views.WorkflowTask.as_view(),            name = 'admin_workflow_task'),
	url(r'^admin/workflow/(?P<pk>[0-9]+)/tasks$',                     views.get_tasks_of_workflow,             name = 'admin_workflow_tasks'),
	url(r'^admin/workflow/task/(?P<pk>[0-9]+)/move$',                 views.move_task,                         name = 'admin_workflow_move_task'),
    url(r'^admin/workflow/task/insert$',                              views.insert_task,                       name = 'admin_workflow_insert_task'),
]
