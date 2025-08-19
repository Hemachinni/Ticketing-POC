CREATE DATABASE `ticketingdb` ;
-- --------------------------------------------------------
use ticketingdb;


CREATE TABLE `persistent_logins` (
  `username` varchar(64) NOT NULL,
  `series` varchar(64) NOT NULL,
  `token` varchar(64) NOT NULL,
  `last_used` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`series`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- --------------------------------------------------------

--
-- Table structure for table `role`
--

CREATE TABLE `ticket_role` (
  `role_id` int(11) NOT NULL AUTO_INCREMENT,
  `role` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`role_id`)
) ENGINE=MyISAM AUTO_INCREMENT=4 DEFAULT CHARSET=utf8;

--
-- Dumping data for table `role`
--

INSERT INTO `ticket_role` VALUES (1,'ADMIN'),(2,'USER'),(3,'MIS');

-- --------------------------------------------------------

--
-- Table structure for table `status`
--

CREATE TABLE `ticket_status` (
  `status_id` int(11) NOT NULL AUTO_INCREMENT,
  `author` varchar(255) DEFAULT NULL,
  `description` varchar(255) NOT NULL,
  `title` varchar(50) NOT NULL,
  `update_date` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`status_id`)
) ENGINE=MyISAM AUTO_INCREMENT=4 DEFAULT CHARSET=utf8;

--
-- Dumping data for table `status`
---- -------------------------------------------------------

INSERT INTO `ticket_status` VALUES (1,'admin@admin.com','this is a ticket update to an already open ticket','this is a ticket update',NULL);


--
-- Table structure for table `ticket`
--

CREATE TABLE `ticket_ticket` (
  `ticket_id` int(11) NOT NULL AUTO_INCREMENT,
  `date_closed` datetime DEFAULT NULL,
  `date_opened` datetime DEFAULT NULL,
  `description_name` varchar(1000) NOT NULL,
  `title` varchar(100) NOT NULL,
  `assigned_to_id` int(11) DEFAULT NULL REFERENCES ticket_user,
  `created_by_id` int(11) DEFAULT NULL REFERENCES ticket_user,
  `status` varchar(255) DEFAULT NULL,
  `last_updated` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `stage` int(11) DEFAULT NULL,
  `comment_message` varchar(1000) DEFAULT NULL,
  `priority_name` varchar(50) DEFAULT NULL,
  `ticket_type` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`ticket_id`)
) ENGINE=MyISAM AUTO_INCREMENT=14 DEFAULT CHARSET=utf8;

INSERT INTO `ticket_ticket` VALUES 
(1,NULL,'2019-03-12 23:51:03','test ticket new ticket new test','this is a test ticket',NULL,1,NULL,'2021-08-12 05:01:28',2,null,'LOW','ERP');


-- --------------------------------------------------------

--
-- Table structure for table `ticket_status`
--

CREATE TABLE `ticket_ticket_status` (
   `ticket_id` int(11) REFERENCES ticket_ticket,
   `status_id`  int(11) REFERENCES ticket_status
) ENGINE=MyISAM DEFAULT CHARSET=utf8;

--
-- Dumping data for table `ticket_status`
--

INSERT INTO `ticket_ticket_status` VALUES (1,1);

-- --------------------------------------------------------
CREATE TABLE `ticket_department` (
  `department_id` int(11) NOT NULL AUTO_INCREMENT,
  `department_name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`department_id`)
) ENGINE=MyISAM AUTO_INCREMENT=4 DEFAULT CHARSET=utf8;

INSERT INTO `ticket_department` VALUES (1,'ADMIN'),(2,'MIS'),(3,'USER');
--
-- Table structure for table `user`
--

CREATE TABLE `ticket_user` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `active` int(11) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `firstName` varchar(255) DEFAULT NULL,
  `lastName` varchar(255) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `username` varchar(255) DEFAULT NULL,
  `reports_to` int(11) DEFAULT NULL,
  `department_id` int(11) DEFAULT NULL REFERENCES ticket_department,
  `user_department_id` int(11) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=MyISAM AUTO_INCREMENT=20 DEFAULT CHARSET=utf8;
--
-- Dumping data for table `user`
--

INSERT INTO `ticket_user` VALUES(1,1,'admin@admin.com','admin','admin','$2a$10$fD1BeYqFJntdYpE9.gNVquAAEzJxHNgqczYKGwQcn18Ngvnwt/aUO','admin admin',0,1,1);

-- --------------------------------------------------------

--
-- Table structure for table `user_role`
--

CREATE TABLE `ticket_user_role` (
  `user_id` int(11) NOT NULL REFERENCES ticket_user,
  `role_id` int(11) NOT NULL REFERENCES ticket_role
) ENGINE=MyISAM DEFAULT CHARSET=utf8;

--
-- Dumping data for table `user_role`
--

INSERT INTO `ticket_user_role` VALUES (1,1);



CREATE TABLE `ticket_comments` (
  `comments_id` int(11) NOT NULL AUTO_INCREMENT,
  `comment_date` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `description` varchar(1000) DEFAULT NULL,
   `created_by_id` int(11) REFERENCES ticket_user,
  PRIMARY KEY (`comments_id`)
) ENGINE=MyISAM AUTO_INCREMENT=33 DEFAULT CHARSET=utf8;

INSERT INTO `ticket_comments` VALUES (1,'2021-08-11 18:30:00','test',1);



CREATE TABLE `ticket_ticket_comments` (
  `ticket_id` int(11) NOT NULL REFERENCES ticket_ticket,
  `comments_id` int(11) NOT NULL REFERENCES ticket_comments
) ENGINE=MyISAM DEFAULT CHARSET=utf8;

CREATE TABLE `ticket_image_model` (
  `image_model_id` int(11) NOT NULL AUTO_INCREMENT,
  `mimetype` varchar(255) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `pic` blob,
  `created_by_id` int(11) DEFAULT NULL REFERENCES ticket_user,
  PRIMARY KEY (`image_model_id`)
) ENGINE=MyISAM AUTO_INCREMENT=20 DEFAULT CHARSET=utf8;




CREATE TABLE `ticket_image_ids` (
  `ticket_id` int(11) NOT NULL REFERENCES ticket_ticket,
  `image_model_id` int(11) NOT NULL REFERENCES ticket_image_model
) ENGINE=MyISAM DEFAULT CHARSET=utf8;


INSERT INTO `ticket_ticket_comments` VALUES (1,1);


