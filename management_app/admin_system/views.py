import json
import logging
from django.contrib.auth.decorators import login_required, permission_required
from django.contrib.auth.mixins import LoginRequiredMixin, PermissionRequiredMixin
from django.core.urlresolvers import reverse_lazy
from django.db import transaction
from django.db.models import Q
from django.db.utils import IntegrityError
from django.http import HttpResponseRedirect
from django.shortcuts import get_object_or_404, render
from django.views.generic import ListView, UpdateView, CreateView
from rest_framework import status
from rest_framework.decorators import api_view
from rest_framework.response import Response
from rest_framework.views import APIView
from admin_input_source_type.models import InputSourceType
from admin_errordetector.models import ErrorDetector
from admin_system.service_clients import *
from common.rest_utils import login_required_for_rest
from .forms import SystemForm
from .models import Systm
from .serializers import SystemSerializer, InputSourceTypeSerializer

# Create your views here.
logger = logging.getLogger('root')


class SystemList(LoginRequiredMixin, PermissionRequiredMixin, ListView):
    paginate_by = 10
    template_name = 'admin_system/list.html'
    permission_required = 'auth.can_use_admin_system'

    def get_queryset(self):
        filter = self.build_filter()
        order = ['name' if 'order' not in self.request.GET else self.request.GET.get('order'), 'id']
        logger.info('get_queryset - %s|  filter :%s,    order: %s' % (__name__,filter,order))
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
        context['form_operation'] = 'update' if self.__class__.__name__ == 'SystemUpdate' else 'create'
        if self.object is not None:
            self.set_maintenance_window_params(context, self.object.maintenance_window)
        # setting the input source type id and name to the dropdown
        choices = [(None, '---------')]
        for ist in InputSourceType.objects.order_by('name'):
            choices.append((ist.id, ist.name))
        context['form'].fields['input_source_type'].choices = choices
        # if the input_source_type is set on one of the parents then add the parent and the value to the context
        if context['form_operation'] == 'create':
            if 'parent' in context['form'].initial:
                parent = context['form'].initial['parent']
                context['set_in_parent'] = {'input_source_type': self.get_set_in_parent(parent, 'input_source_type.name')}
        else:
            if self.object.parent:
                context['set_in_parent'] = {'input_source_type': self.get_set_in_parent(self.object.parent, 'input_source_type.name'),
                                            'host': self.get_set_in_parent(self.object.parent, 'host'),
                                            'log_path': self.get_set_in_parent(self.object.parent, 'log_path'),
                                            'log_level': self.get_set_in_parent(self.object.parent, 'log_level')}
        # setting the system id and name to the dropdown
        choices = [(None, '---------')]
        complemented_systems = build_complemented_system_names()
        for ef in complemented_systems:
            choices.append((ef['id'], ef['name']))
        context['form'].fields['parent'].choices = choices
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

    def get_set_in_parent(self, parent, field):
        if self.get_field(parent, field):
            return {'parent': parent.name,
                    'value': self.get_field(parent, field)}
        else:
            if parent.parent:
                return self.get_set_in_parent(parent.parent, field)
            else:
                return None

    def get_field(self, entity, fields):
        for field in fields.split('.'):
            if entity :
                entity = getattr(entity, field)
            else:
                return None
        return entity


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
        return HttpResponseRedirect(self.get_success_url())


@login_required
@permission_required('auth.can_use_admin_system')
def delete_system(request, pk):
    logger.info('delete_system is called - %s' % __name__)
    return delete_system_if_possible(request, pk)

def delete_system_if_possible(request, pk):
    try:
        is_removable, parent_system = is_system_removable(pk)
        logger.debug('is_removable: {}, parent_system: {}'.format(is_removable, parent_system.name if parent_system else '---'))
        if is_removable:
            Systm.objects.filter(id = pk).delete()
            return HttpResponseRedirect(reverse_lazy('admin_system_list'))
        else:
            message = 'The system cannot be deleted as one of its parent ("{}]") is in an error detector and all the LOG_FILE child system of this parent are in the current system ' \
                      'that is under deletion (the parent system that is in error detector would not have any LOG_FILE system left after deletion => a GROUP or APPLICATION system ' \
                      'without any LOG_FILE child system cannot be in an error detector).'.format(parent_system.name)
            logger.error(message)
            return render(request, 'business_error.html', {'message': message})
    except IntegrityError as e:
        message = 'The system cannot be deleted as it is currently being used in an error detector!'
        logger.exception(message)
        return render(request, 'business_error.html', {'message': message})

