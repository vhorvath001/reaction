from django import forms

from .models import Workflow


class WorfklowForm(forms.ModelForm):

	class Meta:
		model = Workflow
		fields = ['name']

	def __init__(self, *args, **kwargs):
		super(WorfklowForm, self).__init__(*args, **kwargs)
		self.fields['name'].widget.attrs['class'] = 'form-control'
