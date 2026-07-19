INSERT IGNORE INTO sys_user (username, password, role, status) VALUES ('admin', '123456', 'ADMIN', 1);
INSERT IGNORE INTO sys_user (username, password, role, status) VALUES ('teacher', '123456', 'TEACHER', 1);
INSERT IGNORE INTO sys_user (username, password, role, status) VALUES ('student', '123456', 'STUDENT', 1);

INSERT IGNORE INTO lab_info (id, lab_name, location, status, capacity) VALUES (1, 'Software Lab 1', 'Building A 301', 'IDLE', 50);
INSERT IGNORE INTO lab_info (id, lab_name, location, status, capacity) VALUES (2, 'Hardware Lab 1', 'Building B 101', 'IDLE', 30);

INSERT IGNORE INTO device_info (id, device_name, lab_id, status, spec) VALUES (1, 'Oscilloscope', 2, 'IDLE', 'Tektronix 100MHz');