def is_system_removable(pk):
    # count the LOG_FILE children of this system (if the current system is LOG_FILE then the count will be 1)
    cnt_current_system = count_system_children(pk)
    logger.debug('cnt_current_system: {}'.format(cnt_current_system))
    if get_object_or_404(Systm, pk=pk).type == 'LOG_FILE':
        cnt_current_system = 1
    # if the count is bigger then zero then check if one of its parents is in an error detector
    if cnt_current_system > 0:
        parent_in_error_detector = get_parent_in_error_detector(pk)
        logger.debug('parent_in_error_detector: {}'.format(parent_in_error_detector.name if parent_in_error_detector else '---'))
        # if it is then count the LOG_FILE children of parent system then if the 2 counts are equal then the system mustn't be deleted
        if parent_in_error_detector:
            cnt_parent_system = count_system_children(parent_in_error_detector.pk)
            logger.debug('cnt_parent_system: {}'.format(cnt_parent_system))
            if cnt_current_system == cnt_parent_system:
                return False, parent_in_error_detector
    return True, None

def count_system_children(id):
    cnt = 0
    for system in Systm.objects.filter(parent=id):
        if system.type == 'LOG_FILE':
            cnt += 1
        else:
            cnt += count_system_children(system.id)
    return cnt

def get_parent_in_error_detector(id):
    system = get_object_or_404(Systm, id=id)
    while system.parent:
        if ErrorDetector.objects.filter(systm=system.parent).count() > 0:
            return system.parent
        else:
            system = system.parent
    return None

class SystemTreeList(LoginRequiredMixin, PermissionRequiredMixin, APIView):
    permission_required = 'auth.can_use_admin_system'
    
    def get(self, request, format=None):
        logger.info('System tree list is called.')
        queryset = Systm.objects.filter(parent=None).order_by('name')
        serializer = SystemSerializer(queryset, many=True)
        return Response(serializer.data)
    
    
@login_required_for_rest
@permission_required('auth.can_use_admin_system')
@api_view(['GET'])
def check_header_pattern(request, pk, logentry):
    logger.info('check_header_pattern / GET is called - pk={}, logentry={}, request={}'.format(pk, logentry, request.data))
    rest_response = call_check_pattern(pk, logentry)
    if rest_response.successful:
        return Response(rest_response.message, status=status.HTTP_200_OK)
    else:
        return Response(rest_response.message, status=rest_response.error_code)


# -------------------------------------------------- for REST --------------------------------------------------

@login_required_for_rest
@permission_required('auth.can_use_admin_execution_flow')
@api_view(['GET'])
@transaction.atomic
def get_systems(request):
    logger.info('Getting the system list. request={}'.format(request))
    systm_list = build_complemented_system_names()
    return Response(systm_list, status=status.HTTP_200_OK)


@login_required_for_rest
@permission_required('auth.can_use_admin_execution_flow')
@api_view(['GET'])
@transaction.atomic
def get_input_source_type(request, pk):
    logger.info('Getting the input source type. pk={}, request={}'.format(pk, request))

    input_source_type = get_object_or_404(InputSourceType, id=pk)
    serializer = InputSourceTypeSerializer(input_source_type, many=False)

    return Response(serializer.data, status=status.HTTP_200_OK)


# -------------------------------------------------- utility functions ------------------------------------------------

def build_complemented_system_names():
    systm_list = []
    # querying the database only once and work with the system list
    systm_entites = Systm.objects.order_by('-parent', 'id')
    # looping through the system on the highest level (APPLICATION)
    for systm_entity in systm_entites:
        if systm_entity.parent is None:
            systm_list.append({'name': systm_entity.name + ' [' + systm_entity.type + ']',
                               'id': systm_entity.id,
                               'parent_id': None,
                               'type': systm_entity.type})
            complement_system(systm_list, systm_entites, systm_entity, systm_entity.name)
    return systm_list


# add the parents names to the current system recursively
# like 'Melius / SOA servers / SOA1'
#   already_found -> the systm_entity is ordered by parent so if the id is already found once but the loop stepped to a system whose parent is different then the loop can be terminated (more effective loop)
# Parameters
#       systm_list : the system list to be sent back
#       systm_entites: the database entity list the contains all the systems
#       current_systm_entity: basically the parent system entity which was added already
#       complemented_system_name: the system name that contains the parents too
def complement_system(systm_list, systm_entites, current_systm_entity, complemented_system_name):
    already_found = False
    for systm_entity in systm_entites:
        if systm_entity.parent == current_systm_entity:
            already_found = True
            systm_list.append({'name': complemented_system_name + ' / ' + systm_entity.name + ' [' + systm_entity.type + ']',
                               'id': systm_entity.id,
                               'parent_id': systm_entity.parent.id,
                               'type': systm_entity.type})
            complement_system(systm_list, systm_entites, systm_entity, complemented_system_name + ' / ' + systm_entity.name)
        elif already_found:
            break