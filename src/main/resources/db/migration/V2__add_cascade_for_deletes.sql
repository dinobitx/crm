ALTER TABLE chat_messages
DROP CONSTRAINT fk_chat_messages_room;

ALTER TABLE chat_messages
    ADD CONSTRAINT fk_chat_messages_room
        FOREIGN KEY (room_id) REFERENCES chat_rooms (id)
            ON DELETE CASCADE;

ALTER TABLE chat_rooms
DROP CONSTRAINT fk_chat_rooms_task;

ALTER TABLE chat_rooms
    ADD CONSTRAINT fk_chat_rooms_task
        FOREIGN KEY (task_id) REFERENCES tasks (id)
            ON DELETE CASCADE;

ALTER TABLE tasks
DROP CONSTRAINT fk_tasks_contact;

ALTER TABLE tasks
    ADD CONSTRAINT fk_tasks_contact
        FOREIGN KEY (contact_id) REFERENCES contacts (id)
            ON DELETE CASCADE;

ALTER TABLE contacts
DROP CONSTRAINT fk_contacts_client;

ALTER TABLE contacts
    ADD CONSTRAINT fk_contacts_client
        FOREIGN KEY (client_id) REFERENCES clients (id)
            ON DELETE CASCADE;
