-- Optional demonstration records for ScholarshipSync.
-- Run schema.sql first, then import this file.
USE scholarshipsync;

INSERT INTO users(user_id,full_name,email,password_hash,role) VALUES
('04072413020','Laiba Iftikhar','laiba.iftikhar@student.qau.edu.pk','PBKDF2_SHA256:120000:kujE1/Pzk3+9w0tsNDZZ/Q==:FMbo4oJ6EANSYn1Wmuvr0i8YWuM2kyQ6vFWtGyCqkOc=','STUDENT'),
('04072413040','Fajar Naeem Rana','fajar.naeem@student.qau.edu.pk','PBKDF2_SHA256:120000:3t59vvhiO0yJrdQKNs+XDg==:67LcDuCQJzovBF3/h1QcyttGXw6g5I9heyLtQv5/zko=','STUDENT'),
('04072413055','Ayesha Khan','ayesha.khan@student.qau.edu.pk','PBKDF2_SHA256:120000:eC8h9Pk3YOLTCucO14n7Fg==:AdkVLXlT6z4k/HNT9ON+lZe8YI/IroWgh/jtULb20Kk=','STUDENT'),
('04072413061','Bilal Ahmed','bilal.ahmed@student.qau.edu.pk','PBKDF2_SHA256:120000:zgWN4XaMICKODjKKw64XGw==:WYF/i0QsV/uuWiCZwtYkK4IAqVdvo0WEYgRmPdFnSus=','STUDENT'),
('admin','System Admin','admin@qau.edu.pk','PBKDF2_SHA256:120000:Pk563dYQRS/tREe5OMxOtQ==:KpwALIfnF7H81HVJV6y+Q5HifcjgfrChRT3RoH0XN9A=','ADMIN'),
('committee','Committee Member','committee@qau.edu.pk','PBKDF2_SHA256:120000:/r7h245prbkIn2nyWi70yA==:L91hpzgSJPvd0T/uYQSh1TQ/ViZKsY3hlhCbsXambxU=','COMMITTEE'),
('marketing','Marketing Officer','marketing@qau.edu.pk','PBKDF2_SHA256:120000:Gf5H1HkewTDmHTTHcjlipA==:kb6vT1MNb1/AVToxWPnR2iZcXWJ3UnKLSsbXZChiQIk=','MARKETING');

INSERT INTO students(user_id,academic_program,current_cgpa,family_income,scholarship_status) VALUES
('04072413020','BS Computer Science',3.80,40000,'NONE'),('04072413040','BS Computer Science',3.00,30000,'NONE'),('04072413055','BS Mathematics',3.40,25000,'APPROVED'),('04072413061','BS Computer Science',3.70,55000,'NONE');

INSERT INTO staff(user_id,designation) VALUES ('admin','System Administrator'),('committee','Scholarship Committee Member'),('marketing','Marketing Officer');

INSERT INTO scholarships(scholarship_id,title,description,category,academic_program,amount,seats,application_deadline,source_portal) VALUES
('SCH-001','HEC Need-Based Scholarship','Financial support for Computer Science students with limited family income.','Need-Based','BS Computer Science',60000,10,DATE_ADD(CURDATE(),INTERVAL 30 DAY),'HEC'),
('SCH-002','Merit Excellence Award','Awarded to the top-performing Computer Science students.','Merit-Based','BS Computer Science',80000,5,DATE_ADD(CURDATE(),INTERVAL 20 DAY),NULL),
('SCH-003','PEEF Need-Based Scholarship','Support for Mathematics students from low-income families.','Need-Based','BS Mathematics',50000,8,DATE_ADD(CURDATE(),INTERVAL 25 DAY),'PEEF'),
('SCH-004','Vice Chancellor Merit Scholarship','Merit scholarship for Physics students.','Merit-Based','BS Physics',70000,3,DATE_ADD(CURDATE(),INTERVAL 5 DAY),NULL),
('SCH-005','Alumni Support Scholarship','Funded by alumni to support Economics students.','Need-Based','BS Economics',45000,6,DATE_ADD(CURDATE(),INTERVAL 40 DAY),NULL),
('SCH-006','Dean''s Merit Scholarship','Recognises outstanding Mathematics students.','Merit-Based','BS Mathematics',65000,4,DATE_ADD(CURDATE(),INTERVAL 35 DAY),NULL);

