from django.views.generic import ListView, UpdateView, CreateView
from django.core.urlresolvers import reverse_lazy
from django.http import HttpResponseRedirect
from admin_errorsource.models import ErrorSource
from admin_system.models import Systm
from .models import Workflow
from rest_framework.views import APIView
from rest_framework.response import Response
from rest_framework.parsers import JSONParser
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
from django.db import transaction
import uuid
from .forms import WorfklowForm

# Create your views here.
logger = logging.getLogger('root')


class WorkflowList(ListView):
    # Get an instance of a logger
    logger.debug('WorkflowList is called - {}'.format(__name__))
    paginate_by = 10
    template_name = 'admin_workflow/list.html'

    def get_queryset(self):
        filter = self.build_filter()
        order = ['name' if 'order' not in self.request.GET else self.request.GET.get('order'), 'id']
        logger.debug('get_queryset - {}, filter :{}, order: {}'.format(__name__, filter, order))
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
    logger.debug('WorkflowUpdateCreateView is called - {}'.format(__name__))
    model = Workflow
    form_class = WorfklowForm
    template_name = 'admin_workflow/form.html'

    def get_success_url(self):
        return reverse_lazy('admin_workflow_list')

    def get_context_data(self, **kwargs):
        # setting the parent combo box
        context = super(WorkflowUpdateCreateView, self).get_context_data(**kwargs)
        context['mermaid_flow'] = self.build_mermaid_flow()
        context['form_operation'] = 'update' if self.__class__.__name__ == 'WorkflowUpdate' else 'create'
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
    logger.debug('delete_workflow is called - pk=%s'.format(pk))
    Workflow.objects.filter(id=pk).delete()
    return HttpResponseRedirect(reverse_lazy('admin_workflow_list'))


# -------------------------------------------------- for REST --------------------------------------------------

class WorkflowTask(APIView):
    def get(self, request, pk, format=None, ):
        logger.debug('WorkflowTask / GET is called - pk={}, request={}'.format(pk, request.data))
        task = get_object_or_404(Task, pk=pk)
        serializer = TaskSerializer(task, many=False)
        return Response(serializer.data)

    # for updating
    def put(self, request, pk, format=None):
        logger.debug('WorkflowTask / PUT is called - pk={}, request={}'.format(pk, request.data))
        serializer = TaskSerializer(get_object_or_404(Task, pk=pk), data=request.data, many=False)
        if serializer.is_valid():
            serializer.save()
            return Response(serializer.data, status=status.HTTP_201_CREATED)
        else:
            return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)

    @transaction.atomic
    def delete(self, request, pk, format=None):
        logger.debug('WorkflowTask / DELETE is called - pk={}, request={}'.format(pk, request.data))
        # get the record and delete it
        task = get_object_or_404(Task, pk=pk)
        task.delete()
        # decrease the order of the subsequent tasks
        field_name = 'workflow' if task.workflow is not None else 'primary_task' if task.primary_task is not None else 'secondary_task'
        field_value = task.workflow if task.workflow is not None else task.primary_task if task.primary_task is not None else task.secondary_task
        filter_text = {
            '{0}__{1}'.format(field_name, 'exact'): field_value,
            '{0}__{1}'.format('ordr', 'gt'): task.ordr,
        }
        Task.objects.filter(**filter_text).update(ordr=F('ordr') - 1)

        return Response(status=status.HTTP_200_OK)


@api_view(['GET'])
def get_tasks_of_workflow(request, pk):
    logger.debug('get_tasks_of_workflow / GET is called - pk={}, request={}'.format(pk, request.data))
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
@transaction.atomic
def delete_task_of_workflow(request, pk):
    logger.debug('delete_task_of_workflow / DELETE is called - pk={}, request={}'.format(pk, request.data))
    # get the record and delete it
    task = get_object_or_404(Task, pk=pk)
    # remove_record(task)
    task.delete()
    # update the other tasks on the same level after this one (decreasing the ordr)
    field_name = 'workflow' if task.workflow is not None else 'primary_task' if task.primary_task is not None else 'secondary_task'
    field_value = task.workflow if task.workflow is not None else task.primary_task if task.primary_task is not None else task.secondary_task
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
                           command=request.data.get('newTask').get('command'))
    else:
        return Response(status=status.HTTP_422_UNPROCESSABLE_ENTITY, data='Unrecognizable operation: {}!'.format(request.data['OPERATION']))
    if not request.data['task_destination'].startswith('START'):
        task_destination = get_object_or_404(Task, pk=request.data['task_destination'])
    else:
        task_destination = Task(workflow=get_object_or_404(Workflow, pk=request.data['task_destination'][6:]), ordr=-1, internal_task='EXTERNAL')
    #
    if request.data['where'] in ['TO_TRUE', 'TO_FALSE'] and task_destination.internal_task != 'IF_ELSE':
        return Response(status=status.HTTP_422_UNPROCESSABLE_ENTITY, data='In order to move the task to the TRUE or FALSE branch the destination task has to be an IF-ELSE!')
    # 2. taking out the task from where it is at the moment (ie. the orders of all the tasks that are after it have to be decreased)
    #    only if : - the operation is MOVE
    if request.data['operation'] == 'MOVE':
        field_name = 'workflow' if task_source.workflow is not None else 'primary_task' if task_source.primary_task is not None else 'secondary_task'
        field_value = task_source.workflow if task_source.workflow is not None else task_source.primary_task if task_source.primary_task is not None else task_source.secondary_task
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
                            'workflow' if task_destination.workflow is not None else 'primary_task' if task_destination.primary_task is not None else 'secondary_task'
        field_value = task_destination.id if request.data['where'] in ['TO_TRUE','TO_FALSE'] else \
                            task_destination.workflow if task_destination.workflow is not None else task_destination.primary_task if task_destination.primary_task is not None else task_destination.secondary_task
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
    task_source.workflow = None if request.data['where'] in ['TO_TRUE', 'TO_FALSE'] else task_destination.workflow
    task_source.save()
    # 5. if the operation is INSERT and the internal_task is IF_ELSE ...
    if request.data.get('newTask') is not None and request.data.get('newTask').get('internal_task') == 'IF_ELSE' and request.data['operation'] == 'INSERT':
        # if the subsequent tasks have to be added to the TRUE or FALSE branch of the new IF-ELSE task then
        #    set the primary / secondary task values of these tasks to the new IF_ELSE task
        if request.data['if_else_type'] in ['ADD_TO_TRUE','ADD_TO_FALSE']:
            field_name = 'workflow' if task_destination.workflow is not None else 'primary_task' if task_destination.primary_task is not None else 'secondary_task'
            field_value = task_destination.workflow if task_destination.workflow is not None else task_destination.primary_task if task_destination.primary_task is not None else task_destination.secondary_task
            kwargs = {
                '{0}__{1}'.format(field_name, 'exact'): field_value,
                '{0}__{1}'.format('ordr', 'gt'): task_destination.ordr,
            }
            args = [ ~Q(id__exact=task_source.id) ]
            subsequent_task_set = Task.objects.filter(*args, **kwargs)
            new_ordr = 0
            for subsequent_task in subsequent_task_set:
                subsequent_task.workflow = None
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
