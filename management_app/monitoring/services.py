import requests

def restart_eventlife(pk):
    # TODO put the URL to config file
    url = '????????'
    requests.post(url, data = {"eventLifeId",pk} )
    # TODO error handling:http://docs.python-requests.org/en/master/user/quickstart/#errors-and-exceptions