import logging
from datetime import datetime, timedelta
from django.contrib.auth.decorators import login_required, permission_required
from django.db.models import Count, DateTimeField
import calendar
from django.db.models.functions import Trunc
from django.shortcuts import render
from common.rest_utils import login_required_for_rest
from monitoring.models import Event
from rest_framework.decorators import api_view
from rest_framework.response import Response
from rest_framework import status
from django.shortcuts import get_object_or_404
from admin_execution_flow.models import ExecutionFlow
from functools import reduce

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
    logger.info('Feeding the panel1 (FAILED / FINISHED / STARTED / IGNORED flows) of dashboard.')

    # query the dateperiod of logged in user
    date_filter, detail, date_array, date_format = process_date_period(request.user.profile.dashboard_p1_dateperiod)

    # query the events
    statuses = ['FAILED', 'FINISHED', 'IGNORED', 'STARTED']
    result = Event.objects.filter(status__in = statuses, **date_filter) \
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
    logger.info('Saving the time period of dashboard. panel={}, date period={}', request.data['panel'], request.data['dateperiod'])
    if request.data['panel'] and request.data['dateperiod']:
        profile = request.user.profile
        if request.data['panel'] == 'p1':
            profile.dashboard_p1_dateperiod = request.data['dateperiod']
        elif request.data['panel'] == 'p2':
            profile.dashboard_p2_dateperiod = request.data['dateperiod']
        elif request.data['panel'] == 'p3':
            profile.dashboard_p3_dateperiod = request.data['dateperiod']
        elif request.data['panel'] == 'p4':
            profile.dashboard_p4_dateperiod = request.data['dateperiod']
        else:
            return Response(status=status.HTTP_422_UNPROCESSABLE_ENTITY, data='The panel attribute has and invalid value!')
        profile.save()
        return Response(status = status.HTTP_200_OK)
    else:
        return Response(status=status.HTTP_422_UNPROCESSABLE_ENTITY , data='The panel and/or dateperiod attributes are missing!')


@login_required_for_rest
@permission_required('auth.can_use_monitoring')
@api_view(['GET'])
def feed_p2(request):
    logger.info('Feeding the panel2 (information about selected execution flows) of dashboard.')

    # query the dateperiod of logged in user
    date_filter, detail, date_array, date_format = process_date_period(request.user.profile.dashboard_p2_dateperiod)

    flows = [request.user.profile.dashboard_p2_flow0, request.user.profile.dashboard_p2_flow1,
             request.user.profile.dashboard_p2_flow2, request.user.profile.dashboard_p2_flow3]

    # loop through the systems and query the events
    flows_data = []
    for flow in flows:
        if flow:
            # https://docs.djangoproject.com/en/2.0/ref/models/database-functions/
            events = Event.objects.filter(execution_flow = flow, **date_filter) \
                                  .annotate(date = Trunc('start_date', detail, output_field=DateTimeField())) \
                                  .values('date') \
                                  .annotate(cnt = Count('execution_flow')) \
                                  .values('date', 'cnt') \
                                  .order_by('date')
            # looping through all the dates in the dateperiod and if there is value in the query then put it there
            graph = [[d.timestamp()*1000, get_cnt(events, d)] for d in date_array]
            # calculating the sum
            cnt = reduce(lambda x,y: x + y['cnt'], events, 0)

            flows_data.append({'name': flow.name,
                               'count': cnt,
                               'graph': graph})
        else:
            flows_data.append({})
    result = {
        'flows': flows_data,
        # 'systems': [{},
        #             {},
        #             {
        #                 'name': '???????',
        #                 'count': '1',
        #                 'graph': [
        #                     ['1524063300000', '1'],     # 2018-04-08 16:55:00
        #                     ['1524063360000', '3'],     # 2018-04-08 16:56:00
        #                     ['1524063420000', '0'],
        #                     ['1524063480000', '5'],
        #                 ]
        #             },
        #             {}],
        'date_format': date_format,
    }
    return Response(result, status = status.HTTP_200_OK)


@login_required_for_rest
@permission_required('auth.can_use_monitoring')
@api_view(['POST'])
def manage_flow_in_square(request):
    logger.info('Managing the selected flow on dashboard. method={}, data={}', request.method, request.data)

    profile = request.user.profile
    if request.method == 'POST':
        if request.data['squareNumber'] and request.data['executionFlowId']:
            executionFlow = get_object_or_404(ExecutionFlow, id=int(request.data['executionFlowId']))
            return set_profile_dashboard_flow(profile, executionFlow, request.data['squareNumber'])
        else:
            return Response(status=status.HTTP_422_UNPROCESSABLE_ENTITY, data='The squareNumber and/or executionFlowId attributes are missing!')
    else:
        return Response(status=status.HTTP_405_METHOD_NOT_ALLOWED)


