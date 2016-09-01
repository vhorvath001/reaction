# from django import forms
# from django.db.models import Q
# from administration.models import Systm
#
#
# class SystmForm(forms.ModelForm):
#     class Meta:
#         model = Systm
#         fields = ['name', 'host', 'log_path', 'log_header_pattern', 'description', 'type', 'log_level',
#                   'maintenance_window', 'parent']
#
#     parent = forms.ModelChoiceField(queryset = Systm.objects.filter(Q(type = 'APPLICATION') | Q(type = 'GROUP')))
