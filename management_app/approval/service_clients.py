from common.rest_utils import call_rest


def call_approve(pk, username, session):
    payload = {'eventId': pk,
               'byWhom' : username}
    call(payload, '/executionflow/approve', 'POST', username, session)


def call_approve_and_forced_start(pk, username, session):
    payload = {'eventId': pk,
               'byWhom' : username}
    call(payload, '/executionflow/approve_and_forced_start', 'POST', username, session)


def call_get_next_in_maintenance_window(system, username, session):
    payload = {'systmId': system.id}
    resp = call(payload, '/utils/maintenancewindow/next', 'GET', username, session)
    return resp.text


def call(payload, url, verb, username, session):
    resp = call_rest(payload, url, verb, username, session)
    return resp