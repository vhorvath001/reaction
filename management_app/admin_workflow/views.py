from django.views.generic import ListView, UpdateView, CreateView
from django.core.urlresolvers import reverse_lazy
from django.http import HttpResponseRedirect
from admin_errorsource.models import ErrorSource
from admin_system.models import Systm
from .models import Workflow
from rest_framework.views import APIView
from rest_framework.response import Response
import logging
from .mermaid import FlowNodes, FlowBuilder
from .models import Workflow, Task
from django.db.models.functions import Coalesce
from .serializers import TaskSerializer
from rest_framework import status
from django.shortcuts import get_object_or_404
from django.db.models import F
from rest_framework.decorators import api_view
from django.db.models import Q


# Create your views here.
logger = logging.getLogger('root')


class WorkflowList(ListView):
	# Get an instance of a logger
	logger.debug('WorkflowList is called - %s' % __name__)
	paginate_by = 10
	template_name = 'admin_workflow/list.html'

	def get_queryset(self):
		filter = self.build_filter()
		order = ['name' if 'order' not in self.request.GET else self.request.GET.get('order'), 'id']
		logger.debug('get_queryset - %s|  filter :%s,    order: %s' % (__name__, filter, order))
		return Workflow.objects.filter(**filter).order_by(*order)

	# building the filter for the query in get_queryset
	def build_filter(self):
		filter = {}
		# adding the filters coming from the GUI
		for param in self.request.GET:
			if param.startswith('filter_'):
				value = self.request.GET.get(param)
				if value:
					key = param[7:]
					filter[key + '__contains'] = value
		return filter

	def get_context_data(self, **kwargs):
		context = super(WorkflowList, self).get_context_data(**kwargs)
		# adding the filters and order back to the context (in order to be visible for the next request -> they shouldn't disappear if I typed them and click on the Filter! button)
		for param in self.request.GET:
			if (param.startswith('filter_')):
				context[param] = self.request.GET.get(param, '')
		if 'order' in self.request.GET:
			context['order'] = self.request.GET.get('order')
		return context


class WorkflowUpdateCreateView:
	logger.debug('WorkflowUpdateCreateView is called - %s' % __name__)
	model = Workflow
	fields = ['name']
	template_name = 'admin_workflow/form.html'

	def get_success_url(self):
		return reverse_lazy('admin_workflow_list')

	def get_context_data(self, **kwargs):
		# setting the parent combo box
		context = super(WorkflowUpdateCreateView, self).get_context_data(**kwargs)
		context['mermaid_flow'] = self.build_mermaid_flow()
		return context

	def build_mermaid_flow(self):
		return FlowNodes.definition() + "\n" + FlowNodes.node_start()


class WorkflowUpdate(WorkflowUpdateCreateView, UpdateView):
	def build_mermaid_flow(self):
		# build the text of the mermaid diagram
		return FlowBuilder.build(self.kwargs['pk'])


class WorkflowCreate(WorkflowUpdateCreateView, CreateView):
	pass


def delete_workflow(request, pk):
	logger.debug('delete_workflow is called - %s' % __name__)
	Workflow.objects.filter(id=pk).delete()
	return HttpResponseRedirect(reverse_lazy('admin_workflow_list'))


# -------------------------------------------------- for REST --------------------------------------------------

class WorkflowTask(APIView):
	logger.debug('WorkflowTask is called - %s' % __name__)
	
	def get(self, request, pk, format=None, ):
		task = get_object_or_404(Task, pk=pk)
		serializer = TaskSerializer(task, many=False)
		return Response(serializer.data)

	# for updating
	def put(self, request, pk, format=None):
		serializer = TaskSerializer(get_object_or_404(Task, pk=pk), data=request.data, many=False)
		if serializer.is_valid():
			serializer.save()
			return Response(serializer.data, status=status.HTTP_201_CREATED)
		else:
			return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)
		
	def delete(self, request, pk, format=None):
		# get the record and delete it
		workflow = get_object_or_404(Workflow, pk=pk)
		workflow.delete()
		return Response(status=status.HTTP_200_OK)


@api_view(['GET'])
def get_tasks_of_workflow(request, pk):
	tasks_entities = Task.objects.filter(workflow=pk).order_by('ordr')
	serializer = TaskSerializer(tasks_entities, many=True)
	tasks = []
	for task in serializer.data:
		tasks.extend(_get_tasks_of_workflow(task))
	return Response(tasks, status=status.HTTP_200_OK)
def _get_tasks_of_workflow(task):
	tasks = [task]
	if task['internal_task'] == 'IF_ELSE':
		# looping through the IF and ELSE branches
		tasks_entities = Task.objects.filter(Q(primary_task=task['id']) | Q(secondary_task=task['id'])).order_by('ordr')
		serializer = TaskSerializer(tasks_entities, many=True)
		for task in serializer.data:
			tasks.extend(_get_tasks_of_workflow(task))
	return tasks


@api_view(['DELETE'])
def delete_task_of_workflow(request, pk):
	# get the record and delete it
	task = get_object_or_404(Task, pk=pk)
	#remove_record(task)
	task.delete()
	# update the other tasks on the same level after this one (decreasing the ordr)
	field_name = 'workflow' if task.workflow != None else 'primary_task' if task.primary_task != None else 'secondary_task'
	field_value = task.workflow if task.workflow != None else task.primary_task if task.primary_task != None else task.secondary_task
	filter_text = {
		'{0}__{1}'.format(field_name, 'exact'): field_value,
		'{0}__{1}'.format('ordr', 'gt'): task.ordr,
	}
	Task.objects.filter(**filter_text).update(ordr=F('ordr') - 1)
	# return OK
	return Response(status=status.HTTP_200_OK)
# def remove_record(self, task):
# 	# if the task is an IF_ELSE then all the tasks in IF and ELSE branches have to the be removed too
# 	if task.internal_task == 'IF_ELSE':
# 		# looping through the IF and ELSE branches
# 		ts = Task.objects.filter(Q(primary_task=task.id) | Q(secondary_task=task.id))
# 		for t in ts:
# 			self.remove_record(t)
# 	# delete the task
# 	task.delete()


@api_view(['PUT'])
def move_task(request, pk):
	request_data = request.json()
	# get the tasks
	task_source = get_object_or_404(Task, pk=pk)
	task_destination = get_object_or_404(Task, pk=request_data['TASK'])
	# increase the ordr of the task that has to be moved
	task_source.ordr = task_destination.ordr + 1
	# decrease the ordr of all the tasks that are between the task_source and task_destination
	field_name = 'workflow' if task_source.workflow != None else 'primary_task' if task_source.primary_task != None else 'secondary_task'
	field_value = task_source.workflow if task_source.workflow != None else task_source.primary_task if task_source.primary_task != None else task_source.secondary_task
	filter_text = {
		'{0}__{1}'.format(field_name, 'exact'): field_value,
		'{0}__{1}'.format('ordr', 'gt'): task_source.ordr,
		'{0}__{1}'.format('ordr', 'lte'): task_destination.ordr,
	}
	Task.objects.filter(**filter_text).update(ordr=F('ordr') - 1)
	return Response(status=status.HTTP_200_OK)
