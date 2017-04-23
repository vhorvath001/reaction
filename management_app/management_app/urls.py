"""management_app URL Configuration

The `urlpatterns` list routes URLs to views. For more information please see:
    https://docs.djangoproject.com/en/1.9/topics/http/urls/
Examples:
Function views
    1. Add an import:  from my_app import views
    2. Add a URL to urlpatterns:  url(r'^$', views.home, name='home')
Class-based views
    1. Add an import:  from other_app.views import Home
    2. Add a URL to urlpatterns:  url(r'^$', Home.as_view(), name='home')
Including another URLconf
    1. Import the include() function: from django.conf.urls import url, include
    2. Add a URL to urlpatterns:  url(r'^blog/', include('blog.urls'))
"""
from django.conf.urls import include, url
from django.contrib import admin
from django.conf.urls import handler500

# for custom error handling
handler500 = 'common.view_utils.custom_500'

urlpatterns = [
    url(r'^reaction/',      include('admin_system.urls')),
    url(r'^reaction/',      include('admin_errordetector.urls')),
    url(r'^reaction/',      include('admin_execution_flow.urls')),
    url(r'^reaction/',      include('monitoring.urls')),
    url(r'^reaction/',      include('scheduler.urls')),
    url(r'^reaction/',      include('executor.urls')),
    url(r'^reaction/',      include('approval.urls')),

    url(r'^admin/',         admin.site.urls),

    url(r'^api-auth/',      include('rest_framework.urls', namespace='rest_framework')),
]
