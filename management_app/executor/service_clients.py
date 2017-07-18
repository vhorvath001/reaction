from common.rest_utils import call_rest


def call_start_execution_flow(pk, reason, date, username, session):
    url = '/executionflow/start/manual'
    payload = {'executionFlowId': pk,
               'date': date,
               'reason': reason};

    resp = call_rest(payload, url, 'POST', username, session)

    return resp.text