
-- Table structure for table `role`
--


CREATE TABLE persistent_logins (
   username varchar2(64) NOT NULL,
   series   varchar2(64) NOT NULL,
   token    varchar2(64) NOT NULL,
  last_used  TIMESTAMP,
  PRIMARY KEY (series)
);

CREATE TABLE ticket_role 
(
  role_id NUMBER(18)  PRIMARY KEY, --(PK) -- AUTO INCREMENT -- GENERATED ALWAYS AS IDENTITY NOT NULL,
  role VARCHAR2(250) DEFAULT NULL
);


INSERT INTO ticket_role  (role_id, role )  VALUES (1,'ADMIN');
INSERT INTO ticket_role  (role_id, role )  VALUES (2,'USER');
INSERT INTO ticket_role  (role_id, role )  VALUES (3,'MIS');  

-- --------------------------------------------------------

--
-- Table structure for table `status`
--

CREATE TABLE ticket_status (
   status_id NUMBER(18)  PRIMARY KEY,
  author VARCHAR2(255) DEFAULT NULL,
  description VARCHAR2(255) NOT NULL,
   title VARCHAR2(50) NOT NULL,
  update_date TIMESTAMP(6)
);


INSERT INTO ticket_status (status_id, author, description, title, update_date) VALUES 
(1,'admin@admin.com','this is a ticket update to an already open ticket','this is a ticket update',NULL);



--
-- Table structure for table `ticket`
--
CREATE TABLE ticket_ticket (
   ticket_id       NUMBER(11)  PRIMARY KEY,
   date_closed     date DEFAULT NULL,
   date_opened     date DEFAULT NULL,
   description_name     varchar2(1000) NOT NULL,
   title           varchar2(100) NOT NULL,
   assigned_to_id  NUMBER(11) DEFAULT NULL REFERENCES ticket_user,
   created_by_id   NUMBER(11) DEFAULT NULL REFERENCES ticket_user,
   status          varchar2(255) DEFAULT NULL,
   last_updated    timestamp(6),
   stage           NUMBER(11) NOT NULL,
   comment_message varchar2(1000) DEFAULT NULL,
   priority_name        varchar2(50) DEFAULT NULL,
   ticket_type     varchar2(50) DEFAULT NULL
);

INSERT INTO ticket_ticket (ticket_id,date_closed, date_opened, description, title, assigned_to_id,created_by_id,status,last_updated,stage,comment_message,PRIORITY,ticket_type )
VALUES (1,NULL,'24-08-2021','test ticket new ticket new test','this is a test ticket',1,1,NULL,'24-08-2021',5,null,'low','ERP');






-- --------------------------------------------------------

--
-- Table structure for table `ticket_status`
--

CREATE TABLE ticket_ticket_status (
   ticket_id NUMBER(11) REFERENCES ticket_ticket,
   status_id  NUMBER(11) REFERENCES ticket_status
);

--
-- Dumping data for table `ticket_status`
--

INSERT INTO ticket_ticket_status(ticket_id, status_id) VALUES (1,1);

-- --------------------------------------------------------
CREATE TABLE ticket_department (
  department_id        NUMBER(11) PRIMARY KEY,
  department_name      varchar2(255) DEFAULT NULL
);
INSERT INTO ticket_department (department_id, department_name ) VALUES (1,'ADMIN'); 
INSERT INTO ticket_department (department_id, department_name ) VALUES (2,'MIS');
INSERT INTO ticket_department (department_id, department_name ) VALUES (3,'USER');

--
-- Table structure for table `user`
--

CREATE TABLE ticket_user (
   id            NUMBER(11) PRIMARY KEY,
   active        NUMBER(11)  NOT NULL,
   email         varchar2(255) DEFAULT NULL,
   firstName     varchar2(255) DEFAULT NULL,
   lastName      varchar2(255) DEFAULT NULL,
   password      varchar2(255) DEFAULT NULL,
   username      varchar2(255) DEFAULT NULL,
   reports_to    NUMBER(11) DEFAULT NULL,
   department_id NUMBER(11) REFERENCES ticket_department,
   user_department_id NUMBER(11) NOT NULL
);
--
-- Dumping data for table `user`
--

INSERT INTO ticket_user(id, active, email, firstName, lastName, password, username, reports_to, department_id, user_department_id )  
VALUES(1,1,'admin@admin.com','admin','admin','$2a$10$fD1BeYqFJntdYpE9.gNVquAAEzJxHNgqczYKGwQcn18Ngvnwt/aUO','admin admin',0,1,1);

-- --------------------------------------------------------

--
-- Table structure for table `user_role`
--

CREATE TABLE ticket_user_role (
   user_id NUMBER(11) REFERENCES ticket_user
   role_id NUMBER(11) REFERENCES ticket_role
);

--
-- Dumping data for table `user_role`
--

INSERT INTO ticket_user_role (user_id, role_id) VALUES (1,1);

--
-- Indexes for dumped tables

CREATE TABLE ticket_comments (
   comments_id            NUMBER(11) PRIMARY KEY,
   comment_date           timestamp(6),
   description            varchar2(1000) DEFAULT NULL,
   created_by_id          NUMBER(11) REFERENCES ticket_user
);





INSERT INTO ticket_comments (comments_id,comment_date,description,created_by_id) 
VALUES (1,'24-08-2021 1:30:00','test comment',1);




CREATE TABLE ticket_ticket_comments (
   ticket_id       NUMBER(11) REFERENCES ticket_ticket,
   comments_id     NUMBER(11) REFERENCES ticket_comments
);

INSERT INTO ticket_ticket_comments (ticket_id,comments_id) 
VALUES (1,1);


CREATE TABLE ticket_image_model (
   image_model_id NUMBER(11)  PRIMARY KEY,
   mimetype       varchar2(255) DEFAULT NULL,
   name           varchar2(255) DEFAULT NULL,
   pic            blob,
   created_by_id  NUMBER(11) REFERENCES ticket_user
);



CREATE TABLE ticket_image_ids (
   ticket_id         NUMBER(11) REFERENCES ticket_ticket,
   image_model_id    NUMBER(11) REFERENCES ticket_image_model
);


