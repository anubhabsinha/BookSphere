-- ============================================================
--  BookSphere — Idempotent Seed Script
--
--  Safe to run multiple times: truncates all sample-data tables
--  first, then re-inserts clean data.
--
--  The `users` table is intentionally NOT truncated — the admin
--  account created by DataInitializer must survive re-seeding.
--
--  Controlled by: seed.data.enabled=true in application.properties
-- ============================================================

-- ──────────────────────────────────────────
--  TRUNCATE  (reverse dependency order)
--  FK checks are disabled for the duration so the order of
--  TRUNCATE statements does not matter, but keeping reverse
--  order is good documentation of the dependency chain.
-- ──────────────────────────────────────────
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE borrow_records;
TRUNCATE TABLE book_categories;
TRUNCATE TABLE books;
TRUNCATE TABLE students;
TRUNCATE TABLE categories;
TRUNCATE TABLE authors;
SET FOREIGN_KEY_CHECKS = 1;

-- ──────────────────────────────────────────
--  AUTHORS  (20 rows)
-- ──────────────────────────────────────────
INSERT INTO authors (id, name, biography) VALUES
(1,  'Robert C. Martin',    'Robert Cecil Martin, known as "Uncle Bob", is an American software engineer and author renowned for promoting clean code and SOLID principles.'),
(2,  'Martin Fowler',       'British software developer and author, a pioneer in agile methods, refactoring, and enterprise application patterns.'),
(3,  'Joshua Bloch',        'Former principal engineer at Sun Microsystems and Google, best known for writing "Effective Java", one of the most influential Java books.'),
(4,  'Gang of Four',        'Erich Gamma, Richard Helm, Ralph Johnson, and John Vlissides — authors of the seminal Design Patterns book.'),
(5,  'Donald Knuth',        'American computer scientist and Professor Emeritus at Stanford, known for "The Art of Computer Programming" series.'),
(6,  'Andrew Hunt',         'Andrew Hunt and David Thomas co-authored "The Pragmatic Programmer", one of the best-selling programming books of all time.'),
(7,  'Linus Torvalds',      'Creator of the Linux kernel and Git version-control system. Subject of several authoritative biographies.'),
(8,  'Eric Evans',          'Software design expert and author of "Domain-Driven Design", which defined modern DDD vocabulary and patterns.'),
(9,  'Brian Goetz',         'Principal Java Language Architect at Oracle and lead author of "Java Concurrency in Practice".'),
(10, 'Bruce Eckel',         'American author and computer programmer who wrote "Thinking in Java" and "Thinking in C++", popular university textbooks.'),
(11, 'Herbert Schildt',     'American author of numerous programming books covering Java, C, C++, and C#; widely used in university curricula.'),
(12, 'James Gosling',       'Creator of the Java programming language and co-author of "The Java Programming Language".'),
(13, 'Kathy Sierra',        'Author of the popular "Head First" series of technical books, known for their unique, engaging visual style.'),
(14, 'Craig Walls',         'Spring Framework expert and author of "Spring in Action", the definitive guide to Spring development.'),
(15, 'Rod Johnson',         'Creator of the Spring Framework and author of "Expert One-on-One J2EE Design and Development".'),
(16, 'Cay Horstmann',       'Author of "Core Java" series and computer science professor, widely used in university Java courses.'),
(17, 'Thomas Cormen',       'Professor at Dartmouth College and co-author of "Introduction to Algorithms" (CLRS), the gold-standard algorithms textbook.'),
(18, 'Michael T. Goodrich', 'Professor at UC Irvine, co-author of "Data Structures and Algorithms in Java", popular in CS curricula.'),
(19, 'Frederick Brooks',    'Computer architect and manager known for "The Mythical Man-Month", essays on software engineering.'),
(20, 'Steve McConnell',     'Software engineer and author of "Code Complete", a comprehensive manual of software construction.');

