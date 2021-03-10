from .models import ExecutionFlow, Task
from django.db.models.functions import Coalesce
from enum import Enum
import html
import textwrap

class FlowNodes:

    @staticmethod
    def definition():
        return 'graph LR'

    @staticmethod
    def node_start():
        return '  execution_flow_start((Start))'

    @staticmethod
    def node_if_else(id, name):
        # execution_flow_node_4{Is it OK?}
        return '  execution_flow_node_{0}{{{1}}}'.format(id, FlowNodes.wrap(name))

    @staticmethod
    def node_command_by_worker(id, name):
        return '  execution_flow_node_{0}({1})'.format(id, FlowNodes.wrap(name))

    @staticmethod
    def node_command_using_ssh(id, name):
        return '  execution_flow_node_{0}[{1}]'.format(id, FlowNodes.wrap(name))

    @staticmethod
    def node_sending_email(id, name):
        return '  execution_flow_node_{0}(({1}))'.format(id, FlowNodes.wrap(name))

    @staticmethod
    def node_failure(id, name):
        return '  execution_flow_node_{0}>{1}]'.format(id, FlowNodes.wrap(name))

    @staticmethod
    def clickandtooltip_if_else(id, expression, order):
        return '  click execution_flow_node_{} dummyFunc "<div><b>If-else task</b></div> <table> <tr><td>Expression:</td><td>{}</td></tr> </table>"'\
            .format(id,
                    html.escape(html.escape(expression)).replace('&#x27;','&apos;'))

    @staticmethod
    def clickandtooltip_command_by_worker(id, command, host, order, os_user, output_pattern):
        return '  click execution_flow_node_{} dummyFunc "<div><b>Command executed by the Reaction Worker</b></div> <table> <tr><td>Host:</td><td>{}</td></tr> <tr><td>Command:</td><td>{}</td></tr> <tr><td>OS user:</td><td>{}</td></tr> <tr><td>Output pattern:</td><td>{}</td></tr> </table>"'\
            .format(id,
                    html.escape(html.escape(host).replace('&#x27;','&apos;')),
                    html.escape(html.escape(command).replace('&#x27;','&apos;')), # the apostrophe was displayed in tooltip like &&x27; -> replace the hex code to HTML entity
                    '' if os_user is None else os_user,
                    '' if output_pattern is None else html.escape(html.escape(output_pattern)).replace('&#x27;','&apos;'))

    @staticmethod
    def clickandtooltip_command_using_ssh(id, command, host, order, os_user, output_pattern):
        return '  click execution_flow_node_{} dummyFunc "<div><b>Command executed using SSH</b></div> <table> <tr><td>Host:</td><td>{}</td></tr> <tr><td>Command:</td><td>{}</td></tr> <tr><td>OS user:</td><td>{}</td></tr> <tr><td>Output pattern:</td><td>{}</td></tr> </table>"' \
            .format(id,
                    html.escape(html.escape(host).replace('&#x27;','&apos;')),
                    html.escape(html.escape(command).replace('&#x27;','&apos;')), # the apostrophe was displayed in tooltip like &&x27; -> replace the hex code to HTML entity
                    '' if os_user is None else os_user,
                    '' if output_pattern is None else html.escape(html.escape(output_pattern)).replace('&#x27;','&apos;'))

    @staticmethod
    def clickandtooltip_sending_mail(id, recipients, subject, content):
        return '  click execution_flow_node_{} dummyFunc "<div><b>Sending e-mail</b></div> <table> <tr><td>Recipients:</td><td>{}</td></tr> <tr><td>Subject:</td><td>{}</td></tr> <tr><td>Content:</td><td>{}</td></tr> </table>"' \
            .format(id,
                    recipients,
                    subject,
                    content.replace('<','&lt;').replace('>','&gt;'))

    @staticmethod
    def clickandtooltip_failure(id):
        return '  click execution_flow_node_{} dummyFunc "<div><b>Fail the flow task</b></div>"'.format(id)

    @staticmethod
    def style_command_using_ssh(id):
        return '  style execution_flow_node_{} fill:#adebad'.format(id)

    @staticmethod
    def style_if_else(id):
        return '  style execution_flow_node_{} fill:#f7f6b4'.format(id)

    @staticmethod
    def style_sending_email(id):
        return '  style execution_flow_node_{} fill:#cececa'.format(id)

    @staticmethod
    def style_failure(id):
        return '  style execution_flow_node_{} fill:#f4bfbe'.format(id)

    @staticmethod
    def wrap(name):
        aa = '<br>'.join( textwrap.wrap(name or '-', width=26) )
        return aa