@login_required_for_rest
@permission_required('auth.can_use_monitoring')
@api_view(['DELETE'])
def remove_flow_from_square(request, squareNr):
    logger.info('Removing the flow from dashboard. squareNumber={}', squareNr)

    profile = request.user.profile
    return set_profile_dashboard_flow(profile, None, squareNr)


@login_required_for_rest
@permission_required('auth.can_use_monitoring')
@api_view(['GET'])
def feed_p3(request):
    logger.info('Feeding the panel3 (information about selected systems) of dashboard.')

    # query the dateperiod of logged in user
    date_filter, detail, date_array, date_format = process_date_period(request.user.profile.dashboard_p2_dateperiod)

    systems = [request.user.profile.dashboard_p2_system0, request.user.profile.dashboard_p2_system1,
               request.user.profile.dashboard_p2_system2, request.user.profile.dashboard_p2_system3]

    # loop through the systems and query the events
    systems_data = []
    for system in systems:
        if system:
            # https://docs.djangoproject.com/en/2.0/ref/models/database-functions/
            events = Event.objects.filter(systm = system, **date_filter) \
                                  .annotate(date = Trunc('start_date', detail, output_field=DateTimeField())) \
                                  .values('date') \
                                  .annotate(cnt = Count('systm')) \
                                  .values('date', 'cnt') \
                                  .order_by('date')
            # looping through all the dates in the dateperiod and if there is value in the query then put it there
            graph = [[d.timestamp()*1000, get_cnt(events, d)] for d in date_array]

            systems_data.append({'name': system.name,
                                 'count': 23,
                                 'graph': graph})
        else:
            systems_data.append({})


    result = {
        'systems': systems_data,
        # 'systems': [{},
        #             {},
        #             {
        #                 'name': '???????',
        #                 'count': '1',
        #                 'graph': [
        #                     ['1524063300000', '1'],     # 2018-04-08 16:55:00
        #                     ['1524063360000', '3'],     # 2018-04-08 16:56:00
        #                     ['1524063420000', '0'],
        #                     ['1524063480000', '5'],
        #                 ]
        #             },
        #             {}],
        'date_format': date_format,
        '_a_': events,
        '_graph': graph
    }

    return Response(result, status = status.HTTP_200_OK)


@login_required_for_rest
@permission_required('auth.can_use_monitoring')
@api_view(['GET'])
def feed_p4(request):
    logger.info('Feeding the panel4 of dashboard.')

    return Response({}, status = status.HTTP_200_OK)


# -------------------------------------------------- others --------------------------------------------------

def calculate_start_date(timeframe):
    return datetime.now() - timedelta(seconds = timeframe)


def get_cnt(events, d):
    for event in events:
        if event['date'].timestamp() == d.timestamp():
            return event['cnt']
    return 0

