from django.views.generic import ListView, UpdateView, CreateView
from django.core.urlresolvers import reverse_lazy
from django.http import HttpResponseRedirect
from .models import ErrorSource
from admin_system.models import Systm
from admin_workflow.models import Workflow
from rest_framework.views import APIView
from rest_framework.response import Response
from .forms import ErrorSourceForm
from common.view_utils import FilteredListView
import logging


# Create your views here.
logger = logging.getLogger('root')


class ErrorSourceList(FilteredListView):
    # Get an instance of a logger
    logger.debug('ErrorSourceList is called - %s' % __name__)
    paginate_by = 10
    template_name = 'admin_errorsource/list.html'

    def get_queryset(self):
        filter = self.build_filter()
        order = ['error_name' if 'order' not in self.request.GET else self.request.GET.get('order') , 'id']
        logger.debug('get_queryset - {}|  filter :{},    order: {}'.format(__name__, filter, order))
        return ErrorSource.objects.filter(**filter).order_by(*order)


class ErrorSourceUpdateCreateView:
    logger.debug('ErrorSourceUpdateCreateView is called - %s' % __name__)
    model = ErrorSource
    form_class = ErrorSourceForm
    template_name = 'admin_errorsource/form.html'

    def get_success_url(self):
        return reverse_lazy('admin_errorsource_list')

    def get_context_data(self, **kwargs):
        # setting the parent combo box
        context = super(ErrorSourceUpdateCreateView, self).get_context_data(**kwargs)
        context['form'].fields['workflow'].queryset = Workflow.objects.all().order_by('name')
        context['form'].fields['systm'].queryset = Systm.objects.all().order_by('parent', 'name')
        context['form_operation'] = 'update' if self.__class__.__name__ == 'ErrorSourceUpdate' else 'create'
        return context


class ErrorSourceUpdate(ErrorSourceUpdateCreateView, UpdateView):
    pass


class ErrorSourceCreate(ErrorSourceUpdateCreateView, CreateView):
    pass


def delete_errorsource(request, pk):
    logger.debug('delete_errorsource is called - %s' % __name__)
    ErrorSource.objects.filter(id = pk).delete()
    return HttpResponseRedirect(reverse_lazy('admin_errorsource_list'))