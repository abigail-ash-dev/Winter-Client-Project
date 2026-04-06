DROP TABLE IF EXISTS review_table;
DROP TABLE IF EXISTS users;

-- Review from Residents Table
CREATE TABLE review_table (
  review_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  review_name VARCHAR(100),
  review_email VARCHAR(200),
  review_comment VARCHAR(1000)
);

-- Users Table
CREATE TABLE users (
    username VARCHAR(255),
    access_code VARCHAR(255)
);