# will return
# - date_filter: contains the filter conditions for the query
# - date_array: contains all the dates in the date period in the specific details (e.g. STARTED_LAST_10MINS -> 10 dates from now increasing 1 minute)
# - detail: the value for the Trunc() function in the query (e.g. STARTED_LAST_10MINS: group by minute, STARTED_TODAY: by hour, etc)
def process_date_period(dateperiod_text):
    date_filter = {}
    now = datetime.now()
    end_date = now
    if dateperiod_text == 'STARTED_LAST_10MINS':
        start_date = now - timedelta(minutes=10)
        detail = 'minute'
        date_array = [now.replace(second=0, microsecond=0) - timedelta(minutes=1 * x) for x in list(range(0, 10))]
        date_format = 'yyyy.MM.dd HH:mm'
    elif dateperiod_text == 'STARTED_LAST_30MINS':
        start_date = now - timedelta(minutes=30)
        detail = 'minute'
        date_array = [now.replace(second=0, microsecond=0) - timedelta(minutes=1 * x) for x in list(range(0, 30))]
        date_format = 'yyyy.MM.dd HH:mm'
    elif dateperiod_text == 'STARTED_LAST_1HOUR' or dateperiod_text == '':
        start_date = now - timedelta(hours=1)
        detail = 'minute'
        date_array = [now.replace(second=0, microsecond=0) - timedelta(minutes=1 * x) for x in list(range(0, 60))]
        date_format = 'yyyy.MM.dd HH:mm'
    elif dateperiod_text == 'STARTED_LAST_4HOURS':
        start_date = now - timedelta(hours=4)
        detail = 'hour'
        date_array = [now.replace(minute=0, second=0, microsecond=0) - timedelta(hours=1 * x) for x in list(range(0, 4))]
        date_format = 'yyyy.MM.dd ha'
    elif dateperiod_text == 'STARTED_TODAY':
        start_date = now.replace(hour=0, minute=0, second=0, microsecond=0)
        detail = 'hour'
        date_array = [now.replace(minute=0, second=0, microsecond=0) - timedelta(hours=1 * x) for x in list(range(0, now.hour+1))]
        date_format = 'yyyy.MM.dd ha'
    elif dateperiod_text == 'STARTED_YESTERDAY':
        start_date = now.replace(hour=0, minute=0, second=0, microsecond=0) - timedelta(days=1)
        end_date = now.replace(hour=0, minute=0, second=0, microsecond=0)
        detail = 'hour'
        date_array = [now.replace(hour=23, minute=0, second=0, microsecond=0) - timedelta(hours=1 * x) - timedelta(days=1) for x in list(range(0, 24))]
        date_format = 'yyyy.MM.dd ha'
    elif dateperiod_text == 'STARTED_THIS_WEEK':
        today_midnight = now.replace(hour=0, minute=0, second=0, microsecond=0)
        start_date = today_midnight - timedelta(days=today_midnight.weekday())
        detail = 'day'
        date_array = [now.replace(hour=0, minute=0, second=0, microsecond=0) - timedelta(days=1 * x) for x in list(range(0, now.weekday()+1))]
        date_format = 'yyyy.MM.dd'
    elif dateperiod_text == 'STARTED_LAST_WEEK':
        today_midnight = now.replace(hour=0, minute=0, second=0, microsecond=0)
        # the Monday last week
        start_date = today_midnight - timedelta(days=today_midnight.weekday(), weeks=1)
        # the Monday 00:00 this week
        end_date = today_midnight - timedelta(days=today_midnight.weekday())
        detail = 'day'
        last_Sunday = now.replace(hour=0, minute=0, second=0, microsecond=0) - timedelta(days = now.weekday() + 1)
        date_array = [last_Sunday - timedelta(days=1 * x) for x in list(range(0, 7))]
        date_format = 'yyyy.MM.dd'
    elif dateperiod_text == 'STARTED_THIS_MONTH':
        start_date = now.replace(day=1, hour=0, minute=0, second=0, microsecond=0)
        detail = 'day'
        date_array = [now.replace(hour=0, minute=0, second=0, microsecond=0) - timedelta(days=1 * x) for x in list(range(0, now.day))]
        date_format = 'yyyy.MM.dd'
    elif dateperiod_text == 'STARTED_LAST_MONTH':
        last_month = now.replace(day=1, hour=0, minute=0, second=0, microsecond=0) - timedelta(days=1)
        start_date = last_month.replace(day=1, hour=0, minute=0, second=0, microsecond=0)
        end_date = now.replace(day=1, hour=0, minute=0, second=0, microsecond=0)
        detail = 'day'
        month_length = calendar.monthrange(now.year, now.month-1)[1]
        previous_month = now.replace(day=1, hour=0, minute=0, second=0, microsecond=0) - timedelta(days=1)
        date_array = [previous_month.replace(day=month_length, hour=0, minute=0, second=0, microsecond=0) - timedelta(days=1 * x) for x in list(range(0, month_length))]
        date_format = 'yyyy.MM.dd'
    elif dateperiod_text == 'STARTED_THIS_YEAR':
        start_date = now.replace(month=1, day=1, hour=0, minute=0, second=0, microsecond=0)
        detail = 'month'
        date_array = [now.replace(month=x, day=1, hour=0, minute=0, second=0, microsecond=0) for x in list(range(now.month, 0, -1))]
        date_format = 'yyyy MMM'
    else:
        raise Exception('Invalid date period filter! - ' + dateperiod_text)
    date_filter['start_date__gte'] = start_date
    date_filter['start_date__lt'] = end_date
    return date_filter, detail, date_array, date_format


def set_profile_dashboard_flow(profile, value, squareNumber):
    if squareNumber == '0':
        profile.dashboard_p2_flow0 = value
    elif squareNumber == '1':
        profile.dashboard_p2_flow1 = value
    elif squareNumber == '2':
        profile.dashboard_p2_flow2 = value
    elif squareNumber == '3':
        profile.dashboard_p2_flow3 = value
    else:
        return Response(status=status.HTTP_422_UNPROCESSABLE_ENTITY, data='The squareNumber attribute has and invalid value!')
    profile.save()
    return Response(status=status.HTTP_200_OK)
