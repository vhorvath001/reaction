from django import template
import urllib
from django.utils.safestring import mark_safe

register = template.Library()

# it is for keeping the
@register.simple_tag(takes_context=True)
def url_replace(context, **kwargs):
    # storing a copy of the request parameters
    query = context['request'].GET.copy()
    # the the 'order' is in the kwargs (table header was clicked on) then check the URL parameters (that basically belong to the previous clicking) anf decide if the ASC or DESC
    field = None
    if 'order' in kwargs:
        field = kwargs['order']
        if 'order' in query.keys():
            if query['order'].startswith('-') and query['order'].lstrip('-') == field:
                None
            elif query['order'].lstrip('-') == field:
                field = "-" + field
            else:
                None
    # update all the incoming parameter with the GET parameters (so keep the URL GET parameters!)
    query.update(kwargs)
    # update the order if it has value
    if field != None:
        query['order'] = field
    return urllib.parse.urlencode(query, True)


@register.filter()
def nbsp(value):
    return mark_safe("&nbsp;".join(value.split(' ')))


@register.simple_tag(takes_context=True)
def table_header_sort_icon(context, header):
    if context.request.GET.get('order') == header:
        return '<span class="glyphicon glyphicon-triangle-bottom"></span>'
    elif context.request.GET.get('order') == '-'+header:
        return '<span class="glyphicon glyphicon-triangle-top"></span>'
    else:
        return ''


@register.simple_tag()
def dashboard_dateperiod_combobox(id, on_change_func):
    return '<label style="padding-right: 5px;">Incidents started:</label>' + \
           '<select id="' + id + '" class="form-control-static" onchange="' + on_change_func + '">' + \
           '<option value="STARTED_LAST_10MINS">In the last 10 mins</option>' + \
           '<option value="STARTED_LAST_30MINS">In the last 30 mins</option>' + \
           '<option value="STARTED_LAST_1HOUR">In the last 1 hr</option>' + \
           '<option value="STARTED_LAST_4HOURS">In the last 4 hrs</option>' + \
           '<option value="STARTED_TODAY">Today</option>' + \
           '<option value="STARTED_YESTERDAY">Yesterday</option>' + \
           '<option value="STARTED_THIS_WEEK">This week</option>' + \
           '<option value="STARTED_LAST_WEEK">Last week</option>' + \
           '<option value="STARTED_THIS_MONTH">This month</option>' + \
           '<option value="STARTED_LAST_MONTH">Last month</option>' + \
           '<option value="STARTED_THIS_YEAR">This year</option>' + \
           '</select>'


@register.simple_tag(takes_context=True)
def systm_set_in_parent(context, map):
    # if context.request.GET.get('set_in_parent') and context.request.GET.get('set_in_parent').get(field):
    #     data = context.request.GET.get('set_in_parent').get(field)
    #     return '<p>It is already set in ' + data.parent + ' parent! The value to be set is ' + data.value + '.</p>'
    # else:
    #     return ''
    if map:
        return '<p>It is already set in the parent system <b>' + map['parent'] + '</b>! The value to be set is <b>' + map['value'].name + '</b>.</p>'
    else:
        return ''


# See: https://push.cx/2007/django-template-tag-for-dictionary-access
@register.filter
def hash(h, key):
    return h[key]


# displaying the system and flow squares on panel 2 & 3 of dashboard
@register.inclusion_tag('tags/dashboard_square.html')
def dashboard_square(dashboard_square_id, background_color, resource_name):
    return {'dashboard_square_id': dashboard_square_id,
            'background_color': background_color,
            'resource_name': resource_name}