INSERT INTO eligibility_criteria(scholarship_id,is_defined,min_cgpa,max_family_income) VALUES
('SCH-001',1,2.00,50000),('SCH-002',1,3.50,NULL),('SCH-003',1,2.00,40000),('SCH-004',1,3.70,NULL),('SCH-005',0,0.00,NULL),('SCH-006',1,3.00,NULL);

INSERT INTO eligibility_required_documents(criteria_id,document_type)
SELECT criteria_id,'Transcript' FROM eligibility_criteria WHERE scholarship_id IN ('SCH-001','SCH-002','SCH-003','SCH-004','SCH-006')
UNION ALL SELECT criteria_id,'CNIC / B-Form' FROM eligibility_criteria WHERE scholarship_id IN ('SCH-001','SCH-002','SCH-003','SCH-004','SCH-006')
UNION ALL SELECT criteria_id,'Income Certificate' FROM eligibility_criteria WHERE scholarship_id IN ('SCH-001','SCH-003');

INSERT INTO advertisements(advertisement_id,scholarship_id,advertisement_text,is_published,created_by,published_at) VALUES
('ADV-001','SCH-001','Apply now for the HEC Need-Based Scholarship. Upload your documents before the deadline.',1,'marketing',NOW()),
('ADV-002','SCH-002','Top Computer Science students are invited to apply for the Merit Excellence Award.',1,'marketing',NOW()),
('ADV-003','SCH-003','PEEF is offering support to Mathematics students. Apply before the last date.',1,'marketing',NOW()),
('ADV-004','SCH-004','Vice Chancellor Merit Scholarship for Physics students.',1,'marketing',NOW());

INSERT INTO applications(application_id,student_id,scholarship_id,contact_number,personal_statement,cgpa_at_application,family_income_at_application,submitted_date,status,remarks) VALUES
('APP-1001','04072413040','SCH-001','03001234567','I would be grateful for the opportunity to continue my studies.',3.00,30000,DATE_SUB(CURDATE(),INTERVAL 6 DAY),'PENDING',NULL),
('APP-1002','04072413020','SCH-002','03001234567','I would be grateful for the opportunity to continue my studies.',3.80,40000,DATE_SUB(CURDATE(),INTERVAL 4 DAY),'PENDING',NULL),
('APP-1003','04072413055','SCH-003','03001234567','I would be grateful for the opportunity to continue my studies.',3.40,25000,DATE_SUB(CURDATE(),INTERVAL 15 DAY),'APPROVED','Approved in demonstration data.'),
('APP-1004','04072413055','SCH-006','03001234567','I would be grateful for the opportunity to continue my studies.',3.40,25000,DATE_SUB(CURDATE(),INTERVAL 10 DAY),'SHORTLISTED',NULL),
('APP-1005','04072413061','SCH-002','03001234567','I would be grateful for the opportunity to continue my studies.',3.70,55000,DATE_SUB(CURDATE(),INTERVAL 8 DAY),'SHORTLISTED',NULL);

INSERT INTO submitted_documents(application_id,document_type,file_name,verification_status) VALUES
('APP-1001','Transcript','fajar_transcript.pdf','Verified'),('APP-1001','CNIC / B-Form','fajar_cnic.jpg','Verified'),('APP-1001','Income Certificate','fajar_income.pdf','Verified'),
('APP-1002','Transcript','laiba_transcript.pdf','Pending'),('APP-1002','CNIC / B-Form','laiba_cnic.jpg','Pending'),
('APP-1003','Transcript','ayesha_transcript.pdf','Verified'),('APP-1003','CNIC / B-Form','ayesha_cnic.jpg','Verified'),('APP-1003','Income Certificate','ayesha_income.pdf','Verified'),
('APP-1004','Transcript','ayesha_transcript.pdf','Verified'),('APP-1004','CNIC / B-Form','ayesha_cnic.jpg','Verified'),
('APP-1005','Transcript','bilal_transcript.pdf','Verified'),('APP-1005','CNIC / B-Form','bilal_cnic.jpg','Verified');

INSERT INTO approved_scholarships(application_id,student_id,scholarship_id,approval_date,approved_by) VALUES ('APP-1003','04072413055','SCH-003',CURDATE(),'committee');
INSERT INTO application_status_history(application_id,old_status,new_status,changed_by,remarks) VALUES ('APP-1003','SHORTLISTED','APPROVED','committee','Approved in demonstration data.');
