from django.db.models import Q
from functools import reduce
from operator import or_

# #####################################################################
#                   defining util functions
# #####################################################################
def split_and_strip(s):
    if s is not None:
        return [x.strip() for x in s.split(',')]
    else:
        return s


def build_filter_access_groups(access_groups, for_event, prefix):
    if access_groups is None:
        return []
    argument_list = []
    for access_group in split_and_strip(access_groups):
        argument_list.append(Q(**{prefix+'access_group__startswith': access_group + ','}))
        argument_list.append(Q(**{prefix+'access_group__contains': ',' + access_group + ','}))
        argument_list.append(Q(**{prefix+'access_group__endswith': ',' + access_group}))
        argument_list.append(Q(**{prefix+'access_group__exact': access_group}))
        argument_list.append(Q(**{prefix+'access_group__isnull': True}))
    return reduce(or_, argument_list)
