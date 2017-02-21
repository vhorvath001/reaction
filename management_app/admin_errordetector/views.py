from django.views.generic import ListView, UpdateView, CreateView
from django.core.urlresolvers import reverse_lazy
from django.http import HttpResponseRedirect
from .models import ErrorDetector
from admin_system.models import Systm
from admin_execution_flow.models import ExecutionFlow
from rest_framework.views import APIView
from rest_framework.response import Response
from .forms import ErrorDetectorForm
from common.view_utils import FilteredListView
import logging


# Create your views here.
logger = logging.getLogger('root')


class ErrorDetectorList(FilteredListView):
    # Get an instance of a logger
    logger.debug('ErrorDetectorList is called - %s' % __name__)
    paginate_by = 10
    template_name = 'admin_errordetector/list.html'

    def get_queryset(self):
        filter = self.build_filter()
        order = ['name' if 'order' not in self.request.GET else self.request.GET.get('order') , 'id']
        logger.debug('get_queryset - {}|  filter :{},    order: {}'.format(__name__, filter, order))
        return ErrorDetector.objects.filter(**filter).order_by(*order)


class ErrorDetectorUpdateCreateView:
    logger.debug('ErrorDetectorUpdateCreateView is called - %s' % __name__)
    model = ErrorDetector
    form_class = ErrorDetectorForm
    template_name = 'admin_errordetector/form.html'

    def get_success_url(self):
        return reverse_lazy('admin_errordetector_list')

    def get_context_data(self, **kwargs):
        # setting the parent combo box
        context = super(ErrorDetectorUpdateCreateView, self).get_context_data(**kwargs)
        context['form'].fields['execution_flow'].queryset = ExecutionFlow.objects.all().order_by('name')
        context['form'].fields['systm'].queryset = Systm.objects.all().order_by('parent', 'name')
        context['form_operation'] = 'update' if self.__class__.__name__ == 'ErrorDetectorUpdate' else 'create'
        return context


class ErrorDetectorUpdate(ErrorDetectorUpdateCreateView, UpdateView):
    pass


class ErrorDetectorCreate(ErrorDetectorUpdateCreateView, CreateView):
    pass


def delete_errordetector(request, pk):
    logger.debug('delete_errordetector is called - %s' % __name__)
    ErrorDetector.objects.filter(id = pk).delete()
    return HttpResponseRedirect(reverse_lazy('admin_errordetector_list'))