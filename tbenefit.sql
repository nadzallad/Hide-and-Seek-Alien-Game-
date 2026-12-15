CREATE DATABASE IF NOT EXISTS tbenefit;
USE tbenefit;


CREATE TABLE tbenefit (
    username VARCHAR(100) NOT NULL PRIMARY KEY,
    score INT NOT NULL,
    bullet_missed INT NOT NULL,
    bullet_left INT NOT NULL
);

INSERT INTO tbenefit (username, score, bullet_missed, bullet_left) VALUES
('PlayerOne', 1200, 5, 10),
('ShadowHunter', 980, 8, 6),
('AlienSlayer', 1500, 3, 15),
('NightWalker', 700, 12, 2),
('StarRanger', 1100, 6, 9);