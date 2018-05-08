from django.conf.urls import url
from django.views.generic import TemplateView
from . import views

urlpatterns = [
    url(r'^dashboard$',                 views.index,                  name = 'dashboard'),

    # for REST service
    url(r'^dashboard/initialData$',     views.load_initial_data,      name = 'dashboard_initial_data'),
    url(r'^dashboard/p1$',              views.feed_p1,                name = 'dashboard_p1'),
    url(r'^dashboard/dateperiod$',      views.save_dateperiod,        name = 'dashboard_dateperiod'),
]