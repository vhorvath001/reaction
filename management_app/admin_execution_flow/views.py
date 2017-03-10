from django.views.generic import UpdateView, CreateView
from django.core.urlresolvers import reverse_lazy
from django.http import HttpResponseRedirect
from admin_errordetector.models import ErrorDetector
from admin_system.models import Systm
from .models import ExecutionFlow
from rest_framework.views import APIView
from rest_framework.response import Response
from rest_framework.parsers import JSONParser
import logging
from .mermaid import FlowNodes, FlowBuilder
from .models import ExecutionFlow, Task
from django.db.models.functions import Coalesce
from .serializers import TaskSerializer
from rest_framework import status
from django.shortcuts import get_object_or_404
from django.db.models import F
from rest_framework.decorators import api_view
from django.db.models import Q
from django.db import transaction
import uuid
from .forms import WorfklowForm
from common.view_utils import FilteredListView


logger = logging.getLogger('root')


class ExecutionFlowList(FilteredListView):
    logger.debug('ExecutionFlowList is called - {}'.format(__name__))
    paginate_by = 10
    template_name = 'admin_execution_flow/list.html'

    def get_queryset(self):
        # building the filter
        filter = self.build_filter()
        #     remove the hosts related filter and build it correctly later
        filter.pop('hosts__contains', None)
        # building the order
        order = ['name' if 'order' not in self.request.GET else self.request.GET.get('order'), 'id']
        logger.debug('get_queryset - {}, filter :{}, order: {}'.format(__name__, filter, order))
        # execute the query result and add it to kwargs for the build_host
        execution_flows = ExecutionFlow.objects.filter(**filter).order_by(*order)
        self.kwargs['execution_flows'] = self.filter_by_hosts(execution_flows, self.request.GET.get('filter_hosts') )
        return self.kwargs['execution_flows']

    def get_context_data(self, **kwargs):
        context = super(ExecutionFlowList, self).get_context_data(**kwargs)
        context['hosts'] = self.build_hosts()
        return context

    def build_hosts(self):
        execution_flows = self.kwargs['execution_flows']
        hosts = {}
        for execution_flow in execution_flows:
            hosts[execution_flow.id] =  set( Task.objects.filter(execution_flow=execution_flow).values_list('host', flat=True) )
        return hosts
    
    # the user can filter by host -> loop through the execution flows, check if it has a task with the specific host and if it doesn't have then remove it
    def filter_by_hosts(self, execution_flows, filter_hosts):
        if filter_hosts is None or not filter_hosts:
            return execution_flows
        filtered_execution_flows = []
        for execution_flow in execution_flows:
            if Task.objects.filter(execution_flow=execution_flow, host__contains=filter_hosts).exists():
                filtered_execution_flows.append(execution_flow)
        return filtered_execution_flows

class ExecutionFlowUpdateCreateView:
    logger.debug('ExecutionFlowUpdateCreateView is called - {}'.format(__name__))
    model = ExecutionFlow
    form_class = WorfklowForm
    template_name = 'admin_execution_flow/form.html'

    def get_success_url(self):
        return reverse_lazy('admin_execution_flow_list')

    def get_context_data(self, **kwargs):
        # setting the parent combo box
        context = super(ExecutionFlowUpdateCreateView, self).get_context_data(**kwargs)
        context['mermaid_flow'] = self.build_mermaid_flow()
        context['form_operation'] = 'update' if self.__class__.__name__ == 'ExecutionFlowUpdate' else 'create'
        return context

    def build_mermaid_flow(self):
        return FlowNodes.definition() + "\n" + FlowNodes.node_start()


class ExecutionFlowUpdate(ExecutionFlowUpdateCreateView, UpdateView):
    def build_mermaid_flow(self):
        # build the text of the mermaid diagram
        return FlowBuilder.build(self.kwargs['pk'])


class ExecutionFlowCreate(ExecutionFlowUpdateCreateView, CreateView):
    pass


def delete_execution_flow(request, pk):
    logger.debug('delete_execution_flow is called - pk={}'.format(pk))
    ExecutionFlow.objects.filter(id=pk).delete()
    return HttpResponseRedirect(reverse_lazy('admin_execution_flow_list'))


# -------------------------------------------------- for REST --------------------------------------------------

