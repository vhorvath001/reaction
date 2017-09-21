from django import forms
import json
from .models import Systm
from common.utils import split_and_strip
from django.db.models import Q


class SystemForm(forms.ModelForm):
    error_css_class = 'model_form_error'

    maintenance_window = forms.CharField(widget=forms.Textarea, required=False)
    parent = forms.ModelChoiceField(queryset=Systm.objects.filter(Q(type='APPLICATION') | Q(type='GROUP')).order_by('name'), required=False)

    class Meta:
        model = Systm
        fields = ['name', 'host', 'log_path', 'log_header_pattern', 'log_header_pattern_enabled', 'description', 'type', 'log_level', 'maintenance_window', 'parent']

    def __init__(self, *args, **kwargs):
        super(SystemForm, self).__init__(*args, **kwargs)
        self.data = self.data.copy()  # IMPORTANT, self.data is immutable
        self.fields['parent'].widget.attrs['class'] = 'form-control'
        self.fields['parent'].label_from_instance = self.label_from_instance
        self.fields['name'].widget.attrs['class'] = 'form-control'
        self.fields['host'].widget.attrs['class'] = 'form-control'
        self.fields['log_path'].widget.attrs['class'] = 'form-control'
        self.fields['log_header_pattern'].widget.attrs['class'] = 'form-control model_form_error'
        self.fields['description'].widget.attrs['class'] = 'form-control'
        self.fields['description'].widget.attrs['style'] = 'height: 100px;'
        self.fields['type'].widget.attrs['class'] = 'form-control'
        self.fields['log_level'].widget.attrs['class'] = 'form-control'
        self.fields['maintenance_window'].widget.attrs['class'] = 'form-control'
        self.fields['maintenance_window'].widget.attrs['style'] = 'height: 100px;'

    def clean_maintenance_window(self):
        maintenance_window = {}
        if len(self.data.get('maint_w_monday')) > 0:
            maintenance_window['Mon'] = split_and_strip(self.data.get('maint_w_monday'))
        if len(self.data.get('maint_w_tuesday')) > 0:
            maintenance_window['Tue'] = split_and_strip(self.data.get('maint_w_tuesday'))
        if len(self.data.get('maint_w_wednesday')) > 0:
            maintenance_window['Wed'] = split_and_strip(self.data.get('maint_w_wednesday'))
        if len(self.data.get('maint_w_thursday')) > 0:
            maintenance_window['Thu'] = split_and_strip(self.data.get('maint_w_thursday'))
        if len(self.data.get('maint_w_friday')) > 0:
            maintenance_window['Fri'] = split_and_strip(self.data.get('maint_w_friday'))
        if len(self.data.get('maint_w_saturday')) > 0:
            maintenance_window['Sat'] = split_and_strip(self.data.get('maint_w_saturday'))
        if len(self.data.get('maint_w_sunday')) > 0:
            maintenance_window['Sun'] = split_and_strip(self.data.get('maint_w_sunday'))
        return json.dumps(maintenance_window)

    def clean(self):
        cleaned_data = super(SystemForm, self).clean()
        log_header_pattern_enabled = cleaned_data.get('log_header_pattern_enabled')
        log_header_pattern = cleaned_data.get('log_header_pattern')
        if log_header_pattern_enabled and not log_header_pattern:
            error_msg = 'The log header pattern cannot be empty if the ''Enabled'' is on!'
            self.add_error('log_header_pattern', error_msg)

    @staticmethod
    def label_from_instance(obj):
        return "{} [{}]".format(obj.name, obj.type)