import sys
modname = "%s.settings" % ".".join(__name__.split('.')[:-1])
globals().update(vars(sys.modules[modname]))


# SECURITY WARNING: don't run with debug turned on in production!
DEBUG = True
# If you set DEBUG to False, you also need to properly set the ALLOWED_HOSTS setting.
ALLOWED_HOSTS = []
INTERNAL_IPS='127.0.0.1'

# Database
# https://docs.djangoproject.com/en/1.9/ref/settings/#databases
DATABASES = {
    # 'default': {
    #     'ENGINE': 'django.db.backends.sqlite3',
    #     'NAME': os.path.join(BASE_DIR, 'db.sqlite3'),
    # }
    'default': {
        'NAME': 'reactionstore',
        'ENGINE': 'django.db.backends.mysql',
        'USER': 'root',
        'PASSWORD': 'root',
        'HOST': '127.0.0.1',
        'PORT': '3306',
        'OPTIONS': {
            'autocommit': False,
         },
    }
}


# Endpoint URL of the reaction engine REST
#REACTION_ENGINE_REST_URL = 'http://10.20.213.149:8070/reaction-engine-0.1'
REACTION_ENGINE_REST_URL = 'http://10.20.100.49:8070/reaction-engine-0.1'


# The list of the access groups
# The name of the group MUSTN'T contain comma (,) and don't use space in front of or at the end of the group name!!!
ACCESS_GROUPS = [
    'Middleware',
    'DBA',
    'UNIX',
    'Microsoft Technologies',
]


# set the timezone (e.g. Europe/London)
TIME_ZONE = 'Europe/Budapest'


# The age of session cookies, in seconds.
SESSION_COOKIE_AGE = 10 * 60


# enable requests debugging
# import logging
# import http.client as http_client
# http_client.HTTPConnection.debuglevel = 1
# logging.basicConfig()
# logging.getLogger().setLevel(logging.DEBUG)
# requests_log = logging.getLogger("requests.packages.urllib3")
# requests_log.setLevel(logging.DEBUG)
# requests_log.propagate = True
