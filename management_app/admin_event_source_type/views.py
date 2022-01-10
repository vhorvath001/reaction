from .models import EventSourceType
from .forms import EventSourceTypeForm
from common.view_utils import FilteredListView
import logging
from django.contrib.auth.mixins import LoginRequiredMixin, PermissionRequiredMixin
from django.views.generic import ListView, UpdateView, CreateView
from django.contrib.auth.decorators import login_required, permission_required
from django.core.urlresolvers import reverse_lazy
from django.http import HttpResponseRedirect
from django.db.models import Q
from rest_framework.decorators import api_view
from common.rest_utils import login_required_for_rest
from admin_event_source_type.service_clients import *
from rest_framework.response import Response


# Create your views here.
logger = logging.getLogger('root')


class EventSourceTypeList(LoginRequiredMixin, PermissionRequiredMixin, FilteredListView):
    # Get an instance of a logger
    paginate_by = 10
    template_name = 'admin_event_source_type/list.html'
    permission_required = 'auth.can_use_admin_event_source_type'

    def get_queryset(self):
        filter = self.build_filter()
        order = ['name' if 'order' not in self.request.GET else self.request.GET.get('order'), 'id']
        logger.info('get_queryset - {}|  filter :{},    order: {}'.format(__name__, filter, order))
        return EventSourceType.objects.filter(~Q(code='REACTION-WORKER'), **filter).order_by(*order)


class EventSourceTypeUpdateCreateView(LoginRequiredMixin, PermissionRequiredMixin):
    form_class = EventSourceTypeForm
    model = EventSourceType
    template_name = 'admin_event_source_type/form.html'
    permission_required = 'auth.can_use_admin_event_source_type'

    def get_success_url(self):
        return reverse_lazy('admin_event_source_type_list')

class EventSourceTypeUpdate(EventSourceTypeUpdateCreateView, UpdateView):
    pass

class EventSourceTypeCreate(EventSourceTypeUpdateCreateView, CreateView):
    pass

# class EventSourceTypeCreate(CreateView):
#     model = EventSourceType
#     form_class = EventSourceTypeForm
#     template_name = 'admin_event_source_type/form.html'


@login_required
@permission_required('auth.can_use_admin_event_source_type')
def delete_event_source_type(request, pk):
    logger.info('delete_event_source_type is called - request={}; pk={}'.format(request, pk))
    EventSourceType.objects.filter(id=pk).delete()
    return HttpResponseRedirect(reverse_lazy('admin_event_source_type_list'))


# check the expression
@api_view(['POST'])
@login_required_for_rest
@permission_required('auth.can_use_admin_event_source_type')
def send_identifiers_to_be_tested(request):
    logger.info('send_identifiers_to_be_tested / GET is called - request={}'.format(request.data))
    # calling the REST service
    rest_response = call_check_identifiers(request.data.get('message'),
                                           request.POST.getlist('identifiers[]'),
                                           request.data.get('dataType'),
                                           request.data.get('namespaces'))
    logger.debug('rest_response={}'.format(rest_response))
    return Response(status=rest_response.error_code, data=rest_response.message)
