"""
GI config for management_app project.

It exposes the WSGI callable as a module-level variable named ``application``.

For more information on this file, see
https://docs.djangoproject.com/en/1.9/howto/deployment/wsgi/
"""

import os, sys
import django
from django.core.handlers.wsgi import WSGIHandler

# Calculate the path based on the location of the WSGI script.
apache_configuration= os.path.dirname(__file__)
project = os.path.dirname(apache_configuration)
workspace = os.path.dirname(project)
sys.path.append(workspace)
sys.path.append(project)

class WSGIEnvironment(WSGIHandler):
    def __call__(self, environ, start_response):
        os.environ["reaction.environment"] = environ.get("reaction.environment", "")
        return super(WSGIEnvironment, self).__call__(environ, start_response)

folder=project.replace(workspace+'/','')
os.environ.setdefault("DJANGO_SETTINGS_MODULE", folder+".management-app.settings")

django.setup(set_prefix=False)
application = WSGIEnvironment()
