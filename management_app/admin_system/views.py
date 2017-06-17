from django.views.generic import ListView, UpdateView, CreateView
from django.core.urlresolvers import reverse_lazy
from django.db.models import Q
from django.http import HttpResponseRedirect
from .models import Systm
from .serializers import SystemSerializer
from rest_framework.views import APIView
from rest_framework.response import Response
from .forms import SystemForm
import logging
import json
from rest_framework.decorators import api_view
from admin_system.service_clients import *
from rest_framework import status
from django.contrib.auth.decorators import login_required, permission_required
from django.contrib.auth.mixins import LoginRequiredMixin, PermissionRequiredMixin


# Create your views here.
logger = logging.getLogger('root')

class SystemList(LoginRequiredMixin, PermissionRequiredMixin, ListView):
    paginate_by = 10
    template_name = 'admin_system/list.html'
    permission_required = 'auth.can_use_admin_system'

    def get_queryset(self):
        filter = self.build_filter()
        order = ['name' if 'order' not in self.request.GET else self.request.GET.get('order') , 'id']
        logger.debug('get_queryset - %s|  filter :%s,    order: %s' % (__name__,filter,order))
        return Systm.objects.filter(**filter).order_by(*order)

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
            if param.startswith('filter_'):
                value = self.request.GET.get(param)
                if value:
                    key = param[7:]
                    filter[key + '__contains'] = value
        return filter

    # building the navigation path that is displayed above the table
    def build_path(self):
        path = []
        if 'parent_id' in self.kwargs:
            parent_id = self.kwargs['parent_id']
            system = Systm.objects.get(id=parent_id)
            path.append({'id':system.id, 'name': system.name})
            while system.parent is not None:
                system = Systm.objects.get(id = system.parent.id)
                path.append({'id': system.id, 'name': system.name})
        path.reverse()
        return path

    def get_context_data(self, **kwargs):
        context = super(SystemList, self).get_context_data(**kwargs)
        context['path'] = self.build_path()
        # adding the filters, order and parent_id back to the context (in order to be visible for the next request -> they shouldn't disappear if I typed them and click on the Filter! button)
        for param in self.request.GET:
            if (param.startswith('filter_')):
                context[param] = self.request.GET.get(param, '')
        if 'order' in self.request.GET:
            context['order'] = self.request.GET.get('order')
        if 'parent_id' in self.kwargs:
            context['parent_id'] = self.kwargs['parent_id']
        return context


class SystemUpdateCreateView(LoginRequiredMixin, PermissionRequiredMixin):
    model = Systm
    form_class = SystemForm
    template_name = 'admin_system/form.html'
    permission_required = 'auth.can_use_admin_system'

    def get_success_url(self):
        if self.object.parent is None:
            return reverse_lazy('admin_system_list')
        else:
            return reverse_lazy('admin_system_list', kwargs={'parent_id': self.object.parent.id})

    def get_context_data(self, **kwargs):
        # setting the parent combo box
        context = super(SystemUpdateCreateView, self).get_context_data(**kwargs)
        # setting the system id and name to the dropdown
        choices = []
        for ef in Systm.objects.filter(Q(type='APPLICATION') | Q(type='GROUP')).order_by('name'):
            choices.append((ef.id, ef.name))
            context['form'].fields['parent'].choices = choices
        context['form_operation'] = 'update' if self.__class__.__name__ == 'SystemUpdate' else 'create'
        if self.object is not None:
            self.set_maintenance_window_params(context, self.object.maintenance_window)
        return context

    def set_maintenance_window_params(self, context, maintenance_window_json_text):
        if maintenance_window_json_text is not None:
            maintenance_window = json.loads(maintenance_window_json_text)
            if maintenance_window.get('Mon') is not None:
                context['maint_w_monday'] = ', '.join(maintenance_window.get('Mon'))
            if maintenance_window.get('Tue') is not None:
                context['maint_w_tuesday'] = ', '.join(maintenance_window.get('Tue'))
            if maintenance_window.get('Wed') is not None:
                context['maint_w_wednesday'] = ', '.join(maintenance_window.get('Wed'))
            if maintenance_window.get('Thu') is not None:
                context['maint_w_thursday'] = ', '.join(maintenance_window.get('Thu'))
            if maintenance_window.get('Fri') is not None:
                context['maint_w_friday'] = ', '.join(maintenance_window.get('Fri'))
            if maintenance_window.get('Sat') is not None:
                context['maint_w_saturday'] = ', '.join(maintenance_window.get('Sat'))
            if maintenance_window.get('Sun') is not None:
                context['maint_w_sunday'] = ', '.join(maintenance_window.get('Sun'))


class SystemUpdate(SystemUpdateCreateView, UpdateView):
    pass


class SystemCreate(SystemUpdateCreateView, CreateView):
    def get_initial(self):
        initial = super(SystemCreate, self).get_initial()
        if 'parent_id' in self.kwargs:
            initial['parent'] = Systm.objects.get(id = self.kwargs['parent_id'])
        return initial

    def form_valid(self, form):
        self.object = form.save()
        # do something with self.object
        # remember the import: from django.http import HttpResponseRedirect
        return HttpResponseRedirect(self.get_success_url())


@login_required
@permission_required('auth.can_use_admin_system')
def delete_system(request, pk):
    logger.debug('delete_system is called - %s' % __name__)
    Systm.objects.filter(id = pk).delete()
    return HttpResponseRedirect(reverse_lazy('admin_system_list'))


class SystemTreeList(LoginRequiredMixin, PermissionRequiredMixin, APIView):
    permission_required = 'auth.can_use_admin_system'
    
    def get(self, request, format=None):
        logger.debug('System tree list is called.')
        queryset = Systm.objects.filter(parent=None).order_by('name')
        serializer = SystemSerializer(queryset, many=True)
        return Response(serializer.data)
    
    
@login_required
@permission_required('auth.can_use_admin_system')
@api_view(['GET'])
def check_header_pattern(request, pk, logentry):
    logger.debug('check_header_pattern / GET is called - pk={}, logentry={}, request={}'.format(pk, logentry, request.data))
    content = call_check_pattern(pk, logentry)
    return Response(content, status=status.HTTP_200_OK)