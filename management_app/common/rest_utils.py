from inspect import signature

from rest_framework.views import exception_handler
from rest_framework.response import Response
from rest_framework import status
import requests
from django.conf import settings # import the settings file
import logging
import json
import uuid
import hashlib
import hmac
import base64
from datetime import datetime
from django.utils.http import http_date
import urllib
from requests import Request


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


def call_rest(payload, url, verb):
	# TODO load balancing ???
	# TODO put the URL to config file
	url = settings.REACTION_ENGINE_REST_URL + url

	# building the HMAC token
	nonce = str(uuid.uuid4())
	api_key = settings.REACTION_REST_AUTH_PUBLIC_KEY
	api_secret = settings.REACTION_REST_AUTH_PRIVATE_KEY
	date = http_date()
	signature = build_signature(verb, url, api_key, nonce, date, api_secret, payload)
	token = 'HmacSHA512' + ' ' + api_key + ':' + nonce + ':' + signature

	# calling the REST service
	header = {'Authorization': token, 'Date': date}
	if payload:
		logger.debug('Sending a {} request to {},\nthe payload is {}\nthe header is {}'.format(verb, url, payload, header))
	else:
		logger.debug('Sending a {} request to {}\nthe header is {}'.format(verb, url, header))

	try:
		if verb == 'POST':
			resp = requests.post(url, json=payload, timeout=30, headers=header)
		elif verb == 'GET':
			resp = requests.get(url, json=payload, timeout=30, headers=header)
		else:
			raise Exception('Unknown verb!')
		logger.debug('The response is {}'.format(resp))
		# raising the error if there is any
		resp.raise_for_status()
		return RestResponse(True, resp.text)
	except requests.exceptions.HTTPError as e:
		# e.response.text ->   '{"timestamp":1500475992303,"status":403,"error":"Forbidden","message":"CallbackAuthenticationFilter.badSignature: Reaction web GUI cannot be called!","path":"/reaction-engine-0.1/executionflow/start/manual"}'
		logger.error('HTTPError : {}'.format(str(e)))
		try:
			json_e = json.loads(e.response.text)
			error_message = json_e['message']
		except Exception as ex:
			error_message = e.response.text
		return RestResponse(False, error_message, error_code=resp.status_code)
	except Exception as ex:
		# e.response.text ->   '{"timestamp":1500475992303,"status":403,"error":"Forbidden","message":"CallbackAuthenticationFilter.badSignature: Reaction web GUI cannot be called!","path":"/reaction-engine-0.1/executionflow/start/manual"}'
		logger.error('Exception : {}'.format(str(ex)))
		error_message = ex.message if hasattr(ex, 'message') else str(ex)
		return RestResponse(False, error_message, error_code=500)


def build_signature(http_verb, url, api_key, nonce, date, api_secret, payload):
	d_e_l_i_m_i_t_e_r = b'\n'

	digester = hmac.new(api_secret.encode('utf-8'), digestmod = hashlib.sha512)

	digester.update(http_verb.encode('utf-8'))
	logger.debug('----------------------verb:' + ", ".join("{}".format(ord(c)) for c in http_verb))
	digester.update(d_e_l_i_m_i_t_e_r)

	req = Request(http_verb, url)
	prepped = req.prepare()
	digester.update(prepped.url.encode('utf-8'))
	logger.debug('----------------------url:' + ", ".join("{}".format(ord(c)) for c in prepped.url))
	logger.debug('----------------------url:' + prepped.url)
	digester.update(d_e_l_i_m_i_t_e_r)

	digester.update('application/json'.encode('utf-8'))
	digester.update(d_e_l_i_m_i_t_e_r)

	digester.update(api_key.encode('utf-8'))
	logger.debug('----------------------api_key:' + ", ".join("{}".format(ord(c)) for c in api_key))
	digester.update(d_e_l_i_m_i_t_e_r)

	digester.update(nonce.encode('utf-8'))
	logger.debug('----------------------nonce:' + ", ".join("{}".format(ord(c)) for c in nonce))
	digester.update(d_e_l_i_m_i_t_e_r)

	digester.update(date.encode('utf-8'))
	logger.debug('----------------------date:' + ", ".join("{}".format(ord(c)) for c in date))
	digester.update(d_e_l_i_m_i_t_e_r)

	if payload:
		json_text = json.dumps(payload)
		digester.update(json_text.encode('utf-8'))
		logger.debug('----------------------payload:' + ", ".join("{}".format(ord(c)) for c in json_text))
		digester.update(d_e_l_i_m_i_t_e_r);

	signature1 = digester.digest()
	signature2 = base64.b64encode(signature1)
	return str(signature2, 'UTF-8')


class RestResponse:
	def __init__(self, successful, message, error_code=None):
		self.successful = successful
		self.message = message
		self.error_code = error_code