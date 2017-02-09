from django import forms

from .models import Systm


class SystemForm(forms.ModelForm):
	name = forms.SlugField(max_length=200)
	maintenance_window = forms.CharField(widget=forms.Textarea, required=False)
	
	class Meta:
		model = Systm
		fields = ['name', 'host', 'log_path', 'log_header_pattern', 'description', 'type', 'log_level', 'maintenance_window', 'parent']
	
	def __init__(self, *args, **kwargs):
		super(SystemForm, self).__init__(*args, **kwargs)
		self.fields['name'].widget.attrs['class'] = 'form-control'
		self.fields['host'].widget.attrs['class'] = 'form-control'
		self.fields['log_path'].widget.attrs['class'] = 'form-control'
		self.fields['log_header_pattern'].widget.attrs['class'] = 'form-control'
		self.fields['description'].widget.attrs['class'] = 'form-control'
		self.fields['description'].widget.attrs['style'] = 'height: 100px;'
		self.fields['type'].widget.attrs['class'] = 'form-control'
		self.fields['log_level'].widget.attrs['class'] = 'form-control'
		self.fields['maintenance_window'].widget.attrs['class'] = 'form-control'
		self.fields['maintenance_window'].widget.attrs['style'] = 'height: 100px;'
		self.fields['parent'].widget.attrs['class'] = 'form-control'
		#self.fields['name'].widget.attrs['style'] = 'width: 400px;'