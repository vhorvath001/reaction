from common.rest_utils import call_rest


def call_check_pattern(pk, log_entry, username, session):
    url = '/utils/logheaderpattern/check'
    payload = {'systemId': pk, 'logEntry': log_entry}

    resp = call_rest(payload, url, 'GET', username, session)

    return resp.content