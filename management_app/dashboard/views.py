import logging
from datetime import datetime, timedelta
from django.contrib.auth.decorators import login_required, permission_required
from django.db.models import Count
from django.shortcuts import render
from common.rest_utils import login_required_for_rest
from monitoring.models import Event
from rest_framework.decorators import api_view
from rest_framework.response import Response
from rest_framework import status

logger = logging.getLogger('root')

@login_required
@permission_required('auth.can_use_worker_status')
def index(request):
    logger.info('Getting the status of the workers. {}'.format(request))
    context = {}
    return render(request, 'dashboard/index.html', context)


# -------------------------------------------------- for REST --------------------------------------------------
@login_required_for_rest
@permission_required('auth.can_use_monitoring')
@api_view(['GET'])
def feed_p1(request):
    logger.info('Feeding the panel1 (general status of execution flows) of dashboard.')

    # query the dateperiod of logged in user
    filter = create_date_filter(request.user.profile.dashboard_p1_dateperiod)

    # query the events
    statuses = ['FAILED', 'FINISHED', 'IGNORED', 'STARTED']
    result = Event.objects.filter(status__in = statuses, **filter) \
                 .values('status') \
                 .annotate(cnt = Count('status')) \
                 .order_by('cnt') \
                 .values_list('status', 'cnt')

    return Response(result, status = status.HTTP_200_OK)


@login_required_for_rest
@permission_required('auth.can_use_monitoring')
@api_view(['GET'])
def load_initial_data(request):
    logger.info('Loading the initial data for dashboard.')

    return Response({'autorefresh': request.user.profile.dashboard_autorefresh,
                     'dateperiod': {
                         'p1': request.user.profile.dashboard_p1_dateperiod,
                         'p2': request.user.profile.dashboard_p2_dateperiod,
                         'p3': request.user.profile.dashboard_p3_dateperiod,
                         'p4': request.user.profile.dashboard_p4_dateperiod,
                     }}, status = status.HTTP_200_OK)


@login_required_for_rest
@permission_required('auth.can_use_monitoring')
@api_view(['POST'])
def save_dateperiod(request):
    logger.info('Saving the time period of dashboard. panel={}, date period={}',
                request.data['panel'], request.data['dateperiod'])
    if (request.data['panel'] and request.data['panel'] == 'p1'):
        profile = request.user.profile
        profile.dashboard_p1_dateperiod = request.data['dateperiod']
        profile.save()
    else:
        return Response(status = status.HTTP_422_UNPROCESSABLE_ENTITY, data = 'The panel attribute is missing or it has invalid value!')
    return Response(status = status.HTTP_200_OK)


# -------------------------------------------------- for REST --------------------------------------------------

def calculate_start_date(timeframe):
    return datetime.now() - timedelta(seconds = timeframe)


def create_date_filter(dateperiod_text):
    filter = {}
    if dateperiod_text == 'STARTED_LAST_10MINS':
        start_date = datetime.now() - timedelta(minutes=10)
    elif dateperiod_text == 'STARTED_LAST_30MINS':
        start_date = datetime.now() - timedelta(minutes=30)
    elif dateperiod_text == 'STARTED_LAST_1HOUR':
        start_date = datetime.now() - timedelta(hours=1)
    elif dateperiod_text == 'STARTED_LAST_3HOURS':
        start_date = datetime.now() - timedelta(hours=3)
    elif dateperiod_text == 'STARTED_TODAY':
        start_date = datetime.now().replace(hour=0, minute=0, second=0, microsecond=0)
        filter['start_date__lt'] = datetime.now().replace(hour=0, minute=0, second=0, microsecond=0) + timedelta(days=1)
    elif dateperiod_text == 'STARTED_YESTERDAY':
        start_date = datetime.now().replace(hour=0, minute=0, second=0, microsecond=0) - timedelta(days=1)
        filter['start_date__lt'] = datetime.now().replace(hour=0, minute=0, second=0, microsecond=0)
    elif dateperiod_text == 'STARTED_THIS_WEEK':
        today_midnight = datetime.now().replace(hour=0, minute=0, second=0, microsecond=0)
        start_date = today_midnight - timedelta(days=today_midnight.weekday())
        filter['start_date__lt'] = datetime.now()
    elif dateperiod_text == 'STARTED_LAST_WEEK':
        today_midnight = datetime.now().replace(hour=0, minute=0, second=0, microsecond=0)
        # the Monday last week
        start_date = today_midnight - timedelta(days=today_midnight.weekday(), weeks=1)
        # the Sunday last week
        filter['start_date__lt'] = today_midnight - (timedelta(days=today_midnight.weekday() + 1))
    elif dateperiod_text == 'STARTED_THIS_MONTH':
        start_date = datetime.now().replace(day=1, hour=0, minute=0, second=0, microsecond=0)
        filter['start_date__lt'] = datetime.now()
    elif dateperiod_text == 'STARTED_LAST_MONTH':
        last_month = datetime.now().replace(day=1, hour=0, minute=0, second=0, microsecond=0) - timedelta(days=1)
        start_date = last_month.replace(day=1, hour=0, minute=0, second=0, microsecond=0)
        filter['start_date__lt'] = datetime.now().replace(day=1, hour=0, minute=0, second=0, microsecond=0)
    elif dateperiod_text == 'STARTED_THIS_YEAR':
        start_date = datetime.now().replace(month=1, day=1, hour=0, minute=0, second=0, microsecond=0)
        filter['start_date__lt'] = datetime.now()
    else:
        raise Exception('Invalid date period filter! - ' + dateperiod_text)
    filter['start_date__gt'] = start_date
    return filter