-- ──────────────────────────────────────────
--  CATEGORIES  (12 rows)
-- ──────────────────────────────────────────
INSERT INTO categories (id, name) VALUES
(1,  'Software Engineering'),
(2,  'Java Programming'),
(3,  'Design Patterns'),
(4,  'Algorithms & Data Structures'),
(5,  'Computer Architecture'),
(6,  'Web Development'),
(7,  'Database Systems'),
(8,  'Operating Systems'),
(9,  'Agile & Project Management'),
(10, 'Computer Science Theory'),
(11, 'Clean Code & Best Practices'),
(12, 'Spring Framework');

-- ──────────────────────────────────────────
--  BOOKS  (25 rows)
-- ──────────────────────────────────────────
INSERT INTO books (id, title, isbn, publish_year, total_copies, available_copies, author_id) VALUES
(1,  'Clean Code: A Handbook of Agile Software Craftsmanship',           '9780132350884', 2008, 5, 3, 1),
(2,  'The Clean Coder: A Code of Conduct for Professional Programmers',  '9780137081073', 2011, 4, 4, 1),
(3,  'Clean Architecture: A Craftsman''s Guide to Software Structure',   '9780134494166', 2017, 4, 2, 1),
(4,  'Refactoring: Improving the Design of Existing Code',               '9780201485677', 1999, 3, 3, 2),
(5,  'Patterns of Enterprise Application Architecture',                  '9780321127426', 2002, 3, 1, 2),
(6,  'Effective Java (3rd Edition)',                                      '9780134685991', 2018, 6, 4, 3),
(7,  'Design Patterns: Elements of Reusable Object-Oriented Software',   '9780201633610', 1994, 5, 5, 4),
(8,  'The Art of Computer Programming Vol. 1',                           '9780201896831', 1997, 2, 2, 5),
(9,  'The Pragmatic Programmer',                                         '9780135957059', 2019, 5, 3, 6),
(10, 'Domain-Driven Design: Tackling Complexity in the Heart of Software','9780321125217', 2003, 3, 0, 8),
(11, 'Java Concurrency in Practice',                                     '9780321349606', 2006, 4, 2, 9),
(12, 'Thinking in Java (4th Edition)',                                   '9780131872486', 2006, 4, 4, 10),
(13, 'Java: The Complete Reference (12th Edition)',                      '9781260463422', 2021, 6, 5, 11),
(14, 'Head First Java (3rd Edition)',                                    '9781491910771', 2022, 5, 3, 13),
(15, 'Head First Design Patterns',                                       '9781492078005', 2020, 4, 4, 13),
(16, 'Spring in Action (6th Edition)',                                   '9781617297571', 2022, 5, 2, 14),
(17, 'Expert One-on-One J2EE Design and Development',                   '9780764543852', 2002, 2, 2, 15),
(18, 'Core Java Vol. I — Fundamentals (12th Edition)',                   '9780137673629', 2022, 6, 6, 16),
(19, 'Core Java Vol. II — Advanced Features',                           '9780135240427', 2022, 4, 4, 16),
(20, 'Introduction to Algorithms (4th Edition)',                         '9780262046305', 2022, 4, 2, 17),
(21, 'Data Structures and Algorithms in Java',                           '9781118771334', 2014, 3, 3, 18),
(22, 'The Mythical Man-Month',                                           '9780201835953', 1995, 3, 3, 19),
(23, 'Code Complete (2nd Edition)',                                      '9780735619678', 2004, 4, 1, 20),
(24, 'Java Persistence with Hibernate',                                  '9781617290459', 2015, 3, 3, NULL),
(25, 'RESTful Web Services with Spring',                                 '9781484220498', 2017, 3, 3, 14);

