import sys
modname = "%s.settings" % ".".join(__name__.split('.')[:-1])
globals().update(vars(sys.modules[modname]))


DEBUG = False
# If you set DEBUG to False, you also need to properly set the ALLOWED_HOSTS setting.
ALLOWED_HOSTS = ['localhost', '127.0.0.1']


# Database
# https://docs.djangoproject.com/en/1.11/ref/settings/#databases
DATABASES = {
    'default': {
        'NAME': 'xe',
        'ENGINE': 'django.db.backends.oracle',
        'USER': 'reaction',
        'PASSWORD': 'reaction',
        'HOST': '127.0.0.1',
        'PORT': '1521',
    }
}


# configuring logging
LOGGING = {
    'version' : 1,
    'disable_existing_loggers' : False,
    'formatters' : {
        'standard' : {
            'format': '%(asctime)s [%(levelname)s] %(pathname)s/%(name)s.%(funcName)s:%(lineno)s --- %(message)s'
        }
    },
    'handlers' : {
        'file' : {
            'level' : 'DEBUG',
            'class' : 'logging.handlers.RotatingFileHandler',
            'filename' : 'reaction_debug.log',
            'maxBytes': 1024*1024*10, # 10 MB
            'backupCount': 10,
            'formatter': 'standard'
        },
        'console' : {
            'level' : 'DEBUG',
            'class' : 'logging.StreamHandler',
            'formatter': 'standard'
        }
    },
    'loggers' : {
        'root' : {
            'handlers' : ['file', 'console'],
            'level' : 'DEBUG',
            'propagate' : True
        }
    }
}


# Mail settings
# It is used by the default Django user administration to send the 'forgotten-password' mail
EMAIL_HOST = 'smtp-dev.adnovum.ch'
EMAIL_HOST_USER = ''
EMAIL_HOST_PASSWORD = ''
EMAIL_PORT = 25
EMAIL_USE_TLS = False
DEFAULT_FROM_EMAIL = 'Reaction-admin@NOREPLY'
SERVER_EMAIL = 'Reaction-admin@NOREPLY'


# Endpoint URL of the reaction engine REST
REACTION_ENGINE_REST_URL = 'http://localhost:8070/reaction-engine-0.1'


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
SESSION_COOKIE_AGE = 15 * 60


# public/private key for authenticating the request that is sent to the Reaction Engine REST
REACTION_REST_AUTH_PUBLIC_KEY = 'reaction-management-web-app'
REACTION_REST_AUTH_PRIVATE_KEY = 'e5574bf1-13c5-476a-b1d3-500bc640564d'