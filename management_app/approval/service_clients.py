from common.rest_utils import call_rest


def call_approve(pk, username):
    payload = {'eventId': pk,
               'byWhom' : username}
    call(payload, '/executionflow/approve', 'POST')


def call_approve_and_forced_start(pk, username):
    payload = {'eventId': pk,
               'byWhom' : username}
    call(payload, '/executionflow/approve_and_forced_start', 'POST')


def call_get_next_in_maintenance_window(system):
    payload = {'systmId': system.id}
    resp = call(payload, '/utils/maintenancewindow/next', 'GET')
    return resp.text


def call(payload, url, verb):
    return call_rest(payload, url, verb)
