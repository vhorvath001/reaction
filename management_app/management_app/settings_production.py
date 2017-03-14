# https://code.djangoproject.com/wiki/SplitSettings
# http://stackoverflow.com/questions/10664244/django-how-to-manage-development-and-production-settings


import sys
modname = "%s.settings" % ".".join(__name__.split('.')[:-1])
globals().update(vars(sys.modules[modname]))


# SECURITY WARNING: don't run with debug turned on in production!
DEBUG = False
# If you set DEBUG to False, you also need to properly set the ALLOWED_HOSTS setting.
ALLOWED_HOSTS = ['????']


# Database
# https://docs.djangoproject.com/en/1.9/ref/settings/#databases
DATABASES = {
    # 'default': {
    #     'ENGINE': 'django.db.backends.sqlite3',
    #     'NAME': os.path.join(BASE_DIR, 'db.sqlite3'),
    # }
    'default': {
        'ENGINE': '????',
        'NAME': '????',
        'USER': '????',
        'PASSWORD': '????',
        'HOST': '????',
        'PORT': '????',
    }
}


# Endpoint URL of the reaction engine REST
REACTION_ENGINE_REST_URL = '????'