from django import forms

from .models import ErrorDetector


class ErrorDetectorForm(forms.ModelForm):
	# name = forms.SlugField(max_length=200)

	class Meta:
		model = ErrorDetector
		fields = ['name', 'message_pattern', 'activated', 'confirmation_needed', 'multiple_events_cnt', 'multiple_events_timefr', 'execution_flow', 'systm']

	def __init__(self, *args, **kwargs):
		super(ErrorDetectorForm, self).__init__(*args, **kwargs)
		self.fields['name'].widget.attrs['class'] = 'form-control'
		self.fields['message_pattern'].widget.attrs['class'] = 'form-control'
		self.fields['activated'].widget.attrs['class'] = 'form-control'
		self.fields['activated'].widget.attrs['style'] = 'width: 50px;'
		self.fields['confirmation_needed'].widget.attrs['class'] = 'form-control'
		self.fields['confirmation_needed'].widget.attrs['style'] = 'width: 50px;'
		self.fields['multiple_events_cnt'].widget.attrs['class'] = 'form-control'
		self.fields['multiple_events_cnt'].widget.attrs['style'] = 'width: 150px;'
		self.fields['multiple_events_timefr'].widget.attrs['class'] = 'form-control'
		self.fields['multiple_events_timefr'].widget.attrs['style'] = 'width: 150px;'
		self.fields['execution_flow'].widget.attrs['class'] = 'form-control'
		self.fields['systm'].widget.attrs['class'] = 'form-control'
