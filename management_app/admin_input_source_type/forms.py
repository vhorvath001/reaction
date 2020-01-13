from django import forms
import json
from .models import InputSourceType
from common.utils import split_and_strip
from django.db.models import Q
from django.shortcuts import get_object_or_404


class InputSourceTypeForm(forms.ModelForm):
    error_css_class = 'model_form_error'

    transformation_code = forms.CharField(widget=forms.Textarea(attrs={"rows": 6}), required=True)

    class Meta:
        model = InputSourceType
        fields = ['name', 'code', 'transformation_code']

    def __init__(self, *args, **kwargs):
        super(InputSourceTypeForm, self).__init__(*args, **kwargs)
        self.data = self.data.copy()  # IMPORTANT, self.data is immutable
        self.fields['name'].widget.attrs['class'] = 'form-control'
        self.fields['code'].widget.attrs['class'] = 'form-control'
        self.fields['transformation_code'].widget.attrs['class'] = 'form-control model_form_error'
