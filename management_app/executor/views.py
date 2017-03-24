import logging
from admin_execution_flow.models import ExecutionFlow
from django.shortcuts import render


logger = logging.getLogger('root')


def index(request):
    execution_flows = ExecutionFlow.objects.all().order_by('name')
    context = { 'execution_flows': execution_flows }
    return render(request, 'executor/index.html', context)