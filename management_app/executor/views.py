import logging
from admin_execution_flow.models import ExecutionFlow
from django.shortcuts import render
from rest_framework.decorators import api_view
from rest_framework.response import Response
from rest_framework import status
from admin_execution_flow.mermaid import FlowNodes, FlowBuilder

logger = logging.getLogger('root')


def index(request):
    execution_flows = ExecutionFlow.objects.all().order_by('name')
    context = { 'execution_flows': execution_flows }
    return render(request, 'executor/index.html', context)


def view_or_start(request):
    logger.debug('view_or_start the flow / GET is called - execution flow id={}'.format(request.get('execution_flow_id')))
    mermaid_flow = FlowBuilder.build(pk)
    return Response(mermaid_flow, status=status.HTTP_200_OK)