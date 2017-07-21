from rest_framework.views import exception_handler
from rest_framework.response import Response
from rest_framework import status
import requests
from django.conf import settings # import the settings file
import logging
import uuid
from .models import Token
import json
from django.db import transaction


logger = logging.getLogger('root')

def custom_exception_handler(exception, context):
	# Call REST framework's default exception handler first,
	# to get the standard error response.
	response = exception_handler(exception, context)
	
	if response is not None:
		response.data['errorMessage'] = str(exception)
	else:
		response = Response({'errorMessage': str(exception)}, status=status.HTTP_400_BAD_REQUEST)
	return response


def call_rest(payload, url, verb, username, session):
	# TODO load balancing ???
	# TODO put the URL to config file
	url = settings.REACTION_ENGINE_REST_URL + url

	# logging the parameters
	if payload:
		logger.debug('Sending a {} request to {}, the payload is {}.'.format(verb, url, payload));
	else:
		logger.debug('Sending a {} request to {}.'.format(verb, url));

	# generating the token and save it
	uid = str(uuid.uuid4())
	with transaction.atomic():
		token = Token.objects.filter(endpoint = url, username = username)
		if token.exists():
			token[0].uid = uid
			token[0].session_key = session.session_key
			token[0].already_used = False
			token[0].save()
		else:
			Token.objects.create(uid = uid,
								 username = username,
								 already_used = False,
								 session_key = session.session_key
								  ,endpoint = url
								 )
	# calling the REST service
	reaction_token = username + ':' + uid
	header = {'ReactionToken': reaction_token, 'ReactionTokenUrl': url}
	if verb == 'POST':
		resp = requests.post(url, json=payload, timeout=30, headers=header)
	elif verb == 'GET':
		resp = requests.get(url, json=payload, timeout=30, headers=header)
	else:
		raise Exception('Unknown verb!')

	logger.debug('The response is {}'.format(resp))

	# raising the error if there is any
	try:
		resp.raise_for_status()
		return RestResponse(True, resp.text)
	except requests.exceptions.HTTPError as e:
		# e.response.text ->   '{"timestamp":1500475992303,"status":403,"error":"Forbidden","message":"CallbackAuthenticationFilter.badSignature: Reaction web GUI cannot be called!","path":"/reaction-engine-0.1/executionflow/start/manual"}'
		logger.error('HTTPError : {}'.format(str(e)))
		json_e = json.loads(e.response.text)
		return RestResponse(False, json_e['message'], error_code=resp.status_code)


class RestResponse:
	def __init__(self, successful, message, error_code=None):
		self.successful = successful
		self.message = message
		self.error_code = error_code