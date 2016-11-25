from django.views.generic import ListView, UpdateView, CreateView
from django.core.urlresolvers import reverse_lazy
from django.http import HttpResponseRedirect
from admin_errorsource.models import ErrorSource
from admin_system.models import Systm
from .models import Workflow
from rest_framework.views import APIView
from rest_framework.response import Response
import logging
from .mermaid import FlowNodes



# Create your views here.
logger = logging.getLogger('root')


class WorkflowList(ListView):
    # Get an instance of a logger
    logger.debug('WorkflowList is called - %s' % __name__)
    paginate_by = 10
    template_name = 'admin_workflow/list.html'

    def get_queryset(self):
        filter = self.build_filter()
        order = ['name' if 'order' not in self.request.GET else self.request.GET.get('order') , 'id']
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
        return FlowNodes.definition() + "\n" + FlowNodes.start()


class WorkflowUpdate(WorkflowUpdateCreateView, UpdateView):
    def build_mermaid_flow(self):
        return self.kwargs['id']


class WorkflowCreate(WorkflowUpdateCreateView, CreateView):
    pass


def delete_workflow(request, pk):
    logger.debug('delete_workflow is called - %s' % __name__)
    Workflow.objects.filter(id = pk).delete()
    return HttpResponseRedirect(reverse_lazy('admin_workflow_list'))