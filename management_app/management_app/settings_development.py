import sys
modname = "%s.settings" % ".".join(__name__.split('.')[:-1])
globals().update(vars(sys.modules[modname]))


# SECURITY WARNING: don't run with debug turned on in production!
DEBUG = False
# If you set DEBUG to False, you also need to properly set the ALLOWED_HOSTS setting.
ALLOWED_HOSTS = []
INTERNAL_IPS='127.0.0.1'


# Database
# https://docs.djangoproject.com/en/1.11/ref/settings/#databases
DATABASES = {}


# configuring logging
LOGGING = {}


# Mail settings
# It is used by the default Django user administration to send the 'forgotten-password' mail
EMAIL_HOST = ''
EMAIL_HOST_USER = ''
EMAIL_HOST_PASSWORD = ''
EMAIL_PORT = -1
EMAIL_USE_TLS = False
DEFAULT_FROM_EMAIL = 'Reaction-admin@NOREPLY'
SERVER_EMAIL = 'Reaction-admin@NOREPLY'


# Endpoint URL of the reaction engine REST
REACTION_ENGINE_REST_URL = ''


# The list of the access groups
# The name of the group MUSTN'T contain comma (,) and don't use space in front of or at the end of the group name!!!
ACCESS_GROUPS = []


# set the timezone (e.g. Europe/London)
TIME_ZONE = ''


# The age of session cookies, in seconds.
SESSION_COOKIE_AGE = 20 * 60


# public/private key for authenticating the request that is sent to the Reaction Engine REST
REACTION_REST_AUTH_PUBLIC_KEY = ''
REACTION_REST_AUTH_PRIVATE_KEY = ''