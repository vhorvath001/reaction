from django.views.generic import UpdateView, CreateView
from django.core.urlresolvers import reverse_lazy
from django.http import HttpResponseRedirect
from .models import ErrorDetector
from admin_system.models import Systm
from admin_execution_flow.models import ExecutionFlow
from .forms import ErrorDetectorForm
from common.view_utils import FilteredListView
import logging
from django.db.models import Q
from django.contrib.auth.decorators import login_required, permission_required
from django.contrib.auth.mixins import LoginRequiredMixin, PermissionRequiredMixin
from admin_system.views import *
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
        # setting the system id and name to the dropdown
        choices = []
        systems = self.filter_by_type(build_complemented_system_names(), [])
        for s in sorted(systems, key=lambda d: d['name']):
            choices.append((s['id'], s['name']))
        context['form'].fields['systm'].choices = choices
        context['form_operation'] = 'update' if self.__class__.__name__ == 'ErrorDetectorUpdate' else 'create'
        return context

    # retrieves all the LOG_FILE systems and only those GROUP / APPLICATIONS ones which (or one of its groups) have LOG_FILE system(s)
    def filter_by_type(self, systms, filtered_systms):
        for _s in systms[:]:
            for s in systms[:]:
                if s['type'] == 'LOG_FILE':
                    filtered_systms.append(s)
                    systms.remove(s)
                else:
                    if len([filtered_s for filtered_s in filtered_systms if filtered_s['parent_id'] == s['id']]) > 0:
                        filtered_systms.append(s)
                        systms.remove(s)
        return filtered_systms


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