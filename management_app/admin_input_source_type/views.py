from .models import InputSourceType
from .forms import InputSourceTypeForm
from common.view_utils import FilteredListView
import logging
from django.contrib.auth.mixins import LoginRequiredMixin, PermissionRequiredMixin
from django.views.generic import ListView, UpdateView, CreateView
from django.contrib.auth.decorators import login_required, permission_required
from django.core.urlresolvers import reverse_lazy
from django.http import HttpResponseRedirect
from django.db.models import Q


# Create your views here.
logger = logging.getLogger('root')


class InputSourceTypeList(LoginRequiredMixin, PermissionRequiredMixin, FilteredListView):
    # Get an instance of a logger
    paginate_by = 10
    template_name = 'admin_input_source_type/list.html'
    permission_required = 'auth.can_use_admin_input_source_type'

    def get_queryset(self):
        filter = self.build_filter()
        order = ['name' if 'order' not in self.request.GET else self.request.GET.get('order'), 'id']
        logger.info('get_queryset - {}|  filter :{},    order: {}'.format(__name__, filter, order))
        return InputSourceType.objects.filter(~Q(code='REACTION-WORKER'), **filter).order_by(*order)


class InputSourceTypeUpdateCreateView(LoginRequiredMixin, PermissionRequiredMixin):
    form_class = InputSourceTypeForm
    model = InputSourceType
    template_name = 'admin_input_source_type/form.html'
    permission_required = 'auth.can_use_admin_input_source_type'

    def get_success_url(self):
        return reverse_lazy('admin_input_source_type_list')

class InputSourceTypeUpdate(InputSourceTypeUpdateCreateView, UpdateView):
    pass

class InputSourceTypeCreate(InputSourceTypeUpdateCreateView, CreateView):
    pass

# class InputSourceTypeCreate(CreateView):
#     model = InputSourceType
#     form_class = InputSourceTypeForm
#     template_name = 'admin_input_source_type/form.html'


@login_required
@permission_required('auth.can_use_admin_input_source_type')
def delete_input_source_type(request, pk):
    logger.info('delete_input_source_type is called - request={}; pk={}'.format(request,pk))
    InputSourceType.objects.filter(id=pk).delete()
    return HttpResponseRedirect(reverse_lazy('admin_input_source_type_list'))