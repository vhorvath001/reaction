from .models import Workflow, Task
from django.db.models.functions import Coalesce
from enum import Enum

class FlowNodes:

	@staticmethod
	def definition():
		return 'graph LR'

	@staticmethod
	def node_start():
		return '  start((Start))'

	@staticmethod
	def node_if_else(id, name):
		# id4{Is it OK?}
		return '  id{0}{{{1}}}'.format(id, name)

	@staticmethod
	def node_external(id, name):
		return '  id{0}({1})'.format(id, name)

	@staticmethod
	def clickandtooltip_if_else(id, operation, value, order):
		return '  click id{} open_detail_dialog "<table> <tr><td>Order:</td><td>{}</td></tr> <tr><td>Operation:</td><td>{}</td></tr> <tr><td>Value:</td><td>{}</td></tr> </table>"'.format(id, order, operation, value)

	@staticmethod
	def clickandtooltip_external(id, command, host, order):
		return '  click id{} open_detail_dialog "<table> <tr><td>Order:</td><td>{}</td></tr> <tr><td>Host:</td><td>{}</td></tr> <tr><td>Command:</td><td>{}</td></tr> </table>"'.format(id, order, host, command)


class FlowBuilder:

	@staticmethod
	def build(id):
		# building the diagram text
		diagram = FlowBuilder.build_one_floor(id, ParentType.workflow)
		#return FlowNodes.definition() + '\n' + diagram['diagramText']# + diagram['clickAndTooltipText']
		return FlowNodes.definition() + '\n' + FlowNodes.node_start()

	@staticmethod
	# parent_type can be 'workflow', 'primary_task', 'secondary_task'
	def build_one_floor(parent_id, parent_type):
		# get the tasks for this branch only
		tasks_for_one_floor = FlowBuilder.get_tasks_on_one_floor(parent_id, parent_type)
		# initializing the previous node
		prev_node = FlowNodes.node_start() if parent_type == ParentType.workflow else "id"+str(parent_id)
		diagram_text = ''
		click_and_tooltip_text = ''
		# looping through the tasks and building the worklfow
		for task_for_one_floor in tasks_for_one_floor:
			# specifying the current node
			if task_for_one_floor.internal_task == 'EXTERNAL':
				currentNode = FlowNodes.node_external(task_for_one_floor.id, task_for_one_floor.name)
				click_and_tooltip_text = "\n" + FlowNodes.clickandtooltip_external(task_for_one_floor.id, task_for_one_floor.command, task_for_one_floor.host, task_for_one_floor.ordr)
			elif task_for_one_floor.internal_task == 'IF_ELSE':
				currentNode = FlowNodes.node_if_else(task_for_one_floor.id, task_for_one_floor.name)
				click_and_tooltip_text = "\n" + FlowNodes.clickandtooltip_if_else(task_for_one_floor.id, task_for_one_floor.if_operation, task_for_one_floor.if_value, task_for_one_floor.ordr)
			diagram_text += prev_node + FlowBuilder.get_arrow(parent_type) + currentNode + '\n'
			# at IF-ELSE we have to go to the branches
			if task_for_one_floor.internal_task == 'IF_ELSE':
				# dive into the if branch
				diagram_part = FlowBuilder.build_one_floor(task_for_one_floor.id, ParentType.primary_task)
				diagram_text += diagram_part['diagramText']
				click_and_tooltip_text += diagram_part['clickAndTooltipText']
				# dive into the else branch
				FlowBuilder.build_one_floor(task_for_one_floor.id, ParentType.secondary_task)
				diagram_text += diagram_part['diagramText']
				click_and_tooltip_text += diagram_part['clickAndTooltipText']
			prev_node = currentNode
		return {'diagramText': diagram_text, 'clickAndTooltipText': click_and_tooltip_text}

	@staticmethod
	def get_tasks_on_one_floor(parent_id, parent_type):
		if parent_type == ParentType.workflow:
			# querying the tasks that belong to the workflow
			#tasks = Task.objects.annotate(parentid=Coalesce('workflow', 'primary_task', 'secondary_task')).filter(workflow=parent_id).order_by('parentid', 'ordr')
			return Task.objects.filter(workflow=parent_id).order_by('ordr')
		elif parent_type == ParentType.primary_task:
			# querying the tasks that belong to the if branch of an IF-ELSE
			return Task.objects.filter(primary_task=parent_id).order_by('ordr')
		elif parent_type == ParentType.secondary_task:
			# querying the tasks that belong to the if branch of an IF-ELSE
			return Task.objects.filter(secondary_task=parent_id).order_by('ordr')

	@staticmethod
	def get_arrow(parent_type):
		if parent_type == ParentType.workflow:
			return "-->"
		elif parent_type == ParentType.primary_task:
			return "-- True -->"
		elif parent_type == ParentType.secondary_task:
			return "-- False -->"


class ParentType(Enum):
	workflow = 0
	primary_task = 1
	secondary_task = 2
