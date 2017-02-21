from django import forms

from .models import ExecutionFlow


class WorfklowForm(forms.ModelForm):

	class Meta:
		model = ExecutionFlow
		fields = ['name', 'time_between_exec', 'multiple_events_cnt', 'multiple_events_timefr', 'confirmation_needed', 'execution_time']

	def __init__(self, *args, **kwargs):
		super(WorfklowForm, self).__init__(*args, **kwargs)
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
