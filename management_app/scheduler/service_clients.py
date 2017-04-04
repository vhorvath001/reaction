import requests
import json
from django.conf import settings # import the settings file
import logging
import urllib.parse

from django.forms.models import model_to_dict
import json

logger = logging.getLogger('root')


def call_start_scheduling(pk):
    call(settings.REACTION_ENGINE_REST_URL + '/executionflow/start/scheduled', pk)
    
def call_stop_scheduling(pk):
    call(settings.REACTION_ENGINE_REST_URL + '/executionflow/stop/scheduled', pk)
    
def call(url, pk):
    # TODO load balancing ???
    # TODO put the URL to config file
    # building the payload
    payload = {'scheduledExecutionFlowId': pk}
    # calling the REST
    logger.debug('Sending a POST request to {}, the payload is {}.'.format(url, payload));
    resp = requests.post(url, json = payload, timeout = 20 )
    logger.debug('The response is {}'.format(resp))
    # TODO error handling:http://docs.python-requests.org/en/master/user/quickstart/#errors-and-exceptions
    resp.raise_for_status()
    
    
def call_get_next_run(cron):
    url = settings.REACTION_ENGINE_REST_URL + '/utils/cron/nextrun'
    # building the payload
    payload = {'cron': cron}
    # calling the REST
    logger.debug('Sending a GET request to {} to get the next run, the payload is {}.'.format(url, payload));
    resp = requests.get(url, json = payload, timeout=20)
    logger.debug('The response is {}'.format(resp))
    # TODO error handling:http://docs.python-requests.org/en/master/user/quickstart/#errors-and-exceptions
    resp.raise_for_status()
    return resp
