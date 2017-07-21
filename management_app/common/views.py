import logging
from rest_framework import status
from rest_framework.decorators import api_view
from rest_framework.response import Response
from .models import Token
from django.contrib.sessions.models import Session
import datetime

logger = logging.getLogger('root')


@api_view(['POST'])
def check_token(request):
    logger.debug('Checking the token if it is valid - request={}'.format(request.data))
    # check the incoming token
    token = request.data.get('ReactionToken')
    url = request.data.get('ReactionTokenUrl')
    if url:
        token_parts = token.split(':')
        if len(token_parts) != 2 or (not token_parts[0]) or (not token_parts[1]):
            response = Response('The incoming token is invalid!', status=status.HTTP_406_NOT_ACCEPTABLE)
        else:
            username = token_parts[0]
            uid = token_parts[1]
            logger.debug('In the incoming token: username={};  uid={}'.format(username, uid))
            # check the token in Token table
            ts = Token.objects.filter(uid = uid,
                                     username = username,
                                     endpoint = url)
            if ts.exists():
                t = ts[0]
                logger.debug('in the session token: username={};  uid={};  already_used={}'.format(t.username, t.uid, t.already_used))
                # due to a timeout it is possible that the same request is fired again by a switch or router (already_used='Y')
                if t.already_used == 'Y':
                    logger.debug('The incoming token is already used! possible causes: a) timeout (please try to execute the operation again)  b) somebody has tried to reuse the token...? (possible security issue!)')
                    response = Response('The incoming token is already used! possible causes: a) timeout (please try to execute the operation again)  b) somebody has tried to reuse the token...? (possible security issue!)', status=status.HTTP_403_FORBIDDEN)
                else:
                    # the session key has to be checked (if the session key exists and not expired yet)
                    session = Session.objects.filter(session_key = t.session_key, expire_date__gte = datetime.datetime.now())
                    if session.exists():
                        # marking that the token is used already
                        t.already_used = True
                        t.save()
                        response = Response('true', status=status.HTTP_200_OK)
                    else:
                        logger.debug('The session of the user has already expired!')
                        response = Response('The session of the user has already expired!',
                                            status=status.HTTP_401_UNAUTHORIZED)
            else:
                logger.debug('The token does not exist in Reaction web GUI!')
                response = Response('The token does not exist in Reaction web GUI!', status=status.HTTP_401_UNAUTHORIZED)
    else:
        logger.debug('The token URL does not exist in Reaction web GUI!')
        response = Response('The token URL does not exist in Reaction web GUI!', status=status.HTTP_401_UNAUTHORIZED)

    return response
