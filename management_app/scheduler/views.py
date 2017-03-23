import logging
from django.views.generic import UpdateView, CreateView
from common.view_utils import FilteredListView
from .models import ScheduledExecutionFlow
from admin_execution_flow.models import ExecutionFlow
from django.core.urlresolvers import reverse_lazy
from django.http import HttpResponseRedirect
from .forms import SchedulerForm
from cron_descriptor import ExpressionDescriptor, CasingTypeEnum, Exception
from django.db import transaction
from scheduler.service_clients import *
from django.shortcuts import get_object_or_404, redirect


logger = logging.getLogger('root')


class SchedulerList(FilteredListView):
    paginate_by = 10
    template_name = 'scheduler/list.html'

    def get_queryset(self):
        # build the filter
        filter = self.build_filter()
        # build the order
        order = ['name' if 'order' not in self.request.GET else self.request.GET.get('order'), 'id']
        logger.debug('get_queryset - {}|  filter :{},    order: {}'.format(__name__, filter, order))
        return ScheduledExecutionFlow.objects.filter(**filter).order_by(*order)


class SchedulerUpdateCreateView:
    model = ScheduledExecutionFlow
    form_class = SchedulerForm
    template_name = 'scheduler/form.html'

    def get_success_url(self):
        return reverse_lazy('scheduler_list')

    def get_context_data(self, **kwargs):
        # setting the parent combo box
        context = super(SchedulerUpdateCreateView, self).get_context_data(**kwargs)
        context['form'].fields['execution_flow'].queryset = ExecutionFlow.objects.all().order_by('name')
        context['form_operation'] = 'update' if self.__class__.__name__ == 'SchedulerUpdate' else 'create'
        if context['form_operation'] == 'update':
            descripter = ExpressionDescriptor(context['scheduledexecutionflow'].cron_expression, throw_exception_on_parse_error = True, casing_type = CasingTypeEnum.Sentence, use_24hour_time_format = True)
            try:
                context['cron_expression_description'] = descripter.get_description()
            except Exception.FormatException as e:
                context['cron_expression_description'] = 'The cron expression is not valid! The error is "{}"'.format(e)
        else:
            context['cron_expression_description'] = 'Please save it first!'
        return context


class SchedulerUpdate(SchedulerUpdateCreateView, UpdateView):
    pass


class SchedulerCreate(SchedulerUpdateCreateView, CreateView):
    pass


def delete_scheduler(request, pk):
    logger.debug('delete_scheduler is called - request={}; pk={}'.format(request,pk))
    ScheduledExecutionFlow.objects.filter(id = pk).delete()
    return HttpResponseRedirect(reverse_lazy('scheduler_list'))


def start_scheduling(request, pk):
    logger.debug('start_scheduling is called - request={}; pk={}'.format(request, pk))
    # call the REST of reaction engine
    call_start_scheduling(pk)
    return redirect('scheduler_list')


def stop_scheduling(request, pk):
    logger.debug('stop_scheduling is called - request={}; pk={}'.format(request, pk))
    # call the REST of reaction engine
    call_stop_scheduling(pk)
    return redirect('scheduler_list')