-- ──────────────────────────────────────────
--  BOOK ↔ CATEGORY  (many-to-many, ~45 rows)
-- ──────────────────────────────────────────
INSERT INTO book_categories (book_id, category_id) VALUES
(1,  11), (1,  1),
(2,  11), (2,  9),
(3,  11), (3,  1),
(4,  11), (4,  1),
(5,  1),  (5,  7),
(6,  2),  (6,  11),
(7,  3),  (7,  1),
(8,  4),  (8,  10),
(9,  1),  (9,  11),
(10, 1),  (10, 3),
(11, 2),  (11, 1),
(12, 2),
(13, 2),
(14, 2),  (14, 11),
(15, 3),  (15, 2),
(16, 6),  (16, 12),
(17, 6),  (17, 12),
(18, 2),
(19, 2),
(20, 4),  (20, 10),
(21, 4),  (21, 2),
(22, 9),  (22, 1),
(23, 1),  (23, 11),
(24, 7),  (24, 12),
(25, 6),  (25, 12);

-- ──────────────────────────────────────────
--  STUDENTS  (30 rows)
-- ──────────────────────────────────────────
INSERT INTO students (id, first_name, last_name, email, phone, department, enrollment_date, gpa) VALUES
(1,  'Aarav',    'Sharma',     'aarav.sharma@university.edu',     '9810001001', 'Computer Science',        '2022-08-01', 3.85),
(2,  'Priya',    'Mehta',      'priya.mehta@university.edu',      '9810001002', 'Information Technology',  '2022-08-01', 3.72),
(3,  'Rohan',    'Gupta',      'rohan.gupta@university.edu',      '9810001003', 'Computer Science',        '2021-08-01', 3.45),
(4,  'Sneha',    'Patel',      'sneha.patel@university.edu',      '9810001004', 'Electronics & Comm.',     '2023-08-01', 3.90),
(5,  'Vikram',   'Singh',      'vikram.singh@university.edu',     '9810001005', 'Mechanical Engineering',  '2020-08-01', 3.10),
(6,  'Ananya',   'Reddy',      'ananya.reddy@university.edu',     '9810001006', 'Computer Science',        '2023-08-01', 3.95),
(7,  'Kiran',    'Kumar',      'kiran.kumar@university.edu',      '9810001007', 'Information Technology',  '2022-08-01', 3.55),
(8,  'Divya',    'Nair',       'divya.nair@university.edu',       '9810001008', 'Civil Engineering',       '2021-08-01', 3.30),
(9,  'Arjun',    'Verma',      'arjun.verma@university.edu',      '9810001009', 'Computer Science',        '2020-08-01', 3.68),
(10, 'Pooja',    'Iyer',       'pooja.iyer@university.edu',       '9810001010', 'Mathematics',             '2023-08-01', 3.80),
(11, 'Rahul',    'Bose',       'rahul.bose@university.edu',       '9810001011', 'Computer Science',        '2022-08-01', 3.15),
(12, 'Kavya',    'Joshi',      'kavya.joshi@university.edu',      '9810001012', 'Information Technology',  '2021-08-01', 3.60),
(13, 'Siddharth','Tiwari',     'siddharth.tiwari@university.edu', '9810001013', 'Electronics & Comm.',     '2023-08-01', 3.40),
(14, 'Meera',    'Pillai',     'meera.pillai@university.edu',     '9810001014', 'Computer Science',        '2020-08-01', 3.75),
(15, 'Aditya',   'Shah',       'aditya.shah@university.edu',      '9810001015', 'Computer Science',        '2022-08-01', 3.50),
(16, 'Ishaan',   'Choudhary',  'ishaan.choudhary@university.edu', '9810001016', 'Mechanical Engineering',  '2021-08-01', 2.95),
(17, 'Riya',     'Malhotra',   'riya.malhotra@university.edu',    '9810001017', 'Information Technology',  '2023-08-01', 3.88),
(18, 'Nikhil',   'Das',        'nikhil.das@university.edu',       '9810001018', 'Computer Science',        '2020-08-01', 3.22),
(19, 'Shruti',   'Kapoor',     'shruti.kapoor@university.edu',    '9810001019', 'Mathematics',             '2022-08-01', 3.91),
(20, 'Abhishek', 'Pandey',     'abhishek.pandey@university.edu',  '9810001020', 'Computer Science',        '2021-08-01', 3.48),
(21, 'Tanvi',    'Ghosh',      'tanvi.ghosh@university.edu',      '9810001021', 'Electronics & Comm.',     '2023-08-01', 3.70),
(22, 'Harsh',    'Mishra',     'harsh.mishra@university.edu',     '9810001022', 'Civil Engineering',       '2022-08-01', 3.05),
(23, 'Deepika',  'Rao',        'deepika.rao@university.edu',      '9810001023', 'Computer Science',        '2020-08-01', 3.82),
(24, 'Yash',     'Kulkarni',   'yash.kulkarni@university.edu',    '9810001024', 'Information Technology',  '2021-08-01', 3.35),
(25, 'Nisha',    'Saxena',     'nisha.saxena@university.edu',     '9810001025', 'Computer Science',        '2023-08-01', 3.65),
(26, 'Sameer',   'Patil',      'sameer.patil@university.edu',     '9810001026', 'Mechanical Engineering',  '2022-08-01', 3.20),
(27, 'Anjali',   'Srivastava', 'anjali.srivastava@university.edu','9810001027', 'Computer Science',        '2021-08-01', 3.77),
(28, 'Rajesh',   'Naidu',      'rajesh.naidu@university.edu',     '9810001028', 'Electronics & Comm.',     '2020-08-01', 3.42),
(29, 'Swati',    'Bansal',     'swati.bansal@university.edu',     '9810001029', 'Information Technology',  '2023-08-01', 3.58),
(30, 'Manish',   'Awasthi',    'manish.awasthi@university.edu',   '9810001030', 'Computer Science',        '2022-08-01', 3.33);

