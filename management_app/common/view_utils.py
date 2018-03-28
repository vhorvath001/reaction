from django.views.generic import ListView
import sys,traceback
from django.template import loader
from django.template import RequestContext, Context
from django.http import HttpResponseServerError
import logging


logger = logging.getLogger('root')


class FilteredListView(ListView):
    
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
        context = super(FilteredListView, self).get_context_data(**kwargs)
        # adding the filters and order back to the context (in order to be visible for the next request -> they shouldn't disappear if I typed them and click on the Filter! button)
        for param in self.request.GET:
            if (param.startswith('filter_')):
                context[param] = self.request.GET.get(param, '')
        if 'order' in self.request.GET:
            context['order'] = self.request.GET.get('order')
        return context


def custom_500(request):
    logger.error(sys.exc_info())
    t = loader.get_template('500.html')
    type, value, tb = sys.exc_info()
    return HttpResponseServerError(t.render(Context({
        'exception_value': value,
        'value': type,
        'traceback': traceback.format_exception(type, value, tb)
    }, RequestContext(request))))