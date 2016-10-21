from django.views.generic import ListView, UpdateView, CreateView, DeleteView
from django.core.urlresolvers import reverse_lazy
from django.db.models import Q
from django.shortcuts import render
from django.http import HttpResponseRedirect
from administration.models import Systm
from administration.serializers import SystmSerializer
from rest_framework.views import APIView
from rest_framework.response import Response
import logging

# Create your views here.
logger = logging.getLogger('root')

class SystmList(ListView):
    # Get an instance of a logger
    logger.debug('SystmList is called - %s' % __name__)
    paginate_by = 2

    def get_queryset(self):
        filter = self.build_filter()
        return Systm.objects.filter(**filter).order_by('name')

    # building the filter for the query in get_queryset
    def build_filter(self):
        # adding the parent_id part to the filter
        if 'parent_id' in self.kwargs:
            filter = {
                'parent': self.kwargs['parent_id']
            }
        else:
            filter = {
                '{0}__{1}'.format('parent', 'isnull'): True
            }
        # adding the filters coming from the GUI
        for param in self.request.GET:
            if (param.startswith('filter_')):
                value = self.request.GET.get(param)
                if value:
                    key = param[7:]
                    filter[key + '__contains'] = value
        logger.debug('filter text: %s' % filter)
        return filter

    # building the navigation path that is displayed above the table
    def build_path(self, args):
        path = []
        if 'parent_id' in args:
            parent_id = args['parent_id']
            systm = Systm.objects.get(id=parent_id)
            path.append({'id':systm.id, 'name': systm.name})
            while systm.parent is not None:
                systm = Systm.objects.get(id = systm.parent.id)
                path.append({'id': systm.id, 'name': systm.name})
        path.reverse()
        return path

    def get_context_data(self, **kwargs):
        context = super(SystmList, self).get_context_data(**kwargs)
        context['path'] = self.build_path(self.kwargs)
        if 'parent_id' in self.kwargs:
            context['parent_id'] = self.kwargs['parent_id']
        # adding the filters back to the context (in order to be visible for the next request -> they shouldn't disappear if I typed them and click on the Filter! button)
        for param in self.request.GET:
            if (param.startswith('filter_')):
                context[param] = self.request.GET.get(param, '')
        return context


class ReactionUpdateCreateView:
    logger.debug('ReactionUpdateCreateView is called - %s' % __name__)
    model = Systm
    fields = ['name', 'host', 'log_path', 'log_header_pattern', 'description', 'type', 'log_level', 'maintenance_window', 'parent']

    def get_success_url(self):
        if self.object.parent is None:
            return reverse_lazy('admin_systm_list')
        else:
            return reverse_lazy('admin_systm_list', kwargs={'parent_id': self.object.parent.id})

    def get_context_data(self, **kwargs):
        # setting the parent combo box
        context = super(ReactionUpdateCreateView, self).get_context_data(**kwargs)
        context['form'].fields['parent'].queryset = Systm.objects.filter(Q(type='APPLICATION') | Q(type='GROUP'))
        return context


class SystmUpdate(ReactionUpdateCreateView, UpdateView):
    pass


class SystmCreate(ReactionUpdateCreateView, CreateView):
    logger.debug('SystmUpdate is called - %s' % __name__)

    def get_initial(self):
        initial = super(SystmCreate, self).get_initial()
        if 'parent_id' in self.kwargs:
            initial['parent'] = Systm.objects.get(id = self.kwargs['parent_id'])
        return initial


def delete_systm(request, pk):
    logger.debug('delete_systm is called - %s' % __name__)
    Systm.objects.filter(id = pk).delete()
    return HttpResponseRedirect(reverse_lazy('admin_systm_list'))


class SystmTreeList(APIView):
    logger.debug('SystmTreeList is called - %s' % __name__)

    def get_queryset(self):
        return Systm.objects.order_by('name')

    def get(self, request, format=None):
        queryset = Systm.objects.filter(parent=None).order_by('name')
        serializer = SystmSerializer(queryset, many=True)
        return Response(serializer.data)