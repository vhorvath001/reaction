from django import forms

from .models import ExecutionFlow


class ExecutionFlowForm(forms.ModelForm):
    error_mail_sending_recipients = forms.CharField(required=False, widget=forms.Textarea(attrs={'rows': 3}) )
    start_mail_sending_recipients = forms.CharField(required=False, widget=forms.Textarea(attrs={'rows': 3}))

    class Meta:
        model = ExecutionFlow
        fields = ['name', 'time_between_exec', 'multiple_events_cnt', 'multiple_events_timefr', 'confirmation_needed', 'execution_time', 'access_group', 'error_mail_sending_active', 'error_mail_sending_recipients', 'start_mail_sending_active', 'start_mail_sending_recipients']

    def __init__(self, *args, **kwargs):
        super(ExecutionFlowForm, self).__init__(*args, **kwargs)
        self.fields['name'].widget.attrs['class'] = 'form-control'
        self.fields['time_between_exec'].widget.attrs['class'] = 'form-control'
        self.fields['time_between_exec'].widget.attrs['style'] = 'width: 150px;'
        self.fields['multiple_events_cnt'].widget.attrs['class'] = 'form-control'
        self.fields['multiple_events_cnt'].widget.attrs['style'] = 'width: 150px;'
        self.fields['multiple_events_timefr'].widget.attrs['class'] = 'form-control'
        self.fields['multiple_events_timefr'].widget.attrs['style'] = 'width: 150px;'
        self.fields['confirmation_needed'].widget.attrs['class'] = 'form-control'
        self.fields['confirmation_needed'].widget.attrs['style'] = 'width: 50px;'
        self.fields['execution_time'].widget.attrs['class'] = 'form-control'
        self.fields['execution_time'].widget.attrs['style'] = 'width: 150px;'
        self.fields['access_group'].widget.attrs['class'] = 'js-example-basic-multiple'
        self.fields['access_group'].widget.attrs['style'] = 'width: 100%;'
        self.fields['access_group'].widget.attrs['multiple'] = 'multiple'
        self.fields['error_mail_sending_recipients'].widget.attrs['style'] = 'width: 60%; vertical-align: text-top;'
        self.fields['start_mail_sending_recipients'].widget.attrs['style'] = 'width: 60%; vertical-align: text-top;'

    def clean(self):
        cleaned_data = super(ExecutionFlowForm, self).clean()
        # sorting the access groups
        if cleaned_data.get('access_group'):
           access_group = sorted( list( set( [x.strip() for x in cleaned_data.get('access_group').split(',') if x] ) ) )
           cleaned_data['access_group'] = ','.join( access_group)
        else:
            cleaned_data['access_group'] = None
        # add check for error_mail_sending_active and error_mail_sending_recipients
        error_mail_sending_active = cleaned_data.get('error_mail_sending_active')
        error_mail_sending_recipients = cleaned_data.get('error_mail_sending_recipients')
        if error_mail_sending_active and not error_mail_sending_recipients:
            error_msg = 'Recipients have to be defined if the checkbox is on!'
            self.add_error('error_mail_sending_recipients', error_msg)
        # add check for start_mail_sending_active and start_mail_sending_recipients
        start_mail_sending_active = cleaned_data.get('start_mail_sending_active')
        start_mail_sending_recipients = cleaned_data.get('start_mail_sending_recipients')
        if start_mail_sending_active and not start_mail_sending_recipients:
            start_msg = 'Recipients have to be defined if the checkbox is on!'
            self.add_error('start_mail_sending_recipients', start_msg)
        return cleaned_data

