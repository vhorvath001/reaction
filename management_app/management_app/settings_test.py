import sys
modname = "%s.settings" % ".".join(__name__.split('.')[:-1])
globals().update(vars(sys.modules[modname]))

# configuring logging
LOGGING = {}

# SECURITY WARNING: don't run with debug turned on in production!
DEBUG = False
# If you set DEBUG to False, you also need to properly set the ALLOWED_HOSTS setting.
ALLOWED_HOSTS = []
INTERNAL_IPS='127.0.0.1'


# Database
# https://docs.djangoproject.com/en/1.11/ref/settings/#databases
DATABASES = {}


# Endpoint URL of the reaction engine REST
REACTION_ENGINE_REST_URL = ''


# The list of the access groups
# The name of the group MUSTN'T contain comma (,) and don't use space in front of or at the end of the group name!!!
ACCESS_GROUPS = []


# set the timezone (e.g. Europe/London)
TIME_ZONE = ''


# The age of session cookies, in seconds.
SESSION_COOKIE_AGE = -1


# public/private key for authenticating the request that is sent to the Reaction Engine REST
REACTION_REST_AUTH_PUBLIC_KEY = ''
REACTION_REST_AUTH_PRIVATE_KEY = ''