from django import forms
from .models import InputSourceType


class InputSourceTypeForm(forms.ModelForm):
    error_css_class = 'model_form_error'
    name = forms.CharField(max_length=120)
    code = forms.CharField(max_length=120)
    namespaces = forms.CharField(widget=forms.Textarea(attrs={"rows": 3}), required=False)

    class Meta:
        model = InputSourceType
        fields = ['name', 'code', 'data_type', 'path_to_error_message', 'namespaces', 'path_to_identifiers']

    def __init__(self, *args, **kwargs):
        super(InputSourceTypeForm, self).__init__(*args, **kwargs)
        self.data = self.data.copy()  # IMPORTANT, self.data is immutable
        self.fields['name'].widget.attrs['class'] = 'form-control'
        self.fields['code'].widget.attrs['class'] = 'form-control'
        self.fields['data_type'].widget.attrs['class'] = 'form-control'
        self.fields['namespaces'].widget.attrs['class'] = 'form-control'
        self.fields['namespaces'].widget.attrs['style'] = 'resize: vertical'
        self.fields['path_to_error_message'].widget.attrs['class'] = 'form-control'
