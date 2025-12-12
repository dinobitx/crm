CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       username VARCHAR(100) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL
);

CREATE TABLE user_roles (
                            user_id BIGINT NOT NULL,
                            role VARCHAR(50) NOT NULL,
                            PRIMARY KEY (user_id, role),
                            CONSTRAINT fk_user_roles_user
                                FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE clients (
                         id BIGSERIAL PRIMARY KEY,
                         company_name VARCHAR(255) NOT NULL,
                         industry VARCHAR(255),
                         address VARCHAR(500)
);

CREATE INDEX idx_clients_company_name ON clients (company_name);
CREATE INDEX idx_clients_industry ON clients (industry);

CREATE TABLE contacts (
                          id BIGSERIAL PRIMARY KEY,
                          first_name VARCHAR(100) NOT NULL,
                          last_name VARCHAR(100) NOT NULL,
                          email VARCHAR(255),
                          phone VARCHAR(50),
                          client_id BIGINT NOT NULL,
                          CONSTRAINT fk_contacts_client
                              FOREIGN KEY (client_id) REFERENCES clients (id)
);

CREATE INDEX idx_contacts_client_id ON contacts (client_id);
CREATE INDEX idx_contacts_email ON contacts (email);
CREATE INDEX idx_contacts_last_name ON contacts (last_name);

CREATE TABLE tasks (
                       id BIGSERIAL PRIMARY KEY,
                       description TEXT NOT NULL,
                       status VARCHAR(50) NOT NULL,
                       due_date TIMESTAMP,
                       contact_id BIGINT NOT NULL,
                       CONSTRAINT fk_tasks_contact
                           FOREIGN KEY (contact_id) REFERENCES contacts (id)
);

CREATE INDEX idx_tasks_status ON tasks (status);
CREATE INDEX idx_tasks_due_date ON tasks (due_date);
CREATE INDEX idx_tasks_contact_id ON tasks (contact_id);

CREATE TABLE subscriptions (
                               id BIGSERIAL PRIMARY KEY,
                               user_id BIGINT NOT NULL,
                               type VARCHAR(20) NOT NULL,
                               target_id BIGINT NOT NULL,
                               CONSTRAINT uq_subscriptions_user_type_target
                                   UNIQUE (user_id, type, target_id),
                               CONSTRAINT fk_subscriptions_user
                                   FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX idx_subscriptions_type_target ON subscriptions (type, target_id);
CREATE INDEX idx_subscriptions_user ON subscriptions (user_id);

CREATE TABLE chat_rooms (
                            id BIGSERIAL PRIMARY KEY,
                            name VARCHAR(255) NOT NULL,
                            task_id BIGINT,
                            CONSTRAINT fk_chat_rooms_task
                                FOREIGN KEY (task_id) REFERENCES tasks (id)
);

CREATE INDEX idx_chat_rooms_task ON chat_rooms (task_id);

CREATE TABLE chat_messages (
                               id BIGSERIAL PRIMARY KEY,
                               room_id BIGINT NOT NULL,
                               sender_id BIGINT NOT NULL,
                               content TEXT NOT NULL,
                               created_at TIMESTAMP NOT NULL,
                               CONSTRAINT fk_chat_messages_room
                                   FOREIGN KEY (room_id) REFERENCES chat_rooms (id),
                               CONSTRAINT fk_chat_messages_sender
                                   FOREIGN KEY (sender_id) REFERENCES users (id)
);

CREATE INDEX idx_chat_messages_room_created ON chat_messages (room_id, created_at);

CREATE TABLE audit_logs (
                            id BIGSERIAL PRIMARY KEY,
                            username VARCHAR(100) NOT NULL,
                            action VARCHAR(255) NOT NULL,
                            details TEXT,
                            timestamp TIMESTAMP NOT NULL
);

CREATE INDEX idx_audit_logs_username ON audit_logs (username);
CREATE INDEX idx_audit_logs_timestamp ON audit_logs (timestamp);

CREATE TABLE notifications (
                               id BIGSERIAL PRIMARY KEY,
                               user_id BIGINT NOT NULL,
                               type VARCHAR(20) NOT NULL,
                               target_id BIGINT NOT NULL,
                               event VARCHAR(128) NOT NULL,
                               message VARCHAR(512) NOT NULL,
                               created_at TIMESTAMP NOT NULL,
                               read BOOLEAN NOT NULL DEFAULT FALSE,
                               CONSTRAINT fk_notifications_user
                                   FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX idx_notifications_user_created ON notifications (user_id, created_at);
CREATE INDEX idx_notifications_user_read ON notifications (user_id, read);
