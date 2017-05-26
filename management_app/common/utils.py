# #####################################################################
#                   defining global functions
# #####################################################################
def split_and_strip(s):
    if s is not None:
        return [x.strip() for x in s.split(',')]
    else:
        return s