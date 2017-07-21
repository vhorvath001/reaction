# https://code.djangoproject.com/wiki/SplitSettings
# http://stackoverflow.com/questions/10664244/django-how-to-manage-development-and-production-settings


import sys
modname = "%s.settings" % ".".join(__name__.split('.')[:-1])
globals().update(vars(sys.modules[modname]))


# SECURITY WARNING: don't run with debug turned on in production!
# !!!!!!!!!!!!!!!!!!!!!!!! With debug turned off Django won't handle static files for you any more - your production web server (Apache or something) should take care of that. !!!!!!!!!!!!!!!!!!!!!!!!
#             If you still need to server static locally (e.g. for testing without debug) you can run devserver in insecure mode:   manage.py runserver --insecure
DEBUG = False
# If you set DEBUG to False, you also need to properly set the ALLOWED_HOSTS setting.
ALLOWED_HOSTS = ['localhost', '127.0.0.1']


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
        'USER': 'reaction',
        'PASSWORD': 'reaction',
        'HOST': 'localhost',
        'PORT': '3306',
        'OPTIONS': {
            'autocommit': False,
         },
    }
}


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
SESSION_COOKIE_AGE = 10 * 60