from rest_framework.views import exception_handler
from rest_framework.response import Response
from rest_framework import status
import requests
from django.conf import settings # import the settings file
import logging
import uuid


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

	# generating the token and add it to the session
	uid = str(uuid.uuid4())
	token = username + ':' + uid
	session['user_token_for_rest'] = username + ':N:' + uid

	# calling the REST service
	if verb == 'POST':
		resp = requests.post(url, json=payload, timeout=30, headers={'ReactionToken': token})
	elif verb == 'GET':
		resp = requests.get(url, json=payload, timeout=30, headers={'ReactionToken': token})
	else:
		raise Exception('Unknown verb!')

	logger.debug('The response is {}'.format(resp))

	# raising the error if there is any
	# TODO error handling:http://docs.python-requests.org/en/master/user/quickstart/#errors-and-exceptions
	#resp.raise_for_status()
	try:
		resp.raise_for_status()
		return RestResponse(True, body = resp)
	except requests.exceptions.HTTPError as e:
		return "Error: " + str(e)


class RestResponse:
	def __init__(self, successful, body=None, error_message=None, error_code=None):
		self.successful = successful
		self.body = body
		self.error_message = error_message
		self.error_code = error_code