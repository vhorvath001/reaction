from django import forms

from .models import ErrorSource


class ErrorSourceForm(forms.ModelForm):
	# error_name = forms.SlugField(max_length=200)

	class Meta:
		model = ErrorSource
		fields = ['error_name', 'message_pattern', 'activated', 'workflow', 'systm']

	def __init__(self, *args, **kwargs):
		super(ErrorSourceForm, self).__init__(*args, **kwargs)
		self.fields['error_name'].widget.attrs['class'] = 'form-control'
		self.fields['message_pattern'].widget.attrs['class'] = 'form-control'
		self.fields['activated'].widget.attrs['class'] = 'form-control'
		self.fields['activated'].widget.attrs['style'] = 'width: 50px;'
		self.fields['workflow'].widget.attrs['class'] = 'form-control'
		self.fields['systm'].widget.attrs['class'] = 'form-control'
