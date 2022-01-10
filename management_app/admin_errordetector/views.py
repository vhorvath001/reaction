from django.views.generic import UpdateView, CreateView
from django.core.urlresolvers import reverse_lazy
from django.http import HttpResponseRedirect
from .models import ErrorDetector
from admin_event_source.models import EventSource
from admin_execution_flow.models import ExecutionFlow
from .forms import ErrorDetectorForm
from common.view_utils import FilteredListView
import logging
from django.db.models import Q
from django.contrib.auth.decorators import login_required, permission_required
from django.contrib.auth.mixins import LoginRequiredMixin, PermissionRequiredMixin
from admin_event_source.views import *
from common.utils import *


# Create your views here.
logger = logging.getLogger('root')


class ErrorDetectorList(LoginRequiredMixin, PermissionRequiredMixin, FilteredListView):
    # Get an instance of a logger
    paginate_by = 10
    template_name = 'admin_errordetector/list.html'
    permission_required = 'auth.can_use_admin_errordetector'

    def get_queryset(self):
        filter = self.build_filter()
        order = ['name' if 'order' not in self.request.GET else self.request.GET.get('order') , 'id']
        logger.info('get_queryset - {}|  filter :{},    order: {}'.format(__name__, filter, order))
        return ErrorDetector.objects.filter(**filter).order_by(*order)


class ErrorDetectorUpdateCreateView(LoginRequiredMixin, PermissionRequiredMixin):
    model = ErrorDetector
    form_class = ErrorDetectorForm
    template_name = 'admin_errordetector/form.html'
    permission_required = 'auth.can_use_admin_errordetector'

    def get_success_url(self):
        return reverse_lazy('admin_errordetector_list')

    def get_context_data(self, **kwargs):
        # setting the parent combo box
        context = super(ErrorDetectorUpdateCreateView, self).get_context_data(**kwargs)
        # setting the execution flow id and name to the dropdown
        choices = []
        conditions_access_groups = build_filter_access_groups(self.request.user.profile.access_groups, True, '')
        for ef in ExecutionFlow.objects.filter(conditions_access_groups, ~Q(status='INVALID')).order_by('name'):
            choices.append((ef.id, ef.name))
            context['form'].fields['execution_flow'].choices = choices
        # setting the event source id and name to the dropdown
        choices = []
        event_sources = self.filter_by_type(build_complemented_event_source_names(), [])
        for s in sorted(event_sources, key=lambda d: d['name']):
            choices.append((s['id'], s['name']))
        context['form'].fields['event_source'].choices = choices
        context['form_operation'] = 'update' if self.__class__.__name__ == 'ErrorDetectorUpdate' else 'create'
        return context

    # retrieves all the ITEM event sources and only those GROUP ones which (or one of its groups) have ITEM event source(s)
    def filter_by_type(self, event_sources, filtered_event_sources):
        for _es in event_sources[:]:
            for es in event_sources[:]:
                if es['type'] == 'ITEM':
                    filtered_event_sources.append(es)
                    event_sources.remove(es)
                else:
                    if len([filtered_es for filtered_es in filtered_event_sources if filtered_es['parent_id'] == es['id']]) > 0:
                        filtered_event_sources.append(es)
                        event_sources.remove(es)
        return filtered_event_sources


class ErrorDetectorUpdate(ErrorDetectorUpdateCreateView, UpdateView):
    pass


class ErrorDetectorCreate(ErrorDetectorUpdateCreateView, CreateView):
    pass


@login_required
@permission_required('auth.can_use_admin_errordetector')
def delete_errordetector(request, pk):
    logger.info('delete_errordetector is called - request={}; pk={}'.format(request,pk))
    ErrorDetector.objects.filter(id = pk).delete()
    return HttpResponseRedirect(reverse_lazy('admin_errordetector_list'))