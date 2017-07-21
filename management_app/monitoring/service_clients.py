from common.rest_utils import call_rest


def call_restart_eventlife(pk, username):
    url = '/executionflow/start/eventlife'
    payload = {'eventLifeId': pk,
               'byWhom': username}

    call_rest(payload, url, 'POST')
