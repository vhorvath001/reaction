from common.rest_utils import call_rest


def call_start_scheduling(pk, username, session):
    url = '/executionflow/start/scheduled'
    payload = {'scheduledExecutionFlowId': pk}

    call_rest(payload, url, 'POST', username, session)

    
def call_get_next_run(cron, username, session):
    url = '/utils/cron/nextrun'
    payload = {'cron': cron}

    resp = call_rest(payload, url, 'GET', username, session)

    return resp
