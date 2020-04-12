-- decide if only a create_tables.sql is needed or a reaction.sql has to be created too which can be used if Django's migration commands are used


-- add the other SQL commands
INSERT INTO auth_permission (name, content_type_id, codename) VALUES ('Can use Input Source Type administration',1,'can_use_admin_input_source_type');

-- input source types
INSERT INTO INPUT_SOURCE_TYPE (code, name) VALUES ('REACTION-WORKER', 'Reaction Worker');