class ExecutionFlowTask(APIView):
    def get(self, request, pk, format=None, ):
        logger.debug('ExecutionFlowTask / GET is called - pk={}, request={}'.format(pk, request.data))
        task = get_object_or_404(Task, pk=pk)
        serializer = TaskSerializer(task, many=False)
        return Response(serializer.data)

    # for updating
    def put(self, request, pk, format=None):
        logger.debug('ExecutionFlowTask / PUT is called - pk={}, request={}'.format(pk, request.data))
        serializer = TaskSerializer(get_object_or_404(Task, pk=pk), data=request.data, many=False)
        if serializer.is_valid():
            serializer.save()
            return Response(serializer.data, status=status.HTTP_201_CREATED)
        else:
            return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)

    @transaction.atomic
    def delete(self, request, pk, format=None):
        logger.debug('ExecutionFlowTask / DELETE is called - pk={}, request={}'.format(pk, request.data))
        # get the record and delete it
        task = get_object_or_404(Task, pk=pk)
        task.delete()
        # decrease the order of the subsequent tasks
        field_name = 'execution_flow' if task.execution_flow is not None else 'primary_task' if task.primary_task is not None else 'secondary_task'
        field_value = task.execution_flow if task.execution_flow is not None else task.primary_task if task.primary_task is not None else task.secondary_task
        filter_text = {
            '{0}__{1}'.format(field_name, 'exact'): field_value,
            '{0}__{1}'.format('ordr', 'gt'): task.ordr,
        }
        Task.objects.filter(**filter_text).update(ordr=F('ordr') - 1)

        return Response(status=status.HTTP_200_OK)


@api_view(['GET'])
def get_tasks_of_execution_flow(request, pk):
    logger.debug('get_tasks_of_execution_flow / GET is called - pk={}, request={}'.format(pk, request.data))
    tasks_entities = Task.objects.filter(execution_flow=pk).order_by('ordr')
    serializer = TaskSerializer(tasks_entities, many=True)
    tasks = []
    for task in serializer.data:
        tasks.extend(_get_tasks_of_execution_flow(task))
    return Response(tasks, status=status.HTTP_200_OK)


def _get_tasks_of_execution_flow(task):
    tasks = [task]
    if task['internal_task'] == 'IF_ELSE':
        # looping through the IF and ELSE branches
        tasks_entities = Task.objects.filter(Q(primary_task=task['id']) | Q(secondary_task=task['id'])).order_by('ordr')
        serializer = TaskSerializer(tasks_entities, many=True)
        for task in serializer.data:
            tasks.extend(_get_tasks_of_execution_flow(task))
    return tasks


@api_view(['DELETE'])
@transaction.atomic
def delete_task_of_execution_flow(request, pk):
    logger.debug('delete_task_of_execution_flow / DELETE is called - pk={}, request={}'.format(pk, request.data))
    # get the record and delete it
    task = get_object_or_404(Task, pk=pk)
    # remove_record(task)
    task.delete()
    # update the other tasks on the same level after this one (decreasing the ordr)
    field_name = 'execution_flow' if task.execution_flow is not None else 'primary_task' if task.primary_task is not None else 'secondary_task'
    field_value = task.execution_flow if task.execution_flow is not None else task.primary_task if task.primary_task is not None else task.secondary_task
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


@api_view(['POST'])
@transaction.atomic
def insert_task(request):
    return insert_or_move_task(request, None)


@api_view(['PUT'])
@transaction.atomic
def move_task(request, pk):
    return insert_or_move_task(request, pk)


