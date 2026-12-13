-- Scorika migration: independent Song-to-Author relationships.
-- Run once on an existing database after backing it up.
-- Do not populate this table from book2author: a book's authors are not
-- necessarily the creators of every song included in that book.

CREATE TABLE IF NOT EXISTS `song2author` (
  `id_song` int(11) NOT NULL,
  `id_author` int(11) NOT NULL,
  PRIMARY KEY (`id_song`, `id_author`),
  KEY `idx_author_song` (`id_author`, `id_song`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
