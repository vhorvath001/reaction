from django import forms

from .models import Workflow


class WorfklowForm(forms.ModelForm):

	class Meta:
		model = Workflow
		fields = ['name', 'time_between_exec', 'multiple_events_cnt', 'multiple_events_timefr', 'confirmation_needed']

	def __init__(self, *args, **kwargs):
		super(WorfklowForm, self).__init__(*args, **kwargs)
		self.fields['name'].widget.attrs['class'] = 'form-control'
		self.fields['time_between_exec'].widget.attrs['class'] = 'form-control'
		self.fields['multiple_events_cnt'].widget.attrs['class'] = 'form-control'
		self.fields['multiple_events_timefr'].widget.attrs['class'] = 'form-control'
		self.fields['confirmation_needed'].widget.attrs['class'] = 'form-control'
		self.fields['confirmation_needed'].widget.attrs['style'] = 'width: 50px;'
