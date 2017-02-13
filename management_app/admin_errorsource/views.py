from django.views.generic import ListView, UpdateView, CreateView
from django.core.urlresolvers import reverse_lazy
from django.http import HttpResponseRedirect
from .models import ErrorSource
from admin_system.models import Systm
from admin_workflow.models import Workflow
from rest_framework.views import APIView
from rest_framework.response import Response
from .forms import ErrorSourceForm
import logging


# Create your views here.
logger = logging.getLogger('root')


class ErrorSourceList(ListView):
    # Get an instance of a logger
    logger.debug('ErrorSourceList is called - %s' % __name__)
    paginate_by = 10
    template_name = 'admin_errorsource/list.html'

    def get_queryset(self):
        filter = self.build_filter()
        order = ['error_name' if 'order' not in self.request.GET else self.request.GET.get('order') , 'id']
        logger.debug('get_queryset - %s|  filter :%s,    order: %s'.format(__name__, filter, order))
        return ErrorSource.objects.filter(**filter).order_by(*order)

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
        context = super(ErrorSourceList, self).get_context_data(**kwargs)
        # adding the filters and order back to the context (in order to be visible for the next request -> they shouldn't disappear if I typed them and click on the Filter! button)
        for param in self.request.GET:
            if (param.startswith('filter_')):
                context[param] = self.request.GET.get(param, '')
        if 'order' in self.request.GET:
            context['order'] = self.request.GET.get('order')
        return context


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