class FlowBuilder:

    @staticmethod
    def build(id):
        # building the diagram text
        diagram = FlowBuilder.build_one_floor(id, ParentType.execution_flow)
        return FlowNodes.definition() + '\n' + \
               (diagram['diagramText'] if diagram['diagramText'] != '' else FlowNodes.node_start()) + \
                diagram['clickAndTooltipText'] + \
               (diagram['styleText'] if diagram['styleText'] != '' else '')

    @staticmethod
    # parent_type can be 'execution_flow', 'primary_task', 'secondary_task'
    def build_one_floor(parent_id, parent_type):
        # get the tasks for this branch only
        tasks_for_one_floor = FlowBuilder.get_tasks_on_one_floor(parent_id, parent_type)
        # initializing the previous node
        prev_node = FlowNodes.node_start() if parent_type == ParentType.execution_flow else 'execution_flow_node_'+str(parent_id)
        diagram_text = ''
        click_and_tooltip_text = ''
        style_text = ''
        prev_task_type = ''
        last_nodes = []
        arrow_type = FlowBuilder.get_arrow(parent_type)
        # looping through the tasks and building the worklfow
        last_nodes_to_be_removed = []
        for task_for_one_floor in tasks_for_one_floor:
            # specifying the current node
            if task_for_one_floor.internal_task == 'COMMAND_BY_WORKER':
                current_node = FlowNodes.node_command_by_worker(task_for_one_floor.id, task_for_one_floor.name)
                click_and_tooltip_text += '\n' + FlowNodes.clickandtooltip_command_by_worker(task_for_one_floor.id, task_for_one_floor.command, task_for_one_floor.host, task_for_one_floor.ordr, task_for_one_floor.os_user, task_for_one_floor.output_pattern)
            if task_for_one_floor.internal_task == 'COMMAND_USING_SSH':
                current_node = FlowNodes.node_command_using_ssh(task_for_one_floor.id, task_for_one_floor.name)
                click_and_tooltip_text += '\n' + FlowNodes.clickandtooltip_command_using_ssh(task_for_one_floor.id, task_for_one_floor.command, task_for_one_floor.host, task_for_one_floor.ordr, task_for_one_floor.os_user, task_for_one_floor.output_pattern)
                style_text += '\n' + FlowNodes.style_command_using_ssh(task_for_one_floor.id)
            elif task_for_one_floor.internal_task == 'IF_ELSE':
                current_node = FlowNodes.node_if_else(task_for_one_floor.id, task_for_one_floor.name)
                click_and_tooltip_text += '\n' + FlowNodes.clickandtooltip_if_else(task_for_one_floor.id, task_for_one_floor.if_expression, task_for_one_floor.ordr)
                style_text += '\n' + FlowNodes.style_if_else(task_for_one_floor.id)
            elif task_for_one_floor.internal_task == 'EMAIL_SENDING':
                current_node = FlowNodes.node_sending_email(task_for_one_floor.id, task_for_one_floor.name)
                click_and_tooltip_text += '\n' + FlowNodes.clickandtooltip_sending_mail(task_for_one_floor.id, task_for_one_floor.mail_recipients, task_for_one_floor.mail_subject, task_for_one_floor.mail_content)
                style_text += '\n' + FlowNodes.style_sending_email(task_for_one_floor.id)
            elif task_for_one_floor.internal_task == 'FAILURE':
                current_node = FlowNodes.node_failure(task_for_one_floor.id, task_for_one_floor.name)
                click_and_tooltip_text += '\n' + FlowNodes.clickandtooltip_failure(task_for_one_floor.id)
                style_text += '\n' + FlowNodes.style_failure(task_for_one_floor.id)
            # adding the prev node + arrow + current node
            if prev_task_type == 'IF_ELSE':
                # if the previous task an IF-ELSE was then the last nodes coming from the branches of IF-ELSE have to be used to connect to the current node
                for last_node in last_nodes:
                    diagram_text += last_node + current_node + '\n'
                    last_nodes_to_be_removed.append(last_node)
                # the nodes have to be removed from the last_nodes list that were already used (see above)
                try:
                    last_nodes = [x for x in last_nodes if x not in last_nodes_to_be_removed]
                except ValueError:
                    pass
            else:
                diagram_text += prev_node + arrow_type + current_node + '\n'
            # at IF-ELSE we have to go to the branches
            if task_for_one_floor.internal_task == 'IF_ELSE':
                # dive into the if branch
                diagram_part = FlowBuilder.build_one_floor(task_for_one_floor.id, ParentType.primary_task)
                diagram_text += diagram_part['diagramText']
                click_and_tooltip_text += diagram_part['clickAndTooltipText']
                style_text += diagram_part['styleText']
                if not diagram_part['diagramText']:
                    last_nodes.append(current_node + FlowBuilder.get_arrow(ParentType.primary_task));
                else:
                    last_nodes.extend(diagram_part['lastNodes'])
                # dive into the else branch
                diagram_part = FlowBuilder.build_one_floor(task_for_one_floor.id, ParentType.secondary_task)
                diagram_text += diagram_part['diagramText']
                click_and_tooltip_text += diagram_part['clickAndTooltipText']
                style_text += diagram_part['styleText']
                if not diagram_part['diagramText']:
                    last_nodes.append(current_node + " " + FlowBuilder.get_arrow(ParentType.secondary_task))
                else:
                    last_nodes.extend(diagram_part['lastNodes'])
            prev_node = current_node
            prev_task_type = task_for_one_floor.internal_task
            arrow_type = FlowBuilder.get_arrow(ParentType.execution_flow)
        # the last node has to be added if the last task on this floor is not IF_ELSE (if it is IF-ELSE then we have to go deeper so nodes on the lower level have to be added)
        if prev_task_type != 'IF_ELSE':
            last_nodes.append(prev_node + " " + FlowBuilder.get_arrow(ParentType.execution_flow))
        return {'diagramText': diagram_text,
                'clickAndTooltipText': click_and_tooltip_text,
                'styleText': style_text,
                'lastNodes': last_nodes}

    @staticmethod
    def get_tasks_on_one_floor(parent_id, parent_type):
        if parent_type == ParentType.execution_flow:
            # querying the tasks that belong to the execution_flow
            return Task.objects.filter(execution_flow=parent_id).order_by('ordr')
        elif parent_type == ParentType.primary_task:
            # querying the tasks that belong to the if branch of an IF-ELSE
            return Task.objects.filter(primary_task=parent_id).order_by('ordr')
        elif parent_type == ParentType.secondary_task:
            # querying the tasks that belong to the if branch of an IF-ELSE
            return Task.objects.filter(secondary_task=parent_id).order_by('ordr')

    @staticmethod
    def get_arrow(parent_type):
        if parent_type == ParentType.execution_flow:
            return "-->"
        elif parent_type == ParentType.primary_task:
            return "-- True -->"
        elif parent_type == ParentType.secondary_task:
            return "-- False -->"


class ParentType(Enum):
    execution_flow = 0
    primary_task = 1
    secondary_task = 2
