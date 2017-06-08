import requests
import json
from django.conf import settings # import the settings file
import logging


logger = logging.getLogger('root')


def call_restart_eventlife(pk, user):
    # TODO load balancing ???
    # TODO put the URL to config file
    url = settings.REACTION_ENGINE_REST_URL + '/executionflow/start/eventlife'
    payload = {'eventLifeId': pk,
               'byWhom': user}
    
    logger.debug('Sending a POST request to {}, the payload is {}.'.format(url, payload));
    resp = requests.post(url, json = payload, timeout = 20 )
    logger.debug('The response is {}'.format(resp))
    
    # TODO error handling:http://docs.python-requests.org/en/master/user/quickstart/#errors-and-exceptions
    resp.raise_for_status()