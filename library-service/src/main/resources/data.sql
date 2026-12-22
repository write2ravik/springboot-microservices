-- library-service seed data (Postgres). Runs at every start AFTER Hibernate creates the tables
-- (needs ddl-auto=create + defer-datasource-initialization, see application.properties notes).
-- No explicit ids: identity columns generate them, links are resolved by name/title/email.
-- Check column names against YOUR entities (e.g. book.deleted is assumed boolean).

-- ---------- authors (one author has no books: for "authors without books" queries)
insert into author (name, country, birth_year) values
                                                   ('Ivan Vazov',        'Bulgaria',       1850),
                                                   ('Agatha Christie',   'United Kingdom', 1890),
                                                   ('George Orwell',     'United Kingdom', 1903),
                                                   ('Elin Pelin',        'Bulgaria',       1877),
                                                   ('Unpublished Writer','Bulgaria',       1990);

-- ---------- categories ('History' is unused: for "unused categories" queries)
insert into category (category_name) values
                                         ('Fiction'), ('Classic'), ('Crime'), ('Dystopia'), ('Children'), ('History');

-- ---------- books: available_copies = total - copies on ACTIVE/OVERDUE loans below
insert into book (isbn, title, published_year, total_copies, available_copies, deleted, author_id)
select v.isbn, v.title, v.yr, v.total, v.avail, false, a.id
from (values
          ('978-0000000001', 'Under the Yoke',              1894, 3, 2, 'Ivan Vazov'),
          ('978-0000000002', 'Epic of the Forgotten',       1884, 2, 2, 'Ivan Vazov'),
          ('978-0000000003', 'Nineteen Eighty-Four',        1949, 2, 1, 'George Orwell'),
          ('978-0000000004', 'Animal Farm',                 1945, 2, 1, 'George Orwell'),
          ('978-0000000005', 'Murder on the Orient Express',1934, 1, 0, 'Agatha Christie'),
          ('978-0000000006', 'And Then There Were None',    1939, 2, 1, 'Agatha Christie'),
          ('978-0000000007', 'The ABC Murders',             1936, 1, 1, 'Agatha Christie'),
          ('978-0000000008', 'Jan Bibiyan',                 1933, 2, 2, 'Elin Pelin')
     ) as v(isbn, title, yr, total, avail, author)
         join author a on a.name = v.author;

insert into book_category (book_id, category_id)
select b.id, c.id
from (values
          ('Under the Yoke','Fiction'), ('Under the Yoke','Classic'),
          ('Epic of the Forgotten','Classic'),
          ('Nineteen Eighty-Four','Fiction'), ('Nineteen Eighty-Four','Classic'), ('Nineteen Eighty-Four','Dystopia'),
          ('Animal Farm','Fiction'), ('Animal Farm','Dystopia'),
          ('Murder on the Orient Express','Fiction'), ('Murder on the Orient Express','Crime'),
          ('And Then There Were None','Fiction'), ('And Then There Were None','Crime'),
          ('The ABC Murders','Crime'),
          ('Jan Bibiyan','Fiction'), ('Jan Bibiyan','Children')
     ) as v(title, cat)
         join book b on b.title = v.title
         join category c on c.category_name = v.cat;

-- ---------- members (Peter has no loans; Georgi is suspended because of penalties)
insert into member (name, email, membership_type, status, joined_on, street, city, postal_code) values
                                                                                                    ('Ravi',   'ravi@example.com',   'STANDARD', 'ACTIVE',    current_date - 400, 'Vitosha 1',   'Sofia',   '1000'),
                                                                                                    ('Maria',  'maria@example.com',  'PREMIUM',  'ACTIVE',    current_date - 300, 'Rakovski 10', 'Sofia',   '1000'),
                                                                                                    ('Georgi', 'georgi@example.com', 'STANDARD', 'SUSPENDED', current_date - 200, 'Main 5',      'Plovdiv', '4000'),
                                                                                                    ('Elena',  'elena@example.com',  'PREMIUM',  'ACTIVE',    current_date - 100, null,          'Varna',   '9000'),
                                                                                                    ('Peter',  'peter@example.com',  'STANDARD', 'ACTIVE',    current_date - 10,  null,          null,      null);

-- ---------- loans (dates relative to today, so the data never goes stale)
insert into loan (member_id, book_id, loan_date, due_date, return_date, status, penalty)
select m.id, b.id, current_date - v.lent, current_date - v.lent + 14,
       case when v.returned is null then null else current_date - v.returned end,
       v.status, v.penalty
from (values
          -- email,               title,                          lent, returned, status,     penalty
          ('ravi@example.com',   'Under the Yoke',                  5,  null, 'ACTIVE',   0.00),
          ('ravi@example.com',   'Animal Farm',                    20,  null, 'ACTIVE',   0.00),  -- past due but still ACTIVE: mark-overdue must catch it
          ('ravi@example.com',   'Nineteen Eighty-Four',           40,    20, 'RETURNED', 3.00),  -- 6 days late
          ('maria@example.com',  'Murder on the Orient Express',   30,  null, 'OVERDUE',  0.00),
          ('maria@example.com',  'Animal Farm',                    60,    50, 'RETURNED', 0.00),
          ('elena@example.com',  'And Then There Were None',        3,  null, 'ACTIVE',   0.00),
          ('elena@example.com',  'Nineteen Eighty-Four',            7,  null, 'ACTIVE',   0.00),
          ('georgi@example.com', 'The ABC Murders',                70,    32, 'RETURNED', 12.00)  -- 24 days late
     ) as v(email, title, lent, returned, status, penalty)
         join member m on m.email = v.email
         join book b on b.title = v.title;