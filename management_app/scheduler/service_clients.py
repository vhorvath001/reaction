from common.rest_utils import call_rest
import urllib


def call_start_scheduling(pk):
    url = '/executionflow/start/scheduled'
    payload = {'scheduledExecutionFlowId': pk}

    return call_rest(payload, url, 'POST')

    
def call_get_next_run(cron):
    #return call_rest(None, '/utils/cron/nextrun/' + urllib.parse.quote_plus(cron), 'GET')
    return call_rest(None, '/utils/cron/nextrun/' + cron, 'GET')
