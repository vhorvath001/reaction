from django.views.generic import ListView, UpdateView, CreateView, DeleteView
from django.core.urlresolvers import reverse_lazy
from django.db.models import Q
from django.shortcuts import render
from django.http import HttpResponseRedirect
from administration.models import Systm
from administration.serializers import SystmSerializer
from rest_framework.views import APIView
from rest_framework.response import Response

# Create your views here.

class SystmList(ListView):
    #queryset = Systm.objects.order_by('name')

    def get_queryset(self):
        if 'parent_id' in self.kwargs:
            parent_id = self.kwargs['parent_id']
            return Systm.objects.filter(parent = parent_id).order_by('name')
        else:
            return Systm.objects.filter(parent__isnull=True).order_by('name')

    def get_path(self, kkkwargs):
        path = []
        if 'parent_id' in kkkwargs:
            parent_id = kkkwargs['parent_id']
            systm = Systm.objects.get(id=parent_id)
            path.append({'id':systm.id, 'name': systm.name})
            while systm.parent is not None:
                systm = Systm.objects.get(id = systm.parent.id)
                path.append({'id': systm.id, 'name': systm.name})
        path.reverse()
        return path

    def get_context_data(self, **kwargs):
        context = super(SystmList, self).get_context_data(**kwargs)
        context['path'] = self.get_path(self.kwargs)
        context['parent_id'] = None if 'parent_id' not in self.kwargs else self.kwargs['parent_id']
        return context


class ReactionUpdateCreateView:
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

    def get_initial(self):
        initial = super(SystmCreate, self).get_initial()
        if 'parent_id' in self.kwargs:
            initial['parent'] = Systm.objects.get(id = self.kwargs['parent_id'])
        return initial


def delete_systm(request, pk):
    Systm.objects.filter(id = pk).delete()
    return HttpResponseRedirect(reverse_lazy('admin_systm_list'))


class SystmTreeList(APIView):

    def get_queryset(self):
        return Systm.objects.order_by('name')

    def get(self, request, format=None):
        queryset = Systm.objects.filter(parent=None).order_by('name')
        serializer = SystmSerializer(queryset, many=True)
        return Response(serializer.data)