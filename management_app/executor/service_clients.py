import requests
import json
from django.conf import settings # import the settings file
import logging


logger = logging.getLogger('root')


def call_start_execution_flow(pk, reason, date):
    # TODO load balancing ???
    # TODO put the URL to config file
    url = settings.REACTION_ENGINE_REST_URL + '/executionflow/start/manual'
    payload = {'executionFlowId': pk,
               'date': date,
               'reason': reason};
    logger.debug('Sending a POST request to {}, the payload is {}.'.format(url, payload));
    resp = requests.post(url, json = payload, timeout = 20 )
    logger.debug('The response is {} and the content is {}'.format(resp, resp.text))
    
    # TODO error handling:http://docs.python-requests.org/en/master/user/quickstart/#errors-and-exceptions
    resp.raise_for_status()
    
    return resp.text