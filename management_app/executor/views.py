import logging
from admin_execution_flow.models import ExecutionFlow
from django.shortcuts import render
from rest_framework.decorators import api_view
from rest_framework.response import Response
from rest_framework import status
from admin_execution_flow.mermaid import FlowNodes, FlowBuilder
from executor.service_clients import *


logger = logging.getLogger('root')


def index(request):
    logger.debug('Starting or viewing the flow / {} is called'.format(request.method))
    # building the execution flow list
    execution_flows = ExecutionFlow.objects.all().order_by('name')
    context = { 'execution_flows': execution_flows }
    if request.method == 'POST':
        operation = request.POST.get('operation')
        execution_flow_id = request.POST.get('execution_flow_id')
        logger.debug('operation={}, execution flow id={}'.format(operation, execution_flow_id))
        context['selected_execution_flow_id'] = execution_flow_id;
        if (operation == 'Start it!'):
            # the selected execution flow has to be started; display the index.html with a message
            identifier = call_start_execution_flow(execution_flow_id, request.POST.get('reason'), request.POST.get('date'))
            context['message'] = 'The execution flow was started successfully, the identifier of the started flow is {}'.format(identifier)
            mermaid_flow = FlowBuilder.build(execution_flow_id)
            context['mermaid_flow'] = mermaid_flow
        else:
            # the execution flow drop down was changed so building the mermaid flow
            mermaid_flow = FlowBuilder.build(execution_flow_id)
            context['mermaid_flow'] = mermaid_flow
    return render(request, 'executor/index.html', context)