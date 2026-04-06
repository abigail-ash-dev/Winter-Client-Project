-- single quotes are important!
INSERT INTO users (username, access_code) VALUES ('admin', 'COMSC_2026');

INSERT INTO review_table (review_name, review_email, review_comment)
VALUES ('Zoe Edwards', 'zoe_edwards@test.com', 'This is a comment that is definitely more than twenty words long to ensure validation passes correctly');
