-- T05 • Prepared relationship and workflow fixtures for the scratch database.
-- Run this AFTER your own departments and employees DDL, and after inserting employees 11 and 12:
--   docker compose exec -T db sh -c 'MYSQL_PWD=$MYSQL_PASSWORD mysql -u learner scratch' < database/practice/T05-relationship-fixtures.sql
-- It assumes your employee table is named employees with a BIGINT primary key id.
DROP TABLE IF EXISTS practice_requests;
DROP TABLE IF EXISTS practice_resources;
CREATE TABLE practice_resources(id BIGINT PRIMARY KEY, sku VARCHAR(12) NOT NULL, name VARCHAR(100) NOT NULL,
    available INT NOT NULL);
CREATE TABLE practice_requests(id BIGINT AUTO_INCREMENT PRIMARY KEY, employee_id BIGINT NOT NULL,
    resource_id BIGINT NOT NULL, quantity INT NOT NULL, status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    FOREIGN KEY(employee_id) REFERENCES employees(id), FOREIGN KEY(resource_id) REFERENCES practice_resources(id));
INSERT INTO practice_resources VALUES (101,'MON','Monitor',3),(102,'HUB','USB Hub',0),(103,'KEY','Keyboard',10);
INSERT INTO practice_requests(employee_id,resource_id,quantity,status) VALUES (11,101,2,'PENDING'),(12,103,1,'APPROVED');
-- Invalid reference check: run this on its own and record the error you get.
-- INSERT INTO practice_requests(employee_id,resource_id,quantity) VALUES (999,101,1);
