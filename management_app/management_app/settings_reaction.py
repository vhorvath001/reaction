import sys
modname = "%s.settings" % ".".join(__name__.split('.')[:-1])
globals().update(vars(sys.modules[modname]))


# SECURITY WARNING: don't run with debug turned on in production!
DEBUG = True
# enable requests debugging; turn it off in production
#import http.client as http_client
#http_client.HTTPConnection.debuglevel = 1


# If you set DEBUG to False, you also need to properly set the ALLOWED_HOSTS setting.
ALLOWED_HOSTS = ['*']
INTERNAL_IPS='127.0.0.1'


# Database
# https://docs.djangoproject.com/en/1.11/ref/settings/#databases
# !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
# !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
# !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
# when releasing it the commented out DATABASES definition has to be used !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
# DATABASES = {
#     'default': {
#         'NAME': 'reactionstore',
#         'ENGINE': 'django.db.backends.mysql',
#         'USER': 'reaction',
#         'PASSWORD': 'reaction',
#         'HOST': 'localhost',
#         'PORT': '3306',
#         'OPTIONS': {
#             'autocommit': False,
#         },
#     }
# }

DATABASES = {
    'default': {
        'NAME': 'reactionstore',
        'ENGINE': 'django.db.backends.mysql',
        'USER': 'reaction',
        'PASSWORD': 'reaction',
        'HOST': 'localhost',
        'PORT': '3306',
        'OPTIONS': {
            'autocommit': False,
        },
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
            'level' : 'INFO',
            'class' : 'logging.handlers.RotatingFileHandler',
            'filename' : 'reaction_debug.log',
            'maxBytes': 1024*1024*10, # 10 MB
            'backupCount': 10,
            'formatter': 'standard'
        },
        'console' : {
            'level' : 'INFO',
            'class' : 'logging.StreamHandler',
            'formatter': 'standard'
        }
    },
    'loggers' : {
        'root' : {
            'handlers' : ['file', 'console'],
            'level' : 'INFO',
            'propagate' : True
        }
    }
}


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
REACTION_ENGINE_REST_URL = 'http://localhost:8080/reaction-engine'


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
SESSION_COOKIE_AGE = 20 * 60


# public/private key for authenticating the request that is sent to the Reaction Engine REST
REACTION_REST_AUTH_PUBLIC_KEY = 'reaction-management-web-app'
REACTION_REST_AUTH_PRIVATE_KEY = 'e5574bf1-13c5-476a-b1d3-500bc640564d'