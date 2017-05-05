import requests
import json
from django.conf import settings # import the settings file
import logging


logger = logging.getLogger('root')


def call_check_pattern(pk, log_entry):
    # TODO load balancing ???
    # TODO put the URL to config file
    url = settings.REACTION_ENGINE_REST_URL + '/utils/logheaderpattern/check'
    payload = {'systemId': pk, 'logEntry': log_entry}
    
    logger.debug('Sending a GET request to {}, the payload is {}.'.format(url, payload));
    resp = requests.get(url, json = payload, timeout = 20 )
    logger.debug('The response is {}, its content is {}'.format(resp, resp.content))
    
    # TODO error handling:http://docs.python-requests.org/en/master/user/quickstart/#errors-and-exceptions
    resp.raise_for_status()
    
    return resp.content