import logging
import datetime
from django.views.generic import ListView
from common.view_utils import FilteredListView
from .models import Event, EventLife


logger = logging.getLogger('root')


class MonitoringList(FilteredListView):
	logger.debug('MonitoringList is called - {}'.format(__name__))
	paginate_by = 10
	template_name = 'monitoring/list.html'
	
	def get_queryset(self):
		# build the filter
		filter = self.build_filter()
		#      but successful is boolean so handle it differently
		filter.pop('successful__contains', None)
		if self.request.GET.get('filter_successful') and self.request.GET.get('filter_successful') in ['True','False']:
			filter['successful'] = self.request.GET.get('filter_successful')
		#      build the date filters
		self.build_filter_date(filter, self.request.GET.get('by_date'), self.request.GET.get('start_date'), self.request.GET.get('end_date'))
		# build the order
		order = ['-start_date' if 'order' not in self.request.GET else self.request.GET.get('order'), 'id']
		logger.debug('get_queryset - {}|  filter :{},    order: {}'.format(__name__, filter, order))
		# execute the query
		return Event.objects.filter(**filter).order_by(*order)

	def get_context_data(self, **kwargs):
		context = super(MonitoringList, self).get_context_data(**kwargs)
		# adding the filters, order and parent_id back to the context (in order to be visible for the next request -> they shouldn't disappear if I typed them and click on the Filter! button)
		for param in self.request.GET:
			if (param.startswith('filter_')):
				context[param] = self.request.GET.get(param, '')
		if 'order' in self.request.GET:
			context['order'] = self.request.GET.get('order')
		else:
			context['order'] = '-start_date'
		if 'by_date' in self.request.GET:
			context['by_date'] = self.request.GET.get('by_date')
		if 'start_date' in self.request.GET and self.request.GET.get('by_date') == 'BETWEEN':
			context['start_date'] = self.request.GET.get('start_date')
		if 'end_date' in self.request.GET and self.request.GET.get('by_date') == 'BETWEEN':
			context['end_date'] = self.request.GET.get('end_date')
		return context

	def build_filter_date(self, filter,by_date, start_date_text, end_date_text):
		end_date = datetime.datetime.now()
		# set the start date
		if by_date is None:
			return
		elif by_date == 'BETWEEN':
			start_date = self.check_date(start_date_text)
			end_date = self.check_date(end_date_text)
		elif by_date == 'NULL':
			return
		elif by_date == 'LAST_5MINS':
			start_date = datetime.datetime.now() - datetime.timedelta(minutes=5)
		elif by_date == 'LAST_30MINS':
			start_date = datetime.datetime.now() - datetime.timedelta(minutes=30)
		elif by_date == 'LAST_1HOUR':
			start_date = datetime.datetime.now() - datetime.timedelta(hours=1)
		elif by_date == 'LAST_1DAY':
			start_date = datetime.datetime.now() - datetime.timedelta(days=1)
		elif by_date == 'LAST_3DAYS':
			start_date = datetime.datetime.now() - datetime.timedelta(days=3)
		elif by_date == 'LAST_7DAYS':
			start_date = datetime.datetime.now() - datetime.timedelta(days=7)
		filter['start_date__range'] = (start_date, end_date)
	
	def check_date(self, datetime_text):
		# sample: 2017.03.16 14:59:01
		try:
			return datetime.datetime.strptime(datetime_text, '%Y.%m.%d %H:%M:%S')
		except ValueError:
			raise ValueError("Incorrect data format, should be YYYY-MM-DD")
	
			
class MonitoringDetailsView(ListView):
	paginate_by = 10
	template_name = 'monitoring/details.html'
	
	def get_queryset(self):
		event_id = self.kwargs.get('pk')
		return EventLife.objects.filter(event__id=event_id)