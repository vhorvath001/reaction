import logging
import datetime
from django.contrib.auth.decorators import login_required, permission_required
from django.views.decorators.csrf import csrf_protect
from django.shortcuts import render
from admin_execution_flow.models import ExecutionFlow
from common.utils import *
from monitoring.models import Event
from django.db.models import Count, DateTimeField
from django.db.models.functions import Trunc

logger = logging.getLogger('root')


@login_required
@permission_required('auth.can_use_statistics')
@csrf_protect
def index(request):
    logger.debug('Statistics - incidents by flow is called')
    # build the access_groups filter
    access_groups_conditions = build_filter_access_groups(request.user.profile.access_groups, False, '')
    # building the execution flow list
    execution_flows = ExecutionFlow.objects.filter(access_groups_conditions, Q(status='VALID') | Q(status='FROZEN')).order_by('name')
    context = { 'execution_flows': execution_flows }
    grap_data_text = ''
    # building the initiator list
    context['initiators'] = ['BY_LOG', 'BY_SCHEDULER', 'MANUALLY']
    if request.method == 'POST':
        # getting the parameters
        start_date = check_date(request.POST.get('start_date'))
        end_date = check_date(request.POST.get('end_date'))
        initiator = request.POST.get('initiator')
        execution_flow_id = request.POST.get('execution_flow_id')
        time_scale = request.POST.get('time_scale')
        logger.debug('initiator={}, execution flow id={}, start_date={}, end_date={}'.format(initiator, execution_flow_id, start_date, end_date))
        if start_date >= end_date:
            raise ValueError("The start date has to be smaller than the end date!")
        # executing the query
        event_cnt = Event.objects.select_related('error_detector') \
                                 .filter(start_date__gte = start_date, end_date__lte = end_date, initiated_by = initiator) \
                                 .filter(Q(execution_flow_id = execution_flow_id) | Q(error_detector__execution_flow_id = execution_flow_id) ) \
                                 .annotate(perc = Trunc('start_date', time_scale, output_field=DateTimeField())) \
                                 .values('perc', 'status')\
                                 .annotate(cnt=Count('id'))\
                                 .order_by('perc', 'status')

        current_timestamp = None
        rec = {}
        sum_cnt = 0
        selected_status = sorted(request.POST.getlist('selected_status'))
        columns = ','.join(["'" + str(ss) + "'" for ss in selected_status])
        # possible values: CANCELLED, CONFIRMATION_NEEDED, FAILED, FINISHED, IGNORED, REJECTED, SCHEDULED, STARTED, WAITING_FOR_OTHERS, ALL
        graph_data = ["['Date', " + ('' if not columns else (columns+',')) + " 'ALL']"]
        for cnt in event_cnt:
            timestamp = cnt.get('perc').timestamp()*1000
            if not current_timestamp:
                current_timestamp = timestamp
                rec[cnt.get('status')] = cnt.get('cnt')
                sum_cnt += cnt.get('cnt')
            else:
                if current_timestamp != timestamp:
                    # add the status counts to graph_data that belong to the current_timestamp
                    add_to_graph_data(current_timestamp, graph_data, rec, selected_status, sum_cnt)
                    # reset variables
                    rec = {}
                    current_timestamp = timestamp
                    rec[cnt.get('status')] = cnt.get('cnt')
                    sum_cnt = cnt.get('cnt')
                else:
                    rec[cnt.get('status')] = cnt.get('cnt')
                    sum_cnt += cnt.get('cnt')
        if rec:
            add_to_graph_data(current_timestamp, graph_data, rec, selected_status, sum_cnt)
        # putting back the parameter to the context
        context['start_date'] = request.POST.get('start_date')
        context['end_date'] = request.POST.get('end_date')
        context['selected_execution_flow_id'] = request.POST.get('execution_flow_id')
        context['initiator'] = request.POST.get('initiator')
        context['selected_status'] = request.POST.getlist('selected_status')
        context['selected_time_scale'] = request.POST.get('time_scale')
        grap_data_text = ','.join(graph_data)
    context['graph_data'] = '[' + grap_data_text + ']'
    return render(request, 'stat_by_flow/index.html', context)


def add_to_graph_data(current_timestamp, graph_data, rec, selected_status, sum_cnt):
    row = '[new Date(' + str(int(current_timestamp)) + '), '
    for ss in selected_status:
        row += get_cnt(rec, ss) + ','
    row += str(sum_cnt) + ']'
    graph_data.append(row)


def check_date(datetime_text):
    # sample: 2017.03.16 14:59:01
    try:
        return datetime.datetime.strptime(datetime_text, '%Y.%m.%d %H:%M:%S')
    except ValueError:
        raise ValueError("Incorrect data format, should be YYYY.mm.dd HH:MM:SS (e.g. 2017.03.16 17:00:41) !")


def get_cnt(rec, st):
    if st in rec:
        return str(rec.get(st))
    else:
        return '0'
