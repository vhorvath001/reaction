import requests
import json
from django.conf import settings # import the settings file
import logging


logger = logging.getLogger('root')


def call_approve(pk, user):
    payload = {'eventId': pk,
               'byWhom' : user}
    call(payload, '/executionflow/approve', 'post')

def call_approve_and_forced_start(pk, user):
    payload = {'eventId': pk,
               'byWhom' : user}
    call(payload, '/executionflow/approve_and_forced_start', 'post')

def call_get_next_in_maintenance_window(system):
    payload = {'systmId': system.id}
    resp = call(payload, '/utils/maintenancewindow/next', 'get')
    return resp.text


def call(payload, url, verb):
    # TODO load balancing ???
    # TODO put the URL to config file
    url = settings.REACTION_ENGINE_REST_URL + url
    
    logger.debug('Sending a POST request to {}, the payload is {}.'.format(url, payload));
    if verb == 'post':
        resp = requests.post(url, json = payload, timeout = 20 )
    elif verb == 'get':
        resp = requests.get(url, json=payload, timeout=20)
    logger.debug('The response is {}'.format(resp))
    
    # TODO error handling:http://docs.python-requests.org/en/master/user/quickstart/#errors-and-exceptions
    resp.raise_for_status()
    return resp