-- ──────────────────────────────────────────
--  BORROW RECORDS  (20 rows)
--  Mix of RETURNED, BORROWED (active), and OVERDUE
-- ──────────────────────────────────────────
INSERT INTO borrow_records (id, student_id, book_id, borrow_date, return_date, status) VALUES
(1,  1,  1,  '2025-09-05', '2025-09-19', 'RETURNED'),
(2,  2,  6,  '2025-09-10', '2025-09-24', 'RETURNED'),
(3,  3,  7,  '2025-10-01', '2025-10-15', 'RETURNED'),
(4,  4,  14, '2025-10-05', '2025-10-20', 'RETURNED'),
(5,  5,  22, '2025-10-12', '2025-10-26', 'RETURNED'),
(6,  6,  20, '2025-11-01', '2025-11-15', 'RETURNED'),
(7,  7,  9,  '2025-11-10', '2025-11-24', 'RETURNED'),
(8,  8,  18, '2025-11-15', '2025-11-29', 'RETURNED'),
(9,  9,  12, '2025-12-01', '2025-12-15', 'RETURNED'),
(10, 10, 4,  '2025-12-05', '2025-12-19', 'RETURNED'),
(11, 11, 23, '2025-12-10', '2025-12-24', 'RETURNED'),
(12, 12, 16, '2026-01-06', '2026-01-20', 'RETURNED'),
(13, 13, 3,  '2026-03-01', NULL,          'BORROWED'),
(14, 14, 11, '2026-03-05', NULL,          'BORROWED'),
(15, 15, 6,  '2026-03-10', NULL,          'BORROWED'),
(16, 23, 1,  '2026-03-15', NULL,          'BORROWED'),
(17, 27, 16, '2026-03-20', NULL,          'BORROWED'),
(18, 29, 20, '2026-03-22', NULL,          'BORROWED'),
(19, 17, 10, '2026-01-10', NULL,          'OVERDUE'),
(20, 21, 5,  '2026-01-15', NULL,          'OVERDUE');

-- ──────────────────────────────────────────
--  SYNC available_copies to match live borrow data
-- ──────────────────────────────────────────
UPDATE books SET available_copies = total_copies - (
    SELECT COUNT(*) FROM borrow_records
    WHERE book_id = books.id AND status IN ('BORROWED', 'OVERDUE')
);
