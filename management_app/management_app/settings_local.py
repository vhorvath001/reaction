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
ACCESS_GROUPS = {
    'Middleware': 'Middleware',
    'DBA': 'DBA',
    'UNIX': 'UNIX',
    'Microsoft Technologies': 'Microsoft Technologies'
}


# The user and access group assignment list
USER_ACCESS_GROUP_ASSIGNMENT = {
    'viktor.horvath': ['Middleware'],
    'steve.megson': ['DBA'],
    'daniel.sumner': ['DBA', 'Middleware']
}