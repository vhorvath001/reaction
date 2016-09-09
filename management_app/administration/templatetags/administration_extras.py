from django import template
register = template.Library()

@register.inclusion_tag('administration/systm_children.html')
def systm_children_tag(systm):
    children = systm.children.all()
    return {'children': children}