def insert_or_move_task(request, pk):
    logger.debug('insert_or_move_task / PUT is called - pk={}, request.data={}'.format(pk, request.data))
    # 1. get the tasks
    if request.data['operation'] == 'MOVE':
        task_source = get_object_or_404(Task, pk=pk)
    elif request.data['operation'] == 'INSERT':
        task_source = Task(name = request.data.get('newTask').get('name'),
                           internal_task = request.data.get('newTask').get('internal_task'),
                           if_operation=request.data.get('newTask').get('if_operation'),
                           if_value=request.data.get('newTask').get('if_value'),
                           host=request.data.get('newTask').get('host'),
                           command=request.data.get('newTask').get('command'),
                           os_user=request.data.get('newTask').get('os_user'))
    else:
        return Response(status=status.HTTP_422_UNPROCESSABLE_ENTITY, data='Unrecognizable operation: {}!'.format(request.data['OPERATION']))
    if not request.data['task_destination'].startswith('START'):
        task_destination = get_object_or_404(Task, pk=request.data['task_destination'])
    else:
        task_destination = Task(execution_flow=get_object_or_404(ExecutionFlow, pk=request.data['task_destination'][6:]), ordr=-1, internal_task='EXTERNAL')
    #
    if request.data['where'] in ['TO_TRUE', 'TO_FALSE'] and task_destination.internal_task != 'IF_ELSE':
        return Response(status=status.HTTP_422_UNPROCESSABLE_ENTITY, data='In order to move the task to the TRUE or FALSE branch the destination task has to be an IF-ELSE!')
    # 2. taking out the task from where it is at the moment (ie. the orders of all the tasks that are after it have to be decreased)
    #    only if : - the operation is MOVE
    if request.data['operation'] == 'MOVE':
        field_name = 'execution_flow' if task_source.execution_flow is not None else 'primary_task' if task_source.primary_task is not None else 'secondary_task'
        field_value = task_source.execution_flow if task_source.execution_flow is not None else task_source.primary_task if task_source.primary_task is not None else task_source.secondary_task
        filter_text = {
            '{0}__{1}'.format(field_name, 'exact'): field_value,
            '{0}__{1}'.format('ordr', 'gt'): task_source.ordr,
        }
        Task.objects.filter(**filter_text).update(ordr=F('ordr') - 1)
        # refreshing the destination task
        if not request.data['task_destination'].startswith('START'):
            task_destination.refresh_from_db()
    # 3. put the task in to the new location (ie. the orders of all the tasks that will be after it have to be increased)
    #    only if : - the internal_task is not 'if_else' and the operation is not INSERT and if_else_type is not in ('ADD_TO_TRUE','ADD_TO_FALSE')
    if not (request.data.get('newTask') is not None and request.data.get('newTask').get('internal_task') == 'IF_ELSE'
            and request.data['operation'] == 'INSERT' and request.data['if_else_type'] in ['ADD_TO_TRUE','ADD_TO_FALSE']):
        field_name = 'primary_task' if request.data['where'] == 'TO_TRUE' else 'secondary_task' if request.data['where'] == 'TO_FALSE' else \
                            'execution_flow' if task_destination.execution_flow is not None else 'primary_task' if task_destination.primary_task is not None else 'secondary_task'
        field_value = task_destination.id if request.data['where'] in ['TO_TRUE','TO_FALSE'] else \
                            task_destination.execution_flow if task_destination.execution_flow is not None else task_destination.primary_task if task_destination.primary_task is not None else task_destination.secondary_task
        filter_text = {
            '{0}__{1}'.format(field_name, 'exact'): field_value,
            '{0}__{1}'.format('ordr', 'gt'): -1 if request.data['where'] in ['TO_TRUE','TO_FALSE'] else task_destination.ordr,
        }
        Task.objects.filter(**filter_text).update(ordr=F('ordr') + 1)
    # 4. modifying the properties of the task that has to be moved
    task_source.ordr = 0 if request.data['where'] in ['TO_TRUE', 'TO_FALSE'] else task_destination.ordr + 1
    if request.data['where'] == 'AFTER':
        task_source.primary_task = task_destination.primary_task
        task_source.secondary_task = task_destination.secondary_task
    elif request.data['where'] == 'TO_TRUE':
        task_source.primary_task = task_destination
        task_source.secondary_task = None
    elif request.data['where'] == 'TO_FALSE':
        task_source.primary_task = None
        task_source.secondary_task = task_destination
    # task_source.primary_task = task_destination if request.data['where'] in ['TO_TRUE'] else task_destination.primary_task
    # task_source.secondary_task = task_destination if request.data['where'] in ['TO_FALSE'] else task_destination.secondary_task
    task_source.execution_flow = None if request.data['where'] in ['TO_TRUE', 'TO_FALSE'] else task_destination.execution_flow
    task_source.save()
    # 5. if the operation is INSERT and the internal_task is IF_ELSE ...
    if request.data.get('newTask') is not None and request.data.get('newTask').get('internal_task') == 'IF_ELSE' and request.data['operation'] == 'INSERT':
        # if the subsequent tasks have to be added to the TRUE or FALSE branch of the new IF-ELSE task then
        #    set the primary / secondary task values of these tasks to the new IF_ELSE task
        if request.data['if_else_type'] in ['ADD_TO_TRUE','ADD_TO_FALSE']:
            field_name = 'execution_flow' if task_destination.execution_flow is not None else 'primary_task' if task_destination.primary_task is not None else 'secondary_task'
            field_value = task_destination.execution_flow if task_destination.execution_flow is not None else task_destination.primary_task if task_destination.primary_task is not None else task_destination.secondary_task
            kwargs = {
                '{0}__{1}'.format(field_name, 'exact'): field_value,
                '{0}__{1}'.format('ordr', 'gt'): task_destination.ordr,
            }
            args = [ ~Q(id__exact=task_source.id) ]
            subsequent_task_set = Task.objects.filter(*args, **kwargs)
            new_ordr = 0
            for subsequent_task in subsequent_task_set:
                subsequent_task.execution_flow = None
                subsequent_task.primary_task = task_source if request.data['if_else_type'] == 'ADD_TO_TRUE' else None
                subsequent_task.secondary_task = task_source if request.data['if_else_type'] == 'ADD_TO_FALSE' else None
                subsequent_task.ordr = new_ordr
                new_ordr += 1
                subsequent_task.save()
        # adding 2 empty tasks to the TRUE and FALSE branches
        elif request.data['if_else_type'] == 'WITH_TRUE_AND_FALSE':
            empty_task_true = Task(name=uuid.uuid4(), internal_task='EXTERNAL', host=uuid.uuid4(), command=uuid.uuid4(), primary_task = task_source)
            empty_task_true.save()
            empty_task_false = Task(name=uuid.uuid4(), internal_task='EXTERNAL', host=uuid.uuid4(), command=uuid.uuid4(), secondary_task=task_source)
            empty_task_false.save()
    return Response(status=status.HTTP_200_OK)
