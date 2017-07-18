import logging
from rest_framework import status
from rest_framework.decorators import api_view
from rest_framework.response import Response
from django.contrib.sessions.models import Session

logger = logging.getLogger('root')


@api_view(['GET'])
def check_token(request, token):
    logger.debug('Checking the token if it is valid - token={};  request={}'.format(token, request))

    sessionss = Session.objects.all()
    logger.info('session count: {}'.format(sessionss.count()))
    for s in sessionss:
        logger.info('session decoded : {}'.format(s.get_decoded()))

    # check the incoming token
    token_parts = token.split(":")
    if len(token_parts) != 2 or (not token_parts[0]) or (not token_parts[1]):
        response = Response('The incoming token is invalid!', status=status.HTTP_406_NOT_ACCEPTABLE)
    else:
        username = token_parts[0]
        uid = token_parts[1]
        logger.debug('In the incoming token: username={};  uid={}'.format(username, uid))
        # check the token in session
        if 'user_token_for_rest' in request.session :
            session_token = request.session['user_token_for_rest']
            session_token_parts = session_token.split(':', 2)
            session_username = session_token_parts[0]
            session_is_used = session_token_parts[1]
            session_uid = session_token_parts[2]
            logger.debug('in the session token: username={};  uid={};  already_used={}'.format(session_username, session_uid, session_is_used))
            # due to a timeout it is possible that the same request is fired again by a switch or router (session_is_used='Y')
            if session_is_used == 'Y':
                logger.debug('The incoming token is already used! possible causes: a) timeout (please try to execute the operation again)  b) somebody has tried to reuse the token...? (possible security issue!)')
                response = Response('The incoming token is already used! possible causes: a) timeout (please try to execute the operation again)  b) somebody has tried to reuse the token...? (possible security issue!)', status=status.HTTP_403_FORBIDDEN)
            else:
                # check if the user_token belong to the user being in token
                if username == session_username and uid == session_uid:
                    # marking that the token is used already
                    request.session['user_token_for_rest'] = username + ':Y:' + uid
                    response = Response('true', status=status.HTTP_200_OK)
                else:
                    logger.debug('Invalid token arrived!')
                    response = Response('Invalid token arrived!', status=status.HTTP_401_UNAUTHORIZED)
        else:
            logger.debug('The token does not exist in Reaction web GUI!')
            response = Response('The token does not exist in Reaction web GUI!', status=status.HTTP_401_UNAUTHORIZED)

    return response
