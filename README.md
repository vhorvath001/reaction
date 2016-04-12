# reaction - monitoring and decision system #



### What is this repository for? ###

* Quick summary    
The application is (will be) able to execute commands automatically on machines based on predefined workflow steps. The workflow is triggered by observed log files.
3 main parts:
    a. worker: It is an agent-like Java application that runs on a specific machine and observers one or more log files. If a WARN or ERROR log message is written to the log file then the worker will send it to the reaction engine.
    b. engine: It consumes WARN or ERROR messages from the workers. The errors that it has to react to are predefined (using regular expression) in database and if the arrived message and the stored one are the same then a workflow will be executed. The worklflow can contain commands (being executed on different hosts), if-else and sleeping operations. E.g. a NullPointerException appears more than 3 times in the log then restart the whole cluster (on different machines) in the maintenance window or after a confirmation in workflow web application
    c. web application: Application for managing the data for the engine
* Version
ongoing project - v0.1