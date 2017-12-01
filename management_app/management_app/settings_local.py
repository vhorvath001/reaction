import sys
modname = "%s.settings" % ".".join(__name__.split('.')[:-1])
globals().update(vars(sys.modules[modname]))

# enable requests debugging
import http.client as http_client
http_client.HTTPConnection.debuglevel = 1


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

# SECURITY WARNING: don't run with debug turned on in production!
DEBUG = True
# If you set DEBUG to False, you also need to properly set the ALLOWED_HOSTS setting.
ALLOWED_HOSTS = []
INTERNAL_IPS='127.0.0.1'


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


# Endpoint URL of the reaction engine REST
# Tomcat
# REACTION_ENGINE_REST_URL = 'http://localhost:8070/reaction-engine-tomcat-1.0'
# Wildfly
#REACTION_ENGINE_REST_URL = 'http://localhost:8080/reaction-engine-wildfly'
# Weblogic
REACTION_ENGINE_REST_URL = 'http://10.20.213.149:7003/reaction-engine'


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
SESSION_COOKIE_AGE = 60 * 60


# public/private key for authenticating the request that is sent to the Reaction Engine REST
REACTION_REST_AUTH_PUBLIC_KEY = 'reaction-management-web-app'
REACTION_REST_AUTH_PRIVATE_KEY = 'e5574bf1-13c5-476a-b1d3-500bc640564d'