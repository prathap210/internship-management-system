-- =====================================================
-- INTERNSHIP MANAGEMENT SYSTEM - DATABASE SCHEMA
-- =====================================================

-- =====================================================
-- 1. USERS TABLE
-- =====================================================
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL CHECK (role IN ('STUDENT', 'EMPLOYER', 'ADMIN')),
    active BOOLEAN DEFAULT TRUE,
    portfolio_link VARCHAR(255),
    phone VARCHAR(20),
    company_name VARCHAR(100),
    company_website VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email),
    INDEX idx_users_email (email),
    INDEX idx_users_role (role)
);

-- =====================================================
-- 2. JOBS TABLE
-- =====================================================
CREATE TABLE jobs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description LONGTEXT NOT NULL,
    skills VARCHAR(500) NOT NULL,
    stipend DOUBLE NOT NULL,
    duration VARCHAR(50) NOT NULL,
    location VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL CHECK (type IN ('REMOTE', 'ONSITE', 'HYBRID')),
    active BOOLEAN DEFAULT TRUE,
    posted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    employer_id BIGINT NOT NULL,
    CONSTRAINT fk_jobs_employer FOREIGN KEY (employer_id) REFERENCES users(id),
    INDEX idx_jobs_employer_id (employer_id),
    INDEX idx_jobs_type (type),
    INDEX idx_jobs_location (location),
    INDEX idx_jobs_active (active),
    FULLTEXT INDEX ft_jobs_title_description (title, description)
);

-- =====================================================
-- 3. APPLICATIONS TABLE
-- =====================================================
CREATE TABLE applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'APPLIED' CHECK (status IN ('APPLIED', 'SHORTLISTED', 'REJECTED', 'UNDER_REVIEW')),
    applied_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cover_letter LONGTEXT,
    CONSTRAINT fk_applications_student FOREIGN KEY (student_id) REFERENCES users(id),
    CONSTRAINT fk_applications_job FOREIGN KEY (job_id) REFERENCES jobs(id),
    CONSTRAINT uk_applications_student_job UNIQUE (student_id, job_id),
    INDEX idx_applications_student_id (student_id),
    INDEX idx_applications_job_id (job_id),
    INDEX idx_applications_status (status)
);

-- =====================================================
-- 4. RESUMES TABLE
-- =====================================================
CREATE TABLE resumes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    file_path VARCHAR(255) NOT NULL,
    file_name VARCHAR(255),
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_resumes_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_resumes_user_id (user_id)
);

-- =====================================================
-- 5. BOOKMARKS TABLE
-- =====================================================
CREATE TABLE bookmarks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    job_id BIGINT NOT NULL,
    saved_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bookmarks_student FOREIGN KEY (student_id) REFERENCES users(id),
    CONSTRAINT fk_bookmarks_job FOREIGN KEY (job_id) REFERENCES jobs(id),
    CONSTRAINT uk_bookmarks_student_job UNIQUE (student_id, job_id),
    INDEX idx_bookmarks_student_id (student_id),
    INDEX idx_bookmarks_job_id (job_id)
);

-- =====================================================
-- 6. NOTIFICATIONS TABLE
-- =====================================================
CREATE TABLE notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    message LONGTEXT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'UNREAD' CHECK (status IN ('READ', 'UNREAD')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_notifications_user_id (user_id),
    INDEX idx_notifications_status (status)
);

-- =====================================================
-- SAMPLE DATA - INSERT STATEMENTS
-- =====================================================

-- =====================================================
-- Insert Sample Users
-- =====================================================

-- Admin User
INSERT INTO users (name, email, password, role, active, created_at) VALUES
('Admin User', 'admin@internship.com', '$2a$10$slYQmyNdGzin7olVN3p5be4DlH.PKZbv5H8KnzzVgXXbVxzy5QCLM', 'ADMIN', TRUE, NOW());

-- Sample Employers
INSERT INTO users (name, email, password, role, active, phone, company_name, company_website, created_at) VALUES
('Google Inc', 'recruiter@google.com', '$2a$10$slYQmyNdGzin7olVN3p5be4DlH.PKZbv5H8KnzzVgXXbVxzy5QCLM', 'EMPLOYER', TRUE, '1-800-GOOGLE', 'Google LLC', 'https://www.google.com', NOW()),
('Microsoft', 'hr@microsoft.com', '$2a$10$slYQmyNdGzin7olVN3p5be4DlH.PKZbv5H8KnzzVgXXbVxzy5QCLM', 'EMPLOYER', TRUE, '1-800-MICROSOFT', 'Microsoft Corporation', 'https://www.microsoft.com', NOW()),
('Amazon', 'careers@amazon.com', '$2a$10$slYQmyNdGzin7olVN3p5be4DlH.PKZbv5H8KnzzVgXXbVxzy5QCLM', 'EMPLOYER', TRUE, '1-888-AMAZON', 'Amazon.com Inc', 'https://www.amazon.com', NOW());

