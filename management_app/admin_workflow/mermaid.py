from .models import Workflow, Task
from django.db.models.functions import Coalesce

class FlowNodes:

    @staticmethod
    def definition():
        return "graph LR"

    @staticmethod
    def node_start():
        return "start((Start))"

    @staticmethod
    def node_if_else(id, name):
        # id4{Is it OK?}
        return "id{0}{{{1}}}".format(id, name)

    @staticmethod
    def node_external(id, name):
        return "id{0}({1})".format(id, name)

    @staticmethod
    def clickandtooltip_if_else(id, operation, value, order):
        return "click id{} open_detail_dialog ""<table> <tr><td>Order:</td><td>{}</td></tr> <tr><td>Operation:</td><td>{}</td></tr> <tr><td>Value:</td><td>{}</td></tr> </table>""".format(id, order, operation, value)

    @staticmethod
    def clickandtooltip_external(id, command, host, order):
        return "click id{} open_detail_dialog ""<table> <tr><td>Order:</td><td>{}</td></tr> <tr><td>Host:</td><td>{}</td></tr> <tr><td>Command:</td><td>{}</td></tr> </table>""".format(id, order, host, command)


class FlowBuilder:

    def build(self, id):
        # querying the tasks that belong to the workflow
        tasks = Task.objects.filter(workflow = id).order_by(Coalesce('worklow', 9999999999999999999), 'ordr')
        # looping through the tasks and building the worklfow
        for task in tasks:
            if task.internal_task == 'IF_ELSE':
                FlowNodes.node_if_else(task.id, task.name)
