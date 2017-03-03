import logging
from django.views.generic import ListView
from common.view_utils import FilteredListView
from .models import Event


logger = logging.getLogger('root')


class MonitoringList(FilteredListView):
	logger.debug('MonitoringList is called - {}'.format(__name__))
	paginate_by = 15
	template_name = 'monitoring/list.html'
	
	def get_queryset(self):
		filter = self.build_filter()
		
		
		#del filter['filer_start_date']
		
		
		
		order = ['start_date' if 'order' not in self.request.GET else self.request.GET.get('order'), 'id']
		logger.debug('get_queryset - {}|  filter :{},    order: {}'.format(__name__, filter, order))
		
		
		return Event.objects.filter(**filter).order_by(*order)
			#.filter( str(start_date) )\
			
