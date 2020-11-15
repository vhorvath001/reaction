from django import forms
from .models import InputSourceType
import base64
import re
import hashlib
import hmac


class InputSourceTypeForm(forms.ModelForm):
    error_css_class = 'model_form_error'
    name = forms.CharField(max_length=120)
    code = forms.CharField(max_length=120)
    namespaces = forms.CharField(widget=forms.Textarea(attrs={"rows": 3}), required=False)
    authentication_type = forms.ChoiceField(choices=InputSourceType.AUTHENTICATION_TYPE, widget=forms.RadioSelect)

    class Meta:
        model = InputSourceType
        fields = ['name', 'code', 'data_type', 'path_to_error_message', 'namespaces', 'path_to_identifiers',
                  'enforce_ssl', 'authentication_type', 'user', 'secret']

    def __init__(self, *args, **kwargs):
        super(InputSourceTypeForm, self).__init__(*args, **kwargs)
        self.data = self.data.copy()  # IMPORTANT, self.data is immutable
        self.fields['name'].widget.attrs['class'] = 'form-control'
        self.fields['code'].widget.attrs['class'] = 'form-control'
        self.fields['data_type'].widget.attrs['class'] = 'form-control'
        self.fields['namespaces'].widget.attrs['class'] = 'form-control'
        self.fields['namespaces'].widget.attrs['style'] = 'resize: vertical'
        self.fields['path_to_error_message'].widget.attrs['class'] = 'form-control'

    def clean(self):
        cleaned_data = super(InputSourceTypeForm, self).clean()
        field = 'authentication_type'
        if cleaned_data.get(field) == 'SECRET' and not cleaned_data['secret'] and not self.initial['secret']:
            self.add_error(field, 'The authentication type is SECRET but no secret value is set!')
        elif cleaned_data.get(field) == 'BASIC_AUTH':
            if not cleaned_data['secret'] and not self.initial['secret']:
                self.add_error(field, 'The authentication type is BASIC_AUTH but the secret value is not set!')
            if not cleaned_data['user'] and not self.initial['user']:
                self.add_error(field, 'The authentication type is BASIC_AUTH but the user value is not set!')
        # the user can contain only [a-zA-Z0-9\_]
        if cleaned_data['user'] and not re.compile('^[a-zA-Z0-9_]+$').match(cleaned_data['user']):
            self.add_error(field, 'The user name can contain only a-z, A-Z, 0-9 and _ characters!')
        # when not saving a new user/secret then these 2 will be None but I want to keep the previously stored values
        if cleaned_data['secret']:
            digester = hmac.new('ricflairwcw'.encode('utf-8'), digestmod=hashlib.sha512)
            digester.update(cleaned_data['secret'].encode('utf-8'))
            cleaned_data['secret'] = str(base64.b64encode(digester.digest()), 'UTF-8')
        if cleaned_data.get(field) == 'BASIC_AUTH' and (not cleaned_data['user'] or not cleaned_data['secret']):
            cleaned_data['user'] = self.initial['user']
            cleaned_data['secret'] = self.initial['secret']
        if cleaned_data.get(field) == 'SECRET':
            cleaned_data['user'] = None
            if not cleaned_data['secret']:
                cleaned_data['secret'] = self.initial['secret']
        if cleaned_data.get(field) == 'NONE':
            cleaned_data['user'] = None
            cleaned_data['secret'] = None
