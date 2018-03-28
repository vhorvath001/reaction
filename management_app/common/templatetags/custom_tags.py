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


# See: https://push.cx/2007/django-template-tag-for-dictionary-access
@register.filter
def hash(h, key):
    return h[key]