-- Sample Students
INSERT INTO users (name, email, password, role, active, portfolio_link, phone, created_at) VALUES
('John Doe', 'john.doe@student.com', '$2a$10$slYQmyNdGzin7olVN3p5be4DlH.PKZbv5H8KnzzVgXXbVxzy5QCLM', 'STUDENT', TRUE, 'https://johndoe.dev', '9876543210', NOW()),
('Jane Smith', 'jane.smith@student.com', '$2a$10$slYQmyNdGzin7olVN3p5be4DlH.PKZbv5H8KnzzVgXXbVxzy5QCLM', 'STUDENT', TRUE, 'https://janesmith.dev', '9876543211', NOW()),
('Mike Johnson', 'mike.johnson@student.com', '$2a$10$slYQmyNdGzin7olVN3p5be4DlH.PKZbv5H8KnzzVgXXbVxzy5QCLM', 'STUDENT', TRUE, 'https://mikejohnson.dev', '9876543212', NOW()),
('Sarah Williams', 'sarah.williams@student.com', '$2a$10$slYQmyNdGzin7olVN3p5be4DlH.PKZbv5H8KnzzVgXXbVxzy5QCLM', 'STUDENT', TRUE, 'https://sarahwilliams.dev', '9876543213', NOW());

-- =====================================================
-- Insert Sample Jobs
-- =====================================================

INSERT INTO jobs (title, description, skills, stipend, duration, location, type, active, posted_at, employer_id) VALUES
('Software Engineer Intern', 'Join our engineering team and work on cutting-edge technologies', 'Java, Spring Boot, MySQL, REST API', 50000.0, '3-6 months', 'Bangalore', 'HYBRID', TRUE, NOW(), 2),
('Frontend Developer Intern', 'Build amazing UI/UX for our web applications', 'React, JavaScript, HTML, CSS, Redux', 40000.0, '2-4 months', 'Remote', 'REMOTE', TRUE, NOW(), 3),
('Data Science Intern', 'Work with big data and machine learning models', 'Python, Machine Learning, SQL, TensorFlow', 55000.0, '3-6 months', 'Seattle', 'ONSITE', TRUE, NOW(), 4),
('Full Stack Developer Intern', 'Develop both frontend and backend components', 'Java, Spring Boot, React, MySQL, Docker', 52000.0, '4-6 months', 'Pune', 'HYBRID', TRUE, NOW(), 2),
('DevOps Engineer Intern', 'Manage cloud infrastructure and deployment pipelines', 'AWS, Docker, Kubernetes, CI/CD, Linux', 48000.0, '3-6 months', 'Remote', 'REMOTE', TRUE, NOW(), 3);

-- =====================================================
-- Insert Sample Applications
-- =====================================================

INSERT INTO applications (student_id, job_id, status, applied_date, cover_letter) VALUES
(5, 1, 'APPLIED', NOW(), 'I am very interested in this Software Engineer position at Google.'),
(5, 2, 'SHORTLISTED', DATE_SUB(NOW(), INTERVAL 5 DAY), 'I have strong experience with React and modern JavaScript.'),
(6, 1, 'UNDER_REVIEW', DATE_SUB(NOW(), INTERVAL 3 DAY), 'Excited to apply for this opportunity.'),
(6, 3, 'APPLIED', NOW(), 'Data science is my passion.'),
(7, 2, 'REJECTED', DATE_SUB(NOW(), INTERVAL 10 DAY), 'Interested in frontend development role.'),
(7, 4, 'APPLIED', NOW(), 'Full stack development is my expertise.'),
(8, 3, 'SHORTLISTED', DATE_SUB(NOW(), INTERVAL 7 DAY), 'Looking forward to working with your team.'),
(8, 5, 'APPLIED', NOW(), 'DevOps experience with AWS and Kubernetes.');

-- =====================================================
-- Insert Sample Bookmarks
-- =====================================================

INSERT INTO bookmarks (student_id, job_id, saved_at) VALUES
(5, 3, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(5, 4, NOW()),
(6, 2, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(7, 1, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(8, 4, NOW());

-- =====================================================
-- Insert Sample Resumes
-- =====================================================

INSERT INTO resumes (user_id, file_path, file_name, uploaded_at) VALUES
(5, '/uploads/resumes/john_doe_resume.pdf', 'john_doe_resume.pdf', NOW()),
(6, '/uploads/resumes/jane_smith_resume.pdf', 'jane_smith_resume.pdf', DATE_SUB(NOW(), INTERVAL 10 DAY)),
(7, '/uploads/resumes/mike_johnson_resume.pdf', 'mike_johnson_resume.pdf', DATE_SUB(NOW(), INTERVAL 20 DAY)),
(8, '/uploads/resumes/sarah_williams_resume.pdf', 'sarah_williams_resume.pdf', DATE_SUB(NOW(), INTERVAL 5 DAY));

-- =====================================================
-- Insert Sample Notifications
-- =====================================================

INSERT INTO notifications (user_id, message, status, created_at) VALUES
(5, 'Your application for Software Engineer Intern has been shortlisted!', 'UNREAD', NOW()),
(5, 'New job matching your profile: Data Science Intern', 'READ', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(6, 'Interview scheduled for Software Engineer Intern position', 'UNREAD', NOW()),
(7, 'Your application has been rejected', 'READ', DATE_SUB(NOW(), INTERVAL 8 DAY)),
(8, 'Congratulations! You have been selected for Data Science Intern', 'READ', DATE_SUB(NOW(), INTERVAL 3 DAY));

-- =====================================================
-- USEFUL QUERIES - SELECT STATEMENTS
-- =====================================================

-- =====================================================
-- 1. STUDENT QUERIES
-- =====================================================

-- Get all available jobs
-- SELECT * FROM jobs WHERE active = TRUE ORDER BY posted_at DESC;

-- Get jobs with specific location
-- SELECT * FROM jobs WHERE active = TRUE AND location = 'Bangalore' ORDER BY posted_at DESC;

-- Get jobs by type (Remote, Onsite, Hybrid)
-- SELECT * FROM jobs WHERE active = TRUE AND type = 'REMOTE' ORDER BY posted_at DESC;

-- Get jobs by salary range
-- SELECT * FROM jobs WHERE active = TRUE AND stipend BETWEEN 40000 AND 60000 ORDER BY stipend DESC;

-- Search jobs by keywords
-- SELECT * FROM jobs WHERE active = TRUE AND MATCH(title, description) AGAINST('developer' IN BOOLEAN MODE);

-- Get student's applications with job details
-- SELECT a.id, u.name AS student, j.title AS job_title, a.status, a.applied_date 
-- FROM applications a
-- JOIN users u ON a.student_id = u.id
-- JOIN jobs j ON a.job_id = j.id
-- WHERE a.student_id = 5;

-- Get student's bookmarked jobs
-- SELECT j.*, b.saved_at 
-- FROM bookmarks b
-- JOIN jobs j ON b.job_id = j.id
-- WHERE b.student_id = 5 AND j.active = TRUE;

-- Get student's resume
-- SELECT * FROM resumes WHERE user_id = 5;

-- Get student notifications
-- SELECT * FROM notifications WHERE user_id = 5 ORDER BY created_at DESC;

-- Count applications by status
-- SELECT status, COUNT(*) as count FROM applications WHERE student_id = 5 GROUP BY status;

-- Get applications with rejection status
-- SELECT a.id, j.title, a.applied_date FROM applications a 
-- JOIN jobs j ON a.job_id = j.id 
-- WHERE a.student_id = 5 AND a.status = 'REJECTED';

-- =====================================================
-- 2. EMPLOYER QUERIES
-- =====================================================

-- Get all jobs posted by an employer
-- SELECT * FROM jobs WHERE employer_id = 2 ORDER BY posted_at DESC;

-- Get all applications for employer's jobs
-- SELECT a.id, u.name AS student_email, j.title AS job_title, a.status, a.applied_date
-- FROM applications a
-- JOIN users u ON a.student_id = u.id
-- JOIN jobs j ON a.job_id = j.id
-- WHERE j.employer_id = 2
-- ORDER BY a.applied_date DESC;

-- Get applications for a specific job
-- SELECT a.id, u.name, u.email, a.status, a.applied_date, a.cover_letter
-- FROM applications a
-- JOIN users u ON a.student_id = u.id
-- WHERE a.job_id = 1
-- ORDER BY a.applied_date DESC;

-- Get shortlisted candidates for a job
-- SELECT u.id, u.name, u.email, u.portfolio_link, u.phone
-- FROM applications a
-- JOIN users u ON a.student_id = u.id
-- WHERE a.job_id = 1 AND a.status = 'SHORTLISTED';

-- Get application count by status
-- SELECT a.status, COUNT(*) as count
-- FROM applications a
-- JOIN jobs j ON a.job_id = j.id
-- WHERE j.employer_id = 2
-- GROUP BY a.status;

-- Get total applications received
-- SELECT COUNT(*) as total_applications
-- FROM applications a
-- JOIN jobs j ON a.job_id = j.id
-- WHERE j.employer_id = 2;

-- Get job statistics
-- SELECT j.title, COUNT(a.id) as total_applications, 
--        SUM(CASE WHEN a.status = 'SHORTLISTED' THEN 1 ELSE 0 END) as shortlisted,
--        SUM(CASE WHEN a.status = 'REJECTED' THEN 1 ELSE 0 END) as rejected
-- FROM jobs j
-- LEFT JOIN applications a ON j.id = a.job_id
-- WHERE j.employer_id = 2
-- GROUP BY j.id, j.title;

-- Get jobs with most bookmarks
-- SELECT j.id, j.title, COUNT(b.id) as bookmark_count
-- FROM jobs j
-- LEFT JOIN bookmarks b ON j.id = b.job_id
-- WHERE j.employer_id = 2
-- GROUP BY j.id, j.title
-- ORDER BY bookmark_count DESC;

-- =====================================================
-- 3. ADMIN QUERIES
-- =====================================================

-- Get all users
-- SELECT * FROM users ORDER BY created_at DESC;

-- Get user count by role
-- SELECT role, COUNT(*) as count FROM users GROUP BY role;

-- Get all jobs with employer details
-- SELECT j.*, u.name AS employer_name, u.email AS employer_email
-- FROM jobs j
-- JOIN users u ON j.employer_id = u.id
-- ORDER BY j.posted_at DESC;

-- Get total statistics
-- SELECT 
--     (SELECT COUNT(*) FROM users WHERE role = 'STUDENT') as total_students,
--     (SELECT COUNT(*) FROM users WHERE role = 'EMPLOYER') as total_employers,
--     (SELECT COUNT(*) FROM jobs WHERE active = TRUE) as active_jobs,
--     (SELECT COUNT(*) FROM applications) as total_applications;

-- Get active users (with recent activity)
-- SELECT DISTINCT u.* FROM users u
-- LEFT JOIN applications a ON u.id = a.student_id OR u.id IN (SELECT employer_id FROM jobs WHERE employer_id = u.id)
-- WHERE DATE(a.applied_date) >= DATE_SUB(CURDATE(), INTERVAL 30 DAY);

-- Deactivate inactive users (no activity for 90 days)
-- UPDATE users SET active = FALSE 
-- WHERE id NOT IN (
--     SELECT DISTINCT student_id FROM applications WHERE applied_date >= DATE_SUB(NOW(), INTERVAL 90 DAY)
-- ) AND id NOT IN (
--     SELECT DISTINCT employer_id FROM jobs WHERE posted_at >= DATE_SUB(NOW(), INTERVAL 90 DAY)
-- ) AND role IN ('STUDENT', 'EMPLOYER');

-- Get user registration trend (by month)
-- SELECT DATE_FORMAT(created_at, '%Y-%m') as month, role, COUNT(*) as count
-- FROM users
-- GROUP BY month, role
-- ORDER BY month DESC;

-- =====================================================
-- 4. ANALYTICS QUERIES
-- =====================================================

-- Get average stipend by job type
-- SELECT type, ROUND(AVG(stipend), 2) as avg_stipend, COUNT(*) as job_count
-- FROM jobs
-- WHERE active = TRUE
-- GROUP BY type;

-- Get top 10 most applied jobs
-- SELECT j.id, j.title, COUNT(a.id) as application_count
-- FROM jobs j
-- LEFT JOIN applications a ON j.id = a.job_id
-- WHERE j.active = TRUE
-- GROUP BY j.id, j.title
-- ORDER BY application_count DESC
-- LIMIT 10;

-- Get top locations with most jobs
-- SELECT location, COUNT(*) as job_count, ROUND(AVG(stipend), 2) as avg_stipend
-- FROM jobs
-- WHERE active = TRUE
-- GROUP BY location
-- ORDER BY job_count DESC
-- LIMIT 10;

-- Get most demanded skills
-- SELECT 
--     TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(skills, ',', numbers.n), ',', -1)) as skill,
--     COUNT(*) as count
-- FROM jobs,
-- (SELECT 1 n UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5) numbers
-- WHERE CHAR_LENGTH(skills) - CHAR_LENGTH(REPLACE(skills, ',', '')) >= numbers.n - 1
-- AND active = TRUE
-- GROUP BY skill
-- ORDER BY count DESC;

-- Get application success rate
-- SELECT 
--     ROUND(COUNT(CASE WHEN status IN ('SHORTLISTED', 'SELECTED') THEN 1 END) / COUNT(*) * 100, 2) as success_rate,
--     COUNT(*) as total_applications
-- FROM applications;

-- Get application conversion funnel
-- SELECT 
--     'APPLIED' as status, COUNT(*) as count FROM applications WHERE status = 'APPLIED'
-- UNION ALL
-- SELECT 'SHORTLISTED', COUNT(*) FROM applications WHERE status = 'SHORTLISTED'
-- UNION ALL
-- SELECT 'REJECTED', COUNT(*) FROM applications WHERE status = 'REJECTED'
-- UNION ALL
-- SELECT 'UNDER_REVIEW', COUNT(*) FROM applications WHERE status = 'UNDER_REVIEW';

-- Get students with most applications
-- SELECT u.id, u.name, u.email, COUNT(a.id) as application_count
-- FROM users u
-- LEFT JOIN applications a ON u.id = a.student_id
-- WHERE u.role = 'STUDENT'
-- GROUP BY u.id, u.name, u.email
-- ORDER BY application_count DESC
-- LIMIT 10;

-- Get employers with most job postings
-- SELECT u.id, u.name, u.company_name, COUNT(j.id) as job_count
-- FROM users u
-- LEFT JOIN jobs j ON u.id = j.employer_id
-- WHERE u.role = 'EMPLOYER'
-- GROUP BY u.id, u.name, u.company_name
-- ORDER BY job_count DESC
-- LIMIT 10;

-- =====================================================
-- 5. MAINTENANCE QUERIES
-- =====================================================

-- Delete duplicate bookmarks (if any)
-- DELETE b1 FROM bookmarks b1
-- INNER JOIN bookmarks b2 
-- WHERE b1.id > b2.id AND b1.student_id = b2.student_id AND b1.job_id = b2.job_id;

-- Archive old completed applications (older than 1 year)
-- UPDATE applications SET status = 'ARCHIVED' 
-- WHERE applied_date < DATE_SUB(NOW(), INTERVAL 1 YEAR) AND status = 'REJECTED';

-- Clean up expired jobs (no applications in 6 months)
-- UPDATE jobs SET active = FALSE
-- WHERE id NOT IN (
--     SELECT DISTINCT job_id FROM applications 
--     WHERE applied_date >= DATE_SUB(NOW(), INTERVAL 6 MONTH)
-- ) AND active = TRUE;

-- Get jobs without any applications
-- SELECT j.id, j.title, j.posted_at FROM jobs j
-- LEFT JOIN applications a ON j.id = a.job_id
-- WHERE a.id IS NULL AND j.active = TRUE;

-- Get unread notifications count per user
-- SELECT user_id, COUNT(*) as unread_count
-- FROM notifications
-- WHERE status = 'UNREAD'
-- GROUP BY user_id;

-- Mark all notifications as read for a user
-- UPDATE notifications SET status = 'READ' WHERE user_id = 5 AND status = 'UNREAD';

-- Delete old notifications (older than 1 year)
-- DELETE FROM notifications WHERE created_at < DATE_SUB(NOW(), INTERVAL 1 YEAR);

-- Get database size
-- SELECT 
--     table_name,
--     ROUND((data_length + index_length) / 1024 / 1024, 2) AS size_mb
-- FROM information_schema.TABLES
-- WHERE table_schema = 'internship_db'
-- ORDER BY (data_length + index_length) DESC;

-- =====================================================
-- END OF DATABASE SCHEMA AND QUERIES
-- =====================================================
