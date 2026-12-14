-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: localhost:3306
-- Generation Time: Dec 12, 2026 at 10:26 PM
-- Server version: 11.4.14-MariaDB
-- PHP Version: 8.4.28

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `scorikai_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `author`
--

CREATE TABLE `author` (
  `id_author` int(11) NOT NULL,
  `author_name` varchar(255) NOT NULL,
  `author_data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `author_act` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `author`
--

INSERT INTO `author` (`id_author`, `author_name`, `author_data`, `author_act`) VALUES
(1, 'Saeed Yahyazadeh', '{\"names\": {\"fa\": \"سعید یحیی زاده\", \"en\": \"Saeed Yahyazadeh\", \"nik\": \"Yaromeh\"}, \"des\": \"\"}', 1),
(2, 'Fatemeh Kahe', '{\"names\": {\"fa\": \"فاطمه کاهه\", \"en\": \"Fatemeh Kahe\", \"nik\": \"\"}, \"des\": \"\"}', 1),
(3, 'Mahtab Jamali', '{\"names\": {\"fa\": \"مهتاب جمالی\", \"en\": \"Mahtab Jamali\", \"nik\": \"\"}, \"des\": \"\"}', 1),
(4, 'Mehdi Alimardani', '{\"names\": {\"fa\": \"مهدی علیمردانی\", \"en\": \"Mehdi Alimardani\", \"nik\": \"\"}, \"des\": \"\"}', 1);

-- --------------------------------------------------------

--
-- Table structure for table `book`
--

CREATE TABLE `book` (
  `id_book` int(11) NOT NULL,
  `book_name` varchar(100) NOT NULL,
  `book_data` text NOT NULL,
  `book_act` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `book`
--

INSERT INTO `book` (`id_book`, `book_name`, `book_data`, `book_act`) VALUES
(1, 'Ghasedakha', '{\"tmb\": [\"ghasedakha-saeed-yahyazadeh.jpg\"], \"lrc\": [], \"names\": {\"en\": \"Ghasedakha\", \"fa\": \"قاصدک ها\"}, \"des\": \"Learning & Playing Music\", \"ins\": [12, 13, 1, 75, 41]}', 2),
(2, 'My Beautiful Recorder', '{\"tmb\": [\"recorder-saeed-yahyazadeh.jpg\"], \"names\": {\"en\": \"My Beautiful Recorder\", \"fa\": \"ریکوردر قشنگم\"}, \"des\": \"Learning & Playing Flute Recorder\", \"ins\": [73, 75, 76, 74, 1]}', 2),
(3, 'Violin For All', '{\"tmb\": [\"Violin For All - Saeed Yahyazadeh.jpg\"], \"names\": {\"en\": \"Violin For All\", \"fa\": \"ویولن برای همه\"}, \"des\": \"Playing & Learning Violin Easily\", \"ins\": [41, 42, 43, 1, 13]}', 2),
(4, 'My First Piano', '{\"tmb\": [\"my_first_piano_saeed_yahyazadeh.jpg\"], \"names\": {\"en\": \"My First Piano\", \"fa\": \"اولین پیانوی من\"}, \"des\": \"\", \"ins\": []}', 2),
(5, 'Piano For Kids', '{\"tmb\": [\"Piano For Kids - Saeed Yahyazadeh.png\"], \"names\": {\"en\": \"Piano For Kids\", \"fa\": \"پیانو برای کودکان\"}, \"des\": \"Learning & Playing Piano\", \"ins\": [1, 12, 13, 41]}', 2),
(6, 'Favorite Songs For Piano', '{\"tmb\": [\"Favorite Songs For Piano - Mahtab Jamali.jpg\"], \"names\": {\"en\": \"Favorite Songs For Piano\", \"fa\": \"قطعه های آشنا برای پیانو\"}, \"des\": \"\", \"ins\": [1]}', 1),
(7, 'Handpan', '{\"tmb\": [\"pandpan_mehdi_alimardani.jpg\"], \"names\": {\"en\": \"Handpan\", \"fa\": \"هندپن\"}, \"des\": \"\", \"ins\": [1]}', 1);

-- --------------------------------------------------------

--
-- Table structure for table `book2author`
--

CREATE TABLE `book2author` (
  `id_book` int(11) NOT NULL,
  `id_author` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `book2author`
--

INSERT INTO `book2author` (`id_book`, `id_author`) VALUES
(1, 1),
(2, 1),
(3, 1),
(4, 1),
(5, 1),
(6, 4),
(7, 3);

-- --------------------------------------------------------

--
-- Table structure for table `book2song`
--

CREATE TABLE `book2song` (
  `id_book` int(11) NOT NULL,
  `id_song` int(11) NOT NULL,
  `trk_num` smallint(5) UNSIGNED NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `book2song`
--

INSERT INTO `book2song` (`id_book`, `id_song`, `trk_num`) VALUES
(1, 1, 1),
(1, 2, 2),
(1, 3, 3),
(1, 4, 4),
(2, 5, 1),
(3, 6, 1),
(3, 7, 2),
(3, 12, 3),
(3, 13, 4),
(3, 14, 5),
(3, 15, 6),
(3, 16, 7),
(3, 17, 8),
(3, 18, 9),
(3, 19, 10),
(3, 20, 11),
(3, 21, 12),
(3, 22, 13),
(3, 23, 14),
(3, 24, 15),
(3, 25, 16),
(3, 26, 17),
(3, 27, 18),
(3, 28, 19),
(3, 29, 20),
(3, 30, 21),
(3, 31, 22),
(3, 32, 23),
(3, 33, 24),
(3, 34, 25),
(3, 35, 26),
(3, 36, 27),
(3, 37, 28),
(3, 38, 29),
(3, 39, 30),
(3, 40, 31),
(3, 41, 32),
(3, 42, 33),
(3, 43, 34),
(3, 44, 35),
(3, 45, 36),
(3, 46, 37),
(3, 47, 38),
(3, 48, 39),
(3, 49, 40),
(3, 50, 41),
(3, 51, 42),
(3, 52, 43),
(3, 53, 44),
(3, 54, 45),
(3, 55, 46),
(3, 56, 47),
(3, 57, 48),
(3, 58, 49),
(3, 59, 50),
(3, 60, 51),
(3, 61, 52),
(3, 62, 53),
(3, 63, 54),
(3, 64, 55),
(3, 65, 56),
(3, 66, 57),
(3, 67, 58),
(3, 68, 59),
(3, 69, 60),
(3, 70, 61),
(3, 71, 62),
(3, 72, 63),
(3, 73, 64),
(3, 74, 65),
(3, 75, 66),
(3, 76, 67),
(3, 77, 68),
(3, 78, 69),
(3, 79, 70),
(3, 80, 71),
(3, 81, 72),
(3, 82, 73),
(3, 83, 74),
(3, 84, 75),
(3, 85, 76),
(3, 86, 77),
(3, 87, 78),
(3, 88, 79),
(3, 89, 80),
(3, 90, 81),
(3, 91, 82),
(3, 92, 83),
(3, 93, 84),
(3, 94, 85),
(3, 95, 86),
(3, 96, 87),
(3, 97, 88),
(3, 98, 89),
(3, 99, 90),
(3, 100, 91),
(3, 101, 92),
(3, 102, 93),
(3, 103, 94),
(3, 104, 95),
(3, 105, 96),
(3, 106, 97),
(3, 107, 98),
(3, 108, 99),
(3, 109, 100),
(3, 110, 101),
(3, 111, 102),
(3, 112, 103),
(3, 113, 104),
(3, 114, 105),
(3, 115, 106),
(3, 116, 107),
(3, 117, 108),
(3, 118, 109),
(3, 119, 110),
(3, 120, 111),
(3, 121, 112),
(3, 122, 113),
(3, 123, 114),
(3, 124, 115),
(3, 125, 116),
(3, 126, 117),
(3, 127, 118),
(3, 128, 119),
(3, 129, 120),
(3, 130, 121),
(3, 131, 122),
(3, 132, 123),
(3, 133, 124),
(5, 138, 1),
(5, 139, 2),
(6, 134, 1),
(6, 135, 2),
(6, 136, 3),
(6, 137, 4),
(7, 140, 1);

-- --------------------------------------------------------

--
-- Table structure for table `song2author`
--

CREATE TABLE `song2author` (
  `id_song` int(11) NOT NULL,
  `id_author` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Song creators are assigned independently of the books containing a song.
-- No rows are inferred from book2author because book authors are not
-- necessarily the creators of every song included in those books.
--

-- --------------------------------------------------------

--
-- Table structure for table `midi_instrument`
--

CREATE TABLE `midi_instrument` (
  `id_instrument` int(11) NOT NULL,
  `slug` varchar(64) NOT NULL,
  `name` varchar(100) NOT NULL,
  `data` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `midi_instrument`
--

INSERT INTO `midi_instrument` (`id_instrument`, `slug`, `name`, `data`) VALUES
(1, 'acoustic_grand_piano', 'Acoustic Grand Piano', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Piano\",\"program\":{\"number\":0,\"display_number\":1},\"names\":{\"en\":\"Acoustic Grand Piano\",\"fa\":\"پیانوی گرند آکوستیک\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":0,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":0,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":0,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":0,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"piano\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(2, 'bright_acoustic_piano', 'Bright Acoustic Piano', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Piano\",\"program\":{\"number\":1,\"display_number\":2},\"names\":{\"en\":\"Bright Acoustic Piano\",\"fa\":\"پیانوی آکوستیک روشن\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":1,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":1,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":1,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":1,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"piano\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(3, 'electric_grand_piano', 'Electric Grand Piano', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Piano\",\"program\":{\"number\":2,\"display_number\":3},\"names\":{\"en\":\"Electric Grand Piano\",\"fa\":\"پیانوی گرند الکتریکی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":2,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":2,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":2,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":2,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"piano\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(4, 'honky_tonk_piano', 'Honky-tonk Piano', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Piano\",\"program\":{\"number\":3,\"display_number\":4},\"names\":{\"en\":\"Honky-tonk Piano\",\"fa\":\"پیانوی هانکی‌تانک\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":3,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":3,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":3,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":3,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"piano\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(5, 'electric_piano_1', 'Electric Piano 1', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Piano\",\"program\":{\"number\":4,\"display_number\":5},\"names\":{\"en\":\"Electric Piano 1\",\"fa\":\"پیانوی الکتریکی ۱\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":4,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":4,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":4,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":4,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"piano\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(6, 'electric_piano_2', 'Electric Piano 2', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Piano\",\"program\":{\"number\":5,\"display_number\":6},\"names\":{\"en\":\"Electric Piano 2\",\"fa\":\"پیانوی الکتریکی ۲\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":5,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":5,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":5,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":5,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"piano\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(7, 'harpsichord', 'Harpsichord', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Piano\",\"program\":{\"number\":6,\"display_number\":7},\"names\":{\"en\":\"Harpsichord\",\"fa\":\"هارپسیکورد\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":6,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":6,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":6,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":6,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"piano\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(8, 'clavi', 'Clavi', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Piano\",\"program\":{\"number\":7,\"display_number\":8},\"names\":{\"en\":\"Clavi\",\"fa\":\"کلاوی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":7,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":7,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":7,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":7,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"piano\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(9, 'celesta', 'Celesta', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Chromatic Percussion\",\"program\":{\"number\":8,\"display_number\":9},\"names\":{\"en\":\"Celesta\",\"fa\":\"سلستا\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":8,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":8,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":8,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":8,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"chromatic_percussion\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(10, 'glockenspiel', 'Glockenspiel', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Chromatic Percussion\",\"program\":{\"number\":9,\"display_number\":10},\"names\":{\"en\":\"Glockenspiel\",\"fa\":\"گلوکن‌اشپیل\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":9,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":9,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":9,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":9,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"chromatic_percussion\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(11, 'music_box', 'Music Box', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Chromatic Percussion\",\"program\":{\"number\":10,\"display_number\":11},\"names\":{\"en\":\"Music Box\",\"fa\":\"جعبه موسیقی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":10,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":10,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":10,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":10,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"chromatic_percussion\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(12, 'vibraphone', 'Vibraphone', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Chromatic Percussion\",\"program\":{\"number\":11,\"display_number\":12},\"names\":{\"en\":\"Vibraphone\",\"fa\":\"ویبرافون\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":11,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":11,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":11,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":11,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"chromatic_percussion\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(13, 'marimba', 'Marimba', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Chromatic Percussion\",\"program\":{\"number\":12,\"display_number\":13},\"names\":{\"en\":\"Marimba\",\"fa\":\"ماریمبا\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":12,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":12,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":12,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":12,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"chromatic_percussion\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(14, 'xylophone', 'Xylophone', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Chromatic Percussion\",\"program\":{\"number\":13,\"display_number\":14},\"names\":{\"en\":\"Xylophone\",\"fa\":\"زیلوفون\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":13,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":13,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":13,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":13,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"chromatic_percussion\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(15, 'tubular_bells', 'Tubular Bells', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Chromatic Percussion\",\"program\":{\"number\":14,\"display_number\":15},\"names\":{\"en\":\"Tubular Bells\",\"fa\":\"زنگ‌های لوله‌ای\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":14,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":14,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":14,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":14,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"chromatic_percussion\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(16, 'dulcimer', 'Dulcimer', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Chromatic Percussion\",\"program\":{\"number\":15,\"display_number\":16},\"names\":{\"en\":\"Dulcimer\",\"fa\":\"دالسیمِر\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":15,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":15,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":15,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":15,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"chromatic_percussion\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(17, 'drawbar_organ', 'Drawbar Organ', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Organ\",\"program\":{\"number\":16,\"display_number\":17},\"names\":{\"en\":\"Drawbar Organ\",\"fa\":\"ارگ کشویی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":16,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":16,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":16,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":16,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"organ\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(18, 'percussive_organ', 'Percussive Organ', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Organ\",\"program\":{\"number\":17,\"display_number\":18},\"names\":{\"en\":\"Percussive Organ\",\"fa\":\"ارگ ضربه‌ای\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":17,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":17,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":17,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":17,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"organ\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(19, 'rock_organ', 'Rock Organ', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Organ\",\"program\":{\"number\":18,\"display_number\":19},\"names\":{\"en\":\"Rock Organ\",\"fa\":\"ارگ راک\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":18,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":18,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":18,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":18,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"organ\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(20, 'church_organ', 'Church Organ', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Organ\",\"program\":{\"number\":19,\"display_number\":20},\"names\":{\"en\":\"Church Organ\",\"fa\":\"ارگ کلیسایی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":19,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":19,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":19,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":19,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"organ\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(21, 'reed_organ', 'Reed Organ', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Organ\",\"program\":{\"number\":20,\"display_number\":21},\"names\":{\"en\":\"Reed Organ\",\"fa\":\"ارگ زبانه‌ای\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":20,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":20,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":20,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":20,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"organ\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(22, 'accordion', 'Accordion', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Organ\",\"program\":{\"number\":21,\"display_number\":22},\"names\":{\"en\":\"Accordion\",\"fa\":\"آکاردئون\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":21,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":21,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":21,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":21,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"organ\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(23, 'harmonica', 'Harmonica', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Organ\",\"program\":{\"number\":22,\"display_number\":23},\"names\":{\"en\":\"Harmonica\",\"fa\":\"سازدهنی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":22,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":22,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":22,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":22,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"organ\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(24, 'tango_accordion', 'Tango Accordion', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Organ\",\"program\":{\"number\":23,\"display_number\":24},\"names\":{\"en\":\"Tango Accordion\",\"fa\":\"آکاردئون تانگو\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":23,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":23,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":23,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":23,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"organ\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(25, 'acoustic_guitar_nylon', 'Acoustic Guitar (nylon)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Guitar\",\"program\":{\"number\":24,\"display_number\":25},\"names\":{\"en\":\"Acoustic Guitar (nylon)\",\"fa\":\"گیتار آکوستیک با سیم نایلونی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":24,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":24,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":24,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":24,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"guitar\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(26, 'acoustic_guitar_steel', 'Acoustic Guitar (steel)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Guitar\",\"program\":{\"number\":25,\"display_number\":26},\"names\":{\"en\":\"Acoustic Guitar (steel)\",\"fa\":\"گیتار آکوستیک با سیم فلزی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":25,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":25,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":25,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":25,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"guitar\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(27, 'electric_guitar_jazz', 'Electric Guitar (jazz)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Guitar\",\"program\":{\"number\":26,\"display_number\":27},\"names\":{\"en\":\"Electric Guitar (jazz)\",\"fa\":\"گیتار الکتریک جَز\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":26,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":26,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":26,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":26,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"guitar\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(28, 'electric_guitar_clean', 'Electric Guitar (clean)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Guitar\",\"program\":{\"number\":27,\"display_number\":28},\"names\":{\"en\":\"Electric Guitar (clean)\",\"fa\":\"گیتار الکتریک کلین\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":27,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":27,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":27,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":27,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"guitar\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(29, 'electric_guitar_muted', 'Electric Guitar (muted)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Guitar\",\"program\":{\"number\":28,\"display_number\":29},\"names\":{\"en\":\"Electric Guitar (muted)\",\"fa\":\"گیتار الکتریک خفه\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":28,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":28,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":28,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":28,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"guitar\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(30, 'overdriven_guitar', 'Overdriven Guitar', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Guitar\",\"program\":{\"number\":29,\"display_number\":30},\"names\":{\"en\":\"Overdriven Guitar\",\"fa\":\"گیتار اوردرایو\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":29,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":29,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":29,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":29,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"guitar\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(31, 'distortion_guitar', 'Distortion Guitar', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Guitar\",\"program\":{\"number\":30,\"display_number\":31},\"names\":{\"en\":\"Distortion Guitar\",\"fa\":\"گیتار دیستورشن\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":30,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":30,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":30,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":30,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"guitar\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(32, 'guitar_harmonics', 'Guitar Harmonics', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Guitar\",\"program\":{\"number\":31,\"display_number\":32},\"names\":{\"en\":\"Guitar Harmonics\",\"fa\":\"هارمونیک گیتار\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":31,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":31,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":31,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":31,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"guitar\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(33, 'acoustic_bass', 'Acoustic Bass', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Bass\",\"program\":{\"number\":32,\"display_number\":33},\"names\":{\"en\":\"Acoustic Bass\",\"fa\":\"کنترباس آکوستیک\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":32,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":32,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":32,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":32,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"bass\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(34, 'electric_bass_finger', 'Electric Bass (finger)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Bass\",\"program\":{\"number\":33,\"display_number\":34},\"names\":{\"en\":\"Electric Bass (finger)\",\"fa\":\"گیتار باس الکتریک انگشتی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":33,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":33,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":33,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":33,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"bass\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(35, 'electric_bass_pick', 'Electric Bass (pick)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Bass\",\"program\":{\"number\":34,\"display_number\":35},\"names\":{\"en\":\"Electric Bass (pick)\",\"fa\":\"گیتار باس الکتریک مضرابی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":34,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":34,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":34,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":34,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"bass\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(36, 'fretless_bass', 'Fretless Bass', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Bass\",\"program\":{\"number\":35,\"display_number\":36},\"names\":{\"en\":\"Fretless Bass\",\"fa\":\"گیتار باس بدون فرت\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":35,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":35,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":35,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":35,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"bass\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(37, 'slap_bass_1', 'Slap Bass 1', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Bass\",\"program\":{\"number\":36,\"display_number\":37},\"names\":{\"en\":\"Slap Bass 1\",\"fa\":\"اسلپ باس ۱\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":36,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":36,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":36,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":36,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"bass\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(38, 'slap_bass_2', 'Slap Bass 2', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Bass\",\"program\":{\"number\":37,\"display_number\":38},\"names\":{\"en\":\"Slap Bass 2\",\"fa\":\"اسلپ باس ۲\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":37,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":37,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":37,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":37,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"bass\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(39, 'synth_bass_1', 'Synth Bass 1', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Bass\",\"program\":{\"number\":38,\"display_number\":39},\"names\":{\"en\":\"Synth Bass 1\",\"fa\":\"سینت‌باس ۱\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":38,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":38,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":38,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":38,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"bass\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(40, 'synth_bass_2', 'Synth Bass 2', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Bass\",\"program\":{\"number\":39,\"display_number\":40},\"names\":{\"en\":\"Synth Bass 2\",\"fa\":\"سینت‌باس ۲\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":39,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":39,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":39,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":39,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"bass\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(41, 'violin', 'Violin', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Strings\",\"program\":{\"number\":40,\"display_number\":41},\"names\":{\"en\":\"Violin\",\"fa\":\"ویولن\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":40,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":40,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":40,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":40,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"strings\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(42, 'viola', 'Viola', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Strings\",\"program\":{\"number\":41,\"display_number\":42},\"names\":{\"en\":\"Viola\",\"fa\":\"ویولا\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":41,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":41,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":41,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":41,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"strings\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(43, 'cello', 'Cello', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Strings\",\"program\":{\"number\":42,\"display_number\":43},\"names\":{\"en\":\"Cello\",\"fa\":\"ویولنسل\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":42,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":42,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":42,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":42,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"strings\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(44, 'contrabass', 'Contrabass', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Strings\",\"program\":{\"number\":43,\"display_number\":44},\"names\":{\"en\":\"Contrabass\",\"fa\":\"کنترباس\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":43,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":43,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":43,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":43,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"strings\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(45, 'tremolo_strings', 'Tremolo Strings', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Strings\",\"program\":{\"number\":44,\"display_number\":45},\"names\":{\"en\":\"Tremolo Strings\",\"fa\":\"سازهای زهی ترمولو\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":44,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":44,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":44,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":44,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"strings\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(46, 'pizzicato_strings', 'Pizzicato Strings', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Strings\",\"program\":{\"number\":45,\"display_number\":46},\"names\":{\"en\":\"Pizzicato Strings\",\"fa\":\"سازهای زهی پیتزیکاتو\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":45,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":45,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":45,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":45,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"strings\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(47, 'orchestral_harp', 'Orchestral Harp', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Strings\",\"program\":{\"number\":46,\"display_number\":47},\"names\":{\"en\":\"Orchestral Harp\",\"fa\":\"چنگ ارکسترال\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":46,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":46,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":46,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":46,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"strings\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(48, 'timpani', 'Timpani', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Strings\",\"program\":{\"number\":47,\"display_number\":48},\"names\":{\"en\":\"Timpani\",\"fa\":\"تیمپانی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":47,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":47,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":47,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":47,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"strings\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(49, 'string_ensemble_1', 'String Ensemble 1', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Ensemble\",\"program\":{\"number\":48,\"display_number\":49},\"names\":{\"en\":\"String Ensemble 1\",\"fa\":\"گروه سازهای زهی ۱\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":48,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":48,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":48,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":48,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"ensemble\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(50, 'string_ensemble_2', 'String Ensemble 2', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Ensemble\",\"program\":{\"number\":49,\"display_number\":50},\"names\":{\"en\":\"String Ensemble 2\",\"fa\":\"گروه سازهای زهی ۲\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":49,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":49,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":49,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":49,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"ensemble\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(51, 'synth_strings_1', 'Synth Strings 1', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Ensemble\",\"program\":{\"number\":50,\"display_number\":51},\"names\":{\"en\":\"Synth Strings 1\",\"fa\":\"سازهای زهی سینتی‌سایزر ۱\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":50,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":50,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":50,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":50,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"ensemble\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(52, 'synth_strings_2', 'Synth Strings 2', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Ensemble\",\"program\":{\"number\":51,\"display_number\":52},\"names\":{\"en\":\"Synth Strings 2\",\"fa\":\"سازهای زهی سینتی‌سایزر ۲\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":51,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":51,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":51,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":51,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"ensemble\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(53, 'choir_aahs', 'Choir Aahs', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Ensemble\",\"program\":{\"number\":52,\"display_number\":53},\"names\":{\"en\":\"Choir Aahs\",\"fa\":\"کُر آآ\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":52,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":52,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":52,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":52,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"ensemble\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(54, 'voice_oohs', 'Voice Oohs', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Ensemble\",\"program\":{\"number\":53,\"display_number\":54},\"names\":{\"en\":\"Voice Oohs\",\"fa\":\"صدای اوو\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":53,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":53,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":53,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":53,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"ensemble\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(55, 'synth_voice', 'Synth Voice', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Ensemble\",\"program\":{\"number\":54,\"display_number\":55},\"names\":{\"en\":\"Synth Voice\",\"fa\":\"صدای سینتی‌سایزر\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":54,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":54,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":54,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":54,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"ensemble\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}');
INSERT INTO `midi_instrument` (`id_instrument`, `slug`, `name`, `data`) VALUES
(56, 'orchestra_hit', 'Orchestra Hit', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Ensemble\",\"program\":{\"number\":55,\"display_number\":56},\"names\":{\"en\":\"Orchestra Hit\",\"fa\":\"ضربه ارکسترال\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":55,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":55,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":55,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":55,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"ensemble\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(57, 'trumpet', 'Trumpet', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Brass\",\"program\":{\"number\":56,\"display_number\":57},\"names\":{\"en\":\"Trumpet\",\"fa\":\"ترومپت\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":56,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":56,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":56,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":56,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"brass\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(58, 'trombone', 'Trombone', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Brass\",\"program\":{\"number\":57,\"display_number\":58},\"names\":{\"en\":\"Trombone\",\"fa\":\"ترومبون\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":57,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":57,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":57,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":57,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"brass\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(59, 'tuba', 'Tuba', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Brass\",\"program\":{\"number\":58,\"display_number\":59},\"names\":{\"en\":\"Tuba\",\"fa\":\"توبا\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":58,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":58,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":58,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":58,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"brass\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(60, 'muted_trumpet', 'Muted Trumpet', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Brass\",\"program\":{\"number\":59,\"display_number\":60},\"names\":{\"en\":\"Muted Trumpet\",\"fa\":\"ترومپت خفه\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":59,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":59,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":59,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":59,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"brass\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(61, 'french_horn', 'French Horn', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Brass\",\"program\":{\"number\":60,\"display_number\":61},\"names\":{\"en\":\"French Horn\",\"fa\":\"هورن فرانسوی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":60,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":60,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":60,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":60,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"brass\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(62, 'brass_section', 'Brass Section', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Brass\",\"program\":{\"number\":61,\"display_number\":62},\"names\":{\"en\":\"Brass Section\",\"fa\":\"گروه سازهای برنجی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":61,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":61,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":61,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":61,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"brass\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(63, 'synth_brass_1', 'Synth Brass 1', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Brass\",\"program\":{\"number\":62,\"display_number\":63},\"names\":{\"en\":\"Synth Brass 1\",\"fa\":\"سازهای برنجی سینتی‌سایزر ۱\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":62,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":62,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":62,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":62,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"brass\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(64, 'synth_brass_2', 'Synth Brass 2', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Brass\",\"program\":{\"number\":63,\"display_number\":64},\"names\":{\"en\":\"Synth Brass 2\",\"fa\":\"سازهای برنجی سینتی‌سایزر ۲\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":63,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":63,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":63,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":63,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"brass\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(65, 'soprano_sax', 'Soprano Sax', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Reed\",\"program\":{\"number\":64,\"display_number\":65},\"names\":{\"en\":\"Soprano Sax\",\"fa\":\"ساکسوفون سوپرانو\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":64,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":64,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":64,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":64,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"reed\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(66, 'alto_sax', 'Alto Sax', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Reed\",\"program\":{\"number\":65,\"display_number\":66},\"names\":{\"en\":\"Alto Sax\",\"fa\":\"ساکسوفون آلتو\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":65,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":65,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":65,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":65,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"reed\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(67, 'tenor_sax', 'Tenor Sax', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Reed\",\"program\":{\"number\":66,\"display_number\":67},\"names\":{\"en\":\"Tenor Sax\",\"fa\":\"ساکسوفون تنور\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":66,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":66,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":66,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":66,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"reed\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(68, 'baritone_sax', 'Baritone Sax', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Reed\",\"program\":{\"number\":67,\"display_number\":68},\"names\":{\"en\":\"Baritone Sax\",\"fa\":\"ساکسوفون باریتون\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":67,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":67,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":67,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":67,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"reed\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(69, 'oboe', 'Oboe', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Reed\",\"program\":{\"number\":68,\"display_number\":69},\"names\":{\"en\":\"Oboe\",\"fa\":\"ابوا\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":68,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":68,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":68,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":68,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"reed\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(70, 'english_horn', 'English Horn', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Reed\",\"program\":{\"number\":69,\"display_number\":70},\"names\":{\"en\":\"English Horn\",\"fa\":\"هورن انگلیسی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":69,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":69,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":69,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":69,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"reed\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(71, 'bassoon', 'Bassoon', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Reed\",\"program\":{\"number\":70,\"display_number\":71},\"names\":{\"en\":\"Bassoon\",\"fa\":\"باسون\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":70,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":70,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":70,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":70,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"reed\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(72, 'clarinet', 'Clarinet', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Reed\",\"program\":{\"number\":71,\"display_number\":72},\"names\":{\"en\":\"Clarinet\",\"fa\":\"کلارینت\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":71,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":71,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":71,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":71,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"reed\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(73, 'piccolo', 'Piccolo', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Pipe\",\"program\":{\"number\":72,\"display_number\":73},\"names\":{\"en\":\"Piccolo\",\"fa\":\"پیکولو\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":72,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":72,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":72,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":72,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"pipe\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(74, 'flute', 'Flute', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Pipe\",\"program\":{\"number\":73,\"display_number\":74},\"names\":{\"en\":\"Flute\",\"fa\":\"فلوت\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":73,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":73,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":73,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":73,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"pipe\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(75, 'recorder', 'Recorder', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Pipe\",\"program\":{\"number\":74,\"display_number\":75},\"names\":{\"en\":\"Recorder\",\"fa\":\"ریکوردر\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":74,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":74,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":74,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":74,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"pipe\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(76, 'pan_flute', 'Pan Flute', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Pipe\",\"program\":{\"number\":75,\"display_number\":76},\"names\":{\"en\":\"Pan Flute\",\"fa\":\"فلوت پن\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":75,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":75,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":75,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":75,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"pipe\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(77, 'blown_bottle', 'Blown Bottle', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Pipe\",\"program\":{\"number\":76,\"display_number\":77},\"names\":{\"en\":\"Blown Bottle\",\"fa\":\"بطری دمیده\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":76,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":76,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":76,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":76,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"pipe\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(78, 'shakuhachi', 'Shakuhachi', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Pipe\",\"program\":{\"number\":77,\"display_number\":78},\"names\":{\"en\":\"Shakuhachi\",\"fa\":\"شاکوهاچی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":77,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":77,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":77,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":77,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"pipe\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(79, 'whistle', 'Whistle', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Pipe\",\"program\":{\"number\":78,\"display_number\":79},\"names\":{\"en\":\"Whistle\",\"fa\":\"سوت\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":78,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":78,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":78,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":78,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"pipe\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(80, 'ocarina', 'Ocarina', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Pipe\",\"program\":{\"number\":79,\"display_number\":80},\"names\":{\"en\":\"Ocarina\",\"fa\":\"اوکارینا\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":79,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":79,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":79,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":79,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"pipe\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(81, 'lead_1_square', 'Lead 1 (square)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Lead\",\"program\":{\"number\":80,\"display_number\":81},\"names\":{\"en\":\"Lead 1 (square)\",\"fa\":\"لید ۱ (موج مربعی)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":80,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":80,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":80,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":80,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_lead\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(82, 'lead_2_sawtooth', 'Lead 2 (sawtooth)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Lead\",\"program\":{\"number\":81,\"display_number\":82},\"names\":{\"en\":\"Lead 2 (sawtooth)\",\"fa\":\"لید ۲ (موج دندانه‌اره‌ای)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":81,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":81,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":81,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":81,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_lead\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(83, 'lead_3_calliope', 'Lead 3 (calliope)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Lead\",\"program\":{\"number\":82,\"display_number\":83},\"names\":{\"en\":\"Lead 3 (calliope)\",\"fa\":\"لید ۳ (کالیوپ)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":82,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":82,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":82,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":82,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_lead\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(84, 'lead_4_chiff', 'Lead 4 (chiff)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Lead\",\"program\":{\"number\":83,\"display_number\":84},\"names\":{\"en\":\"Lead 4 (chiff)\",\"fa\":\"لید ۴ (چیف)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":83,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":83,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":83,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":83,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_lead\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(85, 'lead_5_charang', 'Lead 5 (charang)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Lead\",\"program\":{\"number\":84,\"display_number\":85},\"names\":{\"en\":\"Lead 5 (charang)\",\"fa\":\"لید ۵ (چارنگ)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":84,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":84,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":84,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":84,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_lead\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(86, 'lead_6_voice', 'Lead 6 (voice)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Lead\",\"program\":{\"number\":85,\"display_number\":86},\"names\":{\"en\":\"Lead 6 (voice)\",\"fa\":\"لید ۶ (صدایی)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":85,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":85,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":85,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":85,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_lead\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(87, 'lead_7_fifths', 'Lead 7 (fifths)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Lead\",\"program\":{\"number\":86,\"display_number\":87},\"names\":{\"en\":\"Lead 7 (fifths)\",\"fa\":\"لید ۷ (پنجم‌ها)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":86,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":86,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":86,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":86,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_lead\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(88, 'lead_8_bass_plus_lead', 'Lead 8 (bass + lead)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Lead\",\"program\":{\"number\":87,\"display_number\":88},\"names\":{\"en\":\"Lead 8 (bass + lead)\",\"fa\":\"لید ۸ (باس و لید)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":87,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":87,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":87,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":87,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_lead\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(89, 'pad_1_new_age', 'Pad 1 (new age)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Pad\",\"program\":{\"number\":88,\"display_number\":89},\"names\":{\"en\":\"Pad 1 (new age)\",\"fa\":\"پد ۱ (نیو ایج)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":88,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":88,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":88,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":88,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_pad\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(90, 'pad_2_warm', 'Pad 2 (warm)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Pad\",\"program\":{\"number\":89,\"display_number\":90},\"names\":{\"en\":\"Pad 2 (warm)\",\"fa\":\"پد ۲ (گرم)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":89,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":89,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":89,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":89,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_pad\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(91, 'pad_3_polysynth', 'Pad 3 (polysynth)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Pad\",\"program\":{\"number\":90,\"display_number\":91},\"names\":{\"en\":\"Pad 3 (polysynth)\",\"fa\":\"پد ۳ (پلی‌سینت)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":90,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":90,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":90,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":90,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_pad\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(92, 'pad_4_choir', 'Pad 4 (choir)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Pad\",\"program\":{\"number\":91,\"display_number\":92},\"names\":{\"en\":\"Pad 4 (choir)\",\"fa\":\"پد ۴ (کُر)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":91,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":91,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":91,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":91,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_pad\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(93, 'pad_5_bowed', 'Pad 5 (bowed)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Pad\",\"program\":{\"number\":92,\"display_number\":93},\"names\":{\"en\":\"Pad 5 (bowed)\",\"fa\":\"پد ۵ (آرشه‌ای)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":92,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":92,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":92,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":92,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_pad\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(94, 'pad_6_metallic', 'Pad 6 (metallic)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Pad\",\"program\":{\"number\":93,\"display_number\":94},\"names\":{\"en\":\"Pad 6 (metallic)\",\"fa\":\"پد ۶ (فلزی)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":93,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":93,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":93,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":93,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_pad\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(95, 'pad_7_halo', 'Pad 7 (halo)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Pad\",\"program\":{\"number\":94,\"display_number\":95},\"names\":{\"en\":\"Pad 7 (halo)\",\"fa\":\"پد ۷ (هاله)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":94,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":94,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":94,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":94,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_pad\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(96, 'pad_8_sweep', 'Pad 8 (sweep)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Pad\",\"program\":{\"number\":95,\"display_number\":96},\"names\":{\"en\":\"Pad 8 (sweep)\",\"fa\":\"پد ۸ (سوییپ)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":95,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":95,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":95,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":95,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_pad\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(97, 'fx_1_rain', 'FX 1 (rain)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Effects\",\"program\":{\"number\":96,\"display_number\":97},\"names\":{\"en\":\"FX 1 (rain)\",\"fa\":\"افکت ۱ (باران)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":96,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":96,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":96,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":96,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_effects\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(98, 'fx_2_soundtrack', 'FX 2 (soundtrack)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Effects\",\"program\":{\"number\":97,\"display_number\":98},\"names\":{\"en\":\"FX 2 (soundtrack)\",\"fa\":\"افکت ۲ (موسیقی متن)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":97,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":97,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":97,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":97,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_effects\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(99, 'fx_3_crystal', 'FX 3 (crystal)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Effects\",\"program\":{\"number\":98,\"display_number\":99},\"names\":{\"en\":\"FX 3 (crystal)\",\"fa\":\"افکت ۳ (کریستال)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":98,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":98,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":98,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":98,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_effects\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(100, 'fx_4_atmosphere', 'FX 4 (atmosphere)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Effects\",\"program\":{\"number\":99,\"display_number\":100},\"names\":{\"en\":\"FX 4 (atmosphere)\",\"fa\":\"افکت ۴ (فضا)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":99,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":99,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":99,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":99,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_effects\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(101, 'fx_5_brightness', 'FX 5 (brightness)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Effects\",\"program\":{\"number\":100,\"display_number\":101},\"names\":{\"en\":\"FX 5 (brightness)\",\"fa\":\"افکت ۵ (درخشندگی)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":100,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":100,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":100,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":100,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_effects\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(102, 'fx_6_goblins', 'FX 6 (goblins)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Effects\",\"program\":{\"number\":101,\"display_number\":102},\"names\":{\"en\":\"FX 6 (goblins)\",\"fa\":\"افکت ۶ (گابلین‌ها)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":101,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":101,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":101,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":101,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_effects\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(103, 'fx_7_echoes', 'FX 7 (echoes)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Effects\",\"program\":{\"number\":102,\"display_number\":103},\"names\":{\"en\":\"FX 7 (echoes)\",\"fa\":\"افکت ۷ (پژواک)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":102,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":102,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":102,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":102,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_effects\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(104, 'fx_8_scifi', 'FX 8 (sci-fi)', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Synth Effects\",\"program\":{\"number\":103,\"display_number\":104},\"names\":{\"en\":\"FX 8 (sci-fi)\",\"fa\":\"افکت ۸ (علمی‌تخیلی)\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":103,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":103,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":103,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":103,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"synth_effects\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(105, 'sitar', 'Sitar', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Ethnic\",\"program\":{\"number\":104,\"display_number\":105},\"names\":{\"en\":\"Sitar\",\"fa\":\"سیتار\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":104,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":104,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":104,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":104,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"ethnic\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(106, 'banjo', 'Banjo', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Ethnic\",\"program\":{\"number\":105,\"display_number\":106},\"names\":{\"en\":\"Banjo\",\"fa\":\"بانجو\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":105,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":105,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":105,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":105,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"ethnic\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(107, 'shamisen', 'Shamisen', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Ethnic\",\"program\":{\"number\":106,\"display_number\":107},\"names\":{\"en\":\"Shamisen\",\"fa\":\"شامیسن\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":106,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":106,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":106,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":106,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"ethnic\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(108, 'koto', 'Koto', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Ethnic\",\"program\":{\"number\":107,\"display_number\":108},\"names\":{\"en\":\"Koto\",\"fa\":\"کوتو\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":107,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":107,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":107,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":107,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"ethnic\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(109, 'kalimba', 'Kalimba', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Ethnic\",\"program\":{\"number\":108,\"display_number\":109},\"names\":{\"en\":\"Kalimba\",\"fa\":\"کالیمبا\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":108,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":108,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":108,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":108,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"ethnic\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(110, 'bag_pipe', 'Bag pipe', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Ethnic\",\"program\":{\"number\":109,\"display_number\":110},\"names\":{\"en\":\"Bag pipe\",\"fa\":\"نی‌انبان\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":109,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":109,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":109,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":109,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"ethnic\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(111, 'fiddle', 'Fiddle', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Ethnic\",\"program\":{\"number\":110,\"display_number\":111},\"names\":{\"en\":\"Fiddle\",\"fa\":\"فیدل\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":110,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":110,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":110,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":110,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"ethnic\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}');
INSERT INTO `midi_instrument` (`id_instrument`, `slug`, `name`, `data`) VALUES
(112, 'shanai', 'Shanai', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Ethnic\",\"program\":{\"number\":111,\"display_number\":112},\"names\":{\"en\":\"Shanai\",\"fa\":\"شهنای\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":111,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":111,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":111,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":111,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"ethnic\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(113, 'tinkle_bell', 'Tinkle Bell', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Percussive\",\"program\":{\"number\":112,\"display_number\":113},\"names\":{\"en\":\"Tinkle Bell\",\"fa\":\"زنگوله\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":112,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":112,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":112,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":112,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"percussive\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(114, 'agogo', 'Agogo', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Percussive\",\"program\":{\"number\":113,\"display_number\":114},\"names\":{\"en\":\"Agogo\",\"fa\":\"آگوگو\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":113,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":113,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":113,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":113,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"percussive\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(115, 'steel_drums', 'Steel Drums', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Percussive\",\"program\":{\"number\":114,\"display_number\":115},\"names\":{\"en\":\"Steel Drums\",\"fa\":\"درامز فولادی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":114,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":114,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":114,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":114,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"percussive\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(116, 'woodblock', 'Woodblock', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Percussive\",\"program\":{\"number\":115,\"display_number\":116},\"names\":{\"en\":\"Woodblock\",\"fa\":\"بلوک چوبی\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":115,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":115,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":115,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":115,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"percussive\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(117, 'taiko_drum', 'Taiko Drum', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Percussive\",\"program\":{\"number\":116,\"display_number\":117},\"names\":{\"en\":\"Taiko Drum\",\"fa\":\"طبل تایکو\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":116,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":116,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":116,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":116,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"percussive\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(118, 'melodic_tom', 'Melodic Tom', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Percussive\",\"program\":{\"number\":117,\"display_number\":118},\"names\":{\"en\":\"Melodic Tom\",\"fa\":\"تام ملودیک\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":117,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":117,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":117,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":117,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"percussive\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(119, 'synth_drum', 'Synth Drum', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Percussive\",\"program\":{\"number\":118,\"display_number\":119},\"names\":{\"en\":\"Synth Drum\",\"fa\":\"درام سینتی‌سایزر\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":118,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":118,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":118,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":118,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"percussive\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(120, 'reverse_cymbal', 'Reverse Cymbal', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Percussive\",\"program\":{\"number\":119,\"display_number\":120},\"names\":{\"en\":\"Reverse Cymbal\",\"fa\":\"سنج معکوس\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":119,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":119,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":119,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":119,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"percussive\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(121, 'guitar_fret_noise', 'Guitar Fret Noise', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Sound Effects\",\"program\":{\"number\":120,\"display_number\":121},\"names\":{\"en\":\"Guitar Fret Noise\",\"fa\":\"صدای فرت گیتار\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":120,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":120,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":120,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":120,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"sound_effects\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(122, 'breath_noise', 'Breath Noise', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Sound Effects\",\"program\":{\"number\":121,\"display_number\":122},\"names\":{\"en\":\"Breath Noise\",\"fa\":\"صدای تنفس\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":121,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":121,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":121,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":121,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"sound_effects\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(123, 'seashore', 'Seashore', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Sound Effects\",\"program\":{\"number\":122,\"display_number\":123},\"names\":{\"en\":\"Seashore\",\"fa\":\"صدای ساحل\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":122,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":122,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":122,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":122,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"sound_effects\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(124, 'bird_tweet', 'Bird Tweet', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Sound Effects\",\"program\":{\"number\":123,\"display_number\":124},\"names\":{\"en\":\"Bird Tweet\",\"fa\":\"صدای جیک‌جیک پرنده\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":123,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":123,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":123,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":123,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"sound_effects\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(125, 'telephone_ring', 'Telephone Ring', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Sound Effects\",\"program\":{\"number\":124,\"display_number\":125},\"names\":{\"en\":\"Telephone Ring\",\"fa\":\"زنگ تلفن\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":124,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":124,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":124,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":124,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"sound_effects\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(126, 'helicopter', 'Helicopter', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Sound Effects\",\"program\":{\"number\":125,\"display_number\":126},\"names\":{\"en\":\"Helicopter\",\"fa\":\"بالگرد\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":125,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":125,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":125,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":125,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"sound_effects\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(127, 'applause', 'Applause', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Sound Effects\",\"program\":{\"number\":126,\"display_number\":127},\"names\":{\"en\":\"Applause\",\"fa\":\"تشویق\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":126,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":126,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":126,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":126,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"sound_effects\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(128, 'gunshot', 'Gunshot', '{\"schema_version\":1,\"type\":\"melodic\",\"family\":\"Sound Effects\",\"program\":{\"number\":127,\"display_number\":128},\"names\":{\"en\":\"Gunshot\",\"fa\":\"صدای شلیک\"},\"aliases\":[],\"standards\":{\"GM1\":{\"program\":127,\"bank\":null,\"bank_behavior\":\"GM1 does not define Bank Select; use the default GM1 sound set.\"},\"GM2\":{\"bank\":{\"msb\":121,\"lsb\":0},\"program\":127,\"role\":\"gm1-compatible-base\"},\"GS\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":127,\"role\":\"capital-tone\"},\"XG\":{\"bank\":{\"msb\":0,\"lsb\":0},\"program\":127,\"role\":\"GM-compatible-bank\"}},\"tags\":[\"sound_effects\"],\"notes\":{\"en\":\"Canonical GM1 melodic program identity. Other standards may map one or more patches to this identity.\",\"fa\":\"هویت پایه برنامه ملودیک در GM1؛ استانداردهای دیگر می‌توانند یک یا چند پچ را به این ساز نگاشت کنند.\"}}'),
(129, 'standard_kit', 'Standard Kit', '{\"schema_version\":1,\"type\":\"drum_kit\",\"family\":\"Drum Kit\",\"names\":{\"en\":\"Standard Kit\",\"fa\":\"کیت استاندارد\"},\"program\":{\"number\":0},\"standards\":{\"GM2\":{\"bank\":{\"msb\":120,\"lsb\":0},\"program\":0,\"channel\":9,\"role\":\"percussion-kit\"},\"GM1\":{\"program\":0,\"bank\":null,\"channel\":9,\"role\":\"default-percussion-kit\",\"bank_behavior\":\"GM1 defines the default percussion kit; it does not define Bank Select.\"}},\"notes\":{\"en\":\"GM2 percussion kit selected on MIDI channel 10 (zero-based channel 9); not a melodic instrument.\",\"fa\":\"کیت پرکاشن GM2 روی کانال ۱۰ MIDI (شماره کانال صفرمبنا ۹) انتخاب می‌شود؛ ساز ملودیک نیست.\"},\"tags\":[\"drum_kit\",\"percussion\"]}'),
(130, 'room_kit', 'Room Kit', '{\"schema_version\":1,\"type\":\"drum_kit\",\"family\":\"Drum Kit\",\"names\":{\"en\":\"Room Kit\",\"fa\":\"کیت روم\"},\"program\":{\"number\":8},\"standards\":{\"GM2\":{\"bank\":{\"msb\":120,\"lsb\":0},\"program\":8,\"channel\":9,\"role\":\"percussion-kit\"}},\"notes\":{\"en\":\"GM2 percussion kit selected on MIDI channel 10 (zero-based channel 9); not a melodic instrument.\",\"fa\":\"کیت پرکاشن GM2 روی کانال ۱۰ MIDI (شماره کانال صفرمبنا ۹) انتخاب می‌شود؛ ساز ملودیک نیست.\"},\"tags\":[\"drum_kit\",\"percussion\"]}'),
(131, 'power_kit', 'Power Kit', '{\"schema_version\":1,\"type\":\"drum_kit\",\"family\":\"Drum Kit\",\"names\":{\"en\":\"Power Kit\",\"fa\":\"کیت پاور\"},\"program\":{\"number\":16},\"standards\":{\"GM2\":{\"bank\":{\"msb\":120,\"lsb\":0},\"program\":16,\"channel\":9,\"role\":\"percussion-kit\"}},\"notes\":{\"en\":\"GM2 percussion kit selected on MIDI channel 10 (zero-based channel 9); not a melodic instrument.\",\"fa\":\"کیت پرکاشن GM2 روی کانال ۱۰ MIDI (شماره کانال صفرمبنا ۹) انتخاب می‌شود؛ ساز ملودیک نیست.\"},\"tags\":[\"drum_kit\",\"percussion\"]}'),
(132, 'electronic_kit', 'Electronic Kit', '{\"schema_version\":1,\"type\":\"drum_kit\",\"family\":\"Drum Kit\",\"names\":{\"en\":\"Electronic Kit\",\"fa\":\"کیت الکترونیک\"},\"program\":{\"number\":24},\"standards\":{\"GM2\":{\"bank\":{\"msb\":120,\"lsb\":0},\"program\":24,\"channel\":9,\"role\":\"percussion-kit\"}},\"notes\":{\"en\":\"GM2 percussion kit selected on MIDI channel 10 (zero-based channel 9); not a melodic instrument.\",\"fa\":\"کیت پرکاشن GM2 روی کانال ۱۰ MIDI (شماره کانال صفرمبنا ۹) انتخاب می‌شود؛ ساز ملودیک نیست.\"},\"tags\":[\"drum_kit\",\"percussion\"]}'),
(133, 'tr808_kit', 'TR-808 Kit', '{\"schema_version\":1,\"type\":\"drum_kit\",\"family\":\"Drum Kit\",\"names\":{\"en\":\"TR-808 Kit\",\"fa\":\"کیت تی‌آر ۸۰۸\"},\"program\":{\"number\":25},\"standards\":{\"GM2\":{\"bank\":{\"msb\":120,\"lsb\":0},\"program\":25,\"channel\":9,\"role\":\"percussion-kit\"}},\"notes\":{\"en\":\"GM2 percussion kit selected on MIDI channel 10 (zero-based channel 9); not a melodic instrument.\",\"fa\":\"کیت پرکاشن GM2 روی کانال ۱۰ MIDI (شماره کانال صفرمبنا ۹) انتخاب می‌شود؛ ساز ملودیک نیست.\"},\"tags\":[\"drum_kit\",\"percussion\"]}'),
(134, 'jazz_kit', 'Jazz Kit', '{\"schema_version\":1,\"type\":\"drum_kit\",\"family\":\"Drum Kit\",\"names\":{\"en\":\"Jazz Kit\",\"fa\":\"کیت جَز\"},\"program\":{\"number\":32},\"standards\":{\"GM2\":{\"bank\":{\"msb\":120,\"lsb\":0},\"program\":32,\"channel\":9,\"role\":\"percussion-kit\"}},\"notes\":{\"en\":\"GM2 percussion kit selected on MIDI channel 10 (zero-based channel 9); not a melodic instrument.\",\"fa\":\"کیت پرکاشن GM2 روی کانال ۱۰ MIDI (شماره کانال صفرمبنا ۹) انتخاب می‌شود؛ ساز ملودیک نیست.\"},\"tags\":[\"drum_kit\",\"percussion\"]}'),
(135, 'brush_kit', 'Brush Kit', '{\"schema_version\":1,\"type\":\"drum_kit\",\"family\":\"Drum Kit\",\"names\":{\"en\":\"Brush Kit\",\"fa\":\"کیت براش\"},\"program\":{\"number\":40},\"standards\":{\"GM2\":{\"bank\":{\"msb\":120,\"lsb\":0},\"program\":40,\"channel\":9,\"role\":\"percussion-kit\"}},\"notes\":{\"en\":\"GM2 percussion kit selected on MIDI channel 10 (zero-based channel 9); not a melodic instrument.\",\"fa\":\"کیت پرکاشن GM2 روی کانال ۱۰ MIDI (شماره کانال صفرمبنا ۹) انتخاب می‌شود؛ ساز ملودیک نیست.\"},\"tags\":[\"drum_kit\",\"percussion\"]}'),
(136, 'orchestra_kit', 'Orchestra Kit', '{\"schema_version\":1,\"type\":\"drum_kit\",\"family\":\"Drum Kit\",\"names\":{\"en\":\"Orchestra Kit\",\"fa\":\"کیت ارکستر\"},\"program\":{\"number\":48},\"standards\":{\"GM2\":{\"bank\":{\"msb\":120,\"lsb\":0},\"program\":48,\"channel\":9,\"role\":\"percussion-kit\"}},\"notes\":{\"en\":\"GM2 percussion kit selected on MIDI channel 10 (zero-based channel 9); not a melodic instrument.\",\"fa\":\"کیت پرکاشن GM2 روی کانال ۱۰ MIDI (شماره کانال صفرمبنا ۹) انتخاب می‌شود؛ ساز ملودیک نیست.\"},\"tags\":[\"drum_kit\",\"percussion\"]}'),
(137, 'sfx_kit', 'Sound Effects Kit', '{\"schema_version\":1,\"type\":\"drum_kit\",\"family\":\"Drum Kit\",\"names\":{\"en\":\"Sound Effects Kit\",\"fa\":\"کیت افکت صوتی\"},\"program\":{\"number\":56},\"standards\":{\"GM2\":{\"bank\":{\"msb\":120,\"lsb\":0},\"program\":56,\"channel\":9,\"role\":\"percussion-kit\"}},\"notes\":{\"en\":\"GM2 percussion kit selected on MIDI channel 10 (zero-based channel 9); not a melodic instrument.\",\"fa\":\"کیت پرکاشن GM2 روی کانال ۱۰ MIDI (شماره کانال صفرمبنا ۹) انتخاب می‌شود؛ ساز ملودیک نیست.\"},\"tags\":[\"drum_kit\",\"percussion\"]}');

-- --------------------------------------------------------

--
-- Table structure for table `song`
--

CREATE TABLE `song` (
  `id_song` int(11) NOT NULL,
  `song_name` varchar(100) NOT NULL,
  `song_data` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `song_act` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

--
-- Dumping data for table `song`
--

INSERT INTO `song` (`id_song`, `song_name`, `song_data`, `song_act`) VALUES
(1, 'Hey Hey Look at Me', '{\"xml\": [\"ghasedakha - tab-tab-abasi.musicxml\"], \"lrc\": [\"تاب، تاب، تاب بازی\\\\nخدا منو نندازی\"], \"ins\": [1], \"names\": {\"en\": \"Hey Hey Look at Me\", \"fa\": \"تاب، تاب، تاب بازی\"}}', 1),
(2, 'Rain, Rain Go Away', '{\"xml\": [\"ghasedakha - zaghi-kojayi.musicxml\"], \"lrc\": [], \"ins\": [1], \"names\": {\"en\": \"Rain, Rain Go Away\", \"fa\": \"زاغی کجایی؟\"}}', 1),
(3, 'Hot Cross Buns', '{\"xml\": [\"ghasedakha - hot-cross-buns.musicxml\"], \"lrc\": [], \"ins\": [1], \"names\": {\"en\": \"Hot Cross Buns\", \"fa\": \"پیشی جون\"}}', 1),
(4, 'Row Row Your Boat', '{\"xml\": [\"ghasedakha - row-row-your-boat.musicxml\"], \"lrc\": [], \"ins\": [1], \"names\": {\"en\": \"Row Row Your Boat\", \"fa\": \"قایقران\"}}', 1),
(5, 'Hey Hey Look at Me', '{\"xml\": [\"recorder - tab-tab-tabbazi.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Hey Hey Look at Me\", \"fa\": \"تاب، تاب، تاب بازی\"}}', 1),
(6, 'Hey Hey Look at Me', '{\"xml\": [\"violin_for_all- tab_tab_abasi.musicxml\"], \"lrc\": [\"تاب، تاب، تاب بازی کوچولوی ناز نازی خُدا مَنو نندازی تاب، تاب، تاب بازی Hey Hey Look at Me American Folk Song Hey! Hey! Look At Me You Can Swing After Me\"], \"ins\": [0], \"names\": {\"en\": \"Hey Hey Look at Me\", \"fa\": \"تاب، تاب، تاب بازی\"}}', 1),
(7, 'Exercise 01 (Whole Note)', '{\"xml\": [\"violin_for_all-01.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 01 (Whole Note)\", \"fa\": \"01 تمرین\"}}', 1),
(12, 'SUO-GAN', '{\"xml\": [\"violin_for_all-suo_gan.musicxml\"], \"lrc\": [\"Gently sleep, Rest your head. Gently sleep, In your bed. Gently sleep, Night is near, Gently sleep, Night is here.\"], \"ins\": [0], \"names\": {\"en\": \"SUO-GAN\", \"fa\": \"لالایی شوگان\"}}', 1),
(13, 'Exercise 02 (A)', '{\"xml\": [\"violin_for_all-02.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 02 (A)\", \"fa\": \"02 تمرین\"}}', 1),
(14, 'Exercise 03 (Half Note)', '{\"xml\": [\"violin_for_all-03.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 03 (Half Note)\", \"fa\": \"03 تمرین\"}}', 1),
(15, 'Happy Birthday To You', '{\"xml\": [\"violin_for_all-happy_birthday.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Happy Birthday To You\", \"fa\": \"تولدت مبارک\"}}', 1),
(16, 'Majnoon Nabodom', '{\"xml\": [\"violin_for_all-majnon_nabodom.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Majnoon Nabodom\", \"fa\": \"مجنون نبودم\"}}', 1),
(17, 'I’m here', '{\"xml\": [\"violin for all - man inja.musicxml\"], \"lrc\": [\"من اینجا تو آنجا روی درخت نشستی من پایین تو بالا از اون بالا نیُفتی\"], \"ins\": [0], \"names\": {\"en\": \"I’m here\", \"fa\": \"من اینجا تو آنجا\"}}', 1),
(18, 'Hot Cross Buns', '{\"xml\": [\"violin for all - hot cross buns.musicxml\"], \"lrc\": [\"پیشی جون پیشی جون بیا با هم بریم بازی تو ایوون\"], \"ins\": [0], \"names\": {\"en\": \"Hot Cross Buns\", \"fa\": \"پیشی جون\"}}', 1),
(19, 'Mary Had a Little Lamb', '{\"xml\": [\"violin for all - khorshid khanoom.musicxml\"], \"lrc\": [\"خورشید خانوم آفتاب کن آفتاب کن آفتاب کن خورشید خانومِ زیبا به ما نگاه کُن\"], \"ins\": [0], \"names\": {\"en\": \"Mary Had a Little Lamb\", \"fa\": \"خورشید خانم\"}}', 1),
(20, 'Donkeys Love Carrots', '{\"xml\": [\"violin for all - donkeys and carrots.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Donkeys Love Carrots\", \"fa\": \"الاغ ها هویج دوست دارند\"}}', 1),
(21, '', '{\"xml\": [\"violin for all - ghorbaghe.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"\", \"fa\": \"قورباغه کوچولو\"}}', 1),
(22, 'When The Circus Comes To Town', '{\"xml\": [\"violin for all - circus comes.musicxml\\r\\n\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"When The Circus Comes To Town\", \"fa\": \"سیرک در شهر\"}}', 1),
(23, 'Snowfight', '{\"xml\": [\"violin for all - barf bazi.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Snowfight\", \"fa\": \"برف بازی\"}}', 1),
(24, 'Lullaby', '{\"xml\": [\"violin for all - lalayi.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Lullaby\", \"fa\": \"لالایی\"}}', 1),
(25, 'Le violon 1 (32) - Mathieu Crickboom', '{\"xml\": [\"violin for all - le violon 1 (32).musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Le violon 1 (32) - Mathieu Crickboom\", \"fa\": \"تمرین 32 کتاب ل ویولن 1\"}}', 1),
(26, 'Row Row Row Your Boat', '{\"xml\": [\"violin for all - row row row your boat.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Row Row Row Your Boat\", \"fa\": \"قایقران\"}}', 1),
(27, 'Au Clair de la Lune (Jean Baptiste Lully)', '{\"xml\": [\"violin for all - mah to asemone.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Au Clair de la Lune (Jean Baptiste Lully)\", \"fa\": \"ماه تو آسمونه\"}}', 1),
(28, 'Dodo I’enfant Do', '{\"xml\": [\"violin for all - dodo I’enfant do.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Dodo I’enfant Do\", \"fa\": \"بارون\"}}', 1),
(29, 'Aura Lee (first part)', '{\"xml\": [\"violin for all - aura lee.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Aura Lee (first part)\", \"fa\": \"بچه ی بازیگوش\"}}', 1),
(30, 'Baroon Baroone', '{\"xml\": [\"violin for all - baroon barooneh.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Baroon Baroone\", \"fa\": \"بارون بارونه\"}}', 1),
(31, 'Chair Game Song', '{\"xml\": [\"violin for all - sandali bazi.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Chair Game Song\", \"fa\": \"صندلی بازی\"}}', 1),
(32, 'Snowman', '{\"xml\": [\"violin for all - snowman.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Snowman\", \"fa\": \"آدم برفی\"}}', 1),
(33, 'Sweetly Sings The Donkey', '{\"xml\": [\"violin for all - sweetly sings the donkey.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Sweetly Sings The Donkey\", \"fa\": \"ویولن قشنگ من\"}}', 1),
(34, 'Good King Wenceslas (first part)', '{\"xml\": [\"violin for all - good king wenceslas (D).musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Good King Wenceslas (first part)\", \"fa\": \"شاهزاده ی مهربون\"}}', 1),
(35, 'Lucy Locket', '{\"xml\": [\"violin for all - lucy locket.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Lucy Locket\", \"fa\": \"بادبادکها\"}}', 1),
(36, 'Jingle Bells (1857 J.S.Perpont)', '{\"xml\": [\"violin for all - jingle bells.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Jingle Bells (1857 J.S.Perpont)\", \"fa\": \"جینگل بلز\"}}', 1),
(37, 'Dreidel, Dreidel', '{\"xml\": [\"violin for all - dreidel.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Dreidel, Dreidel\", \"fa\": \"دریدل، دریدل\"}}', 1),
(38, 'Bohemian Folk Song', '{\"xml\": [\"violin for all - bohemian folk song.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Bohemian Folk Song\", \"fa\": \"محلی بوهمیا\"}}', 1),
(39, 'Frog in the Meadow', '{\"xml\": [\"violin for all - frog in the meadow.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Frog in the Meadow\", \"fa\": \"قورباغه در مزرعه\"}}', 1),
(40, 'Brother John', '{\"xml\": [\"violin for all - brother john.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Brother John\", \"fa\": \"داداش جونم\"}}', 1),
(41, 'Twinkle, Twinkle', '{\"xml\": [\"violin for all - twinkle twinkle.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Twinkle, Twinkle\", \"fa\": \"ساعت\"}}', 1),
(42, 'MacDonald Had a Farm', '{\"xml\": [\"violin for all - old macdonald.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"MacDonald Had a Farm\", \"fa\": \"پیرمرد مهربون\"}}', 1),
(43, 'Kookaburra', '{\"xml\": [\"violin for all - kookaburra.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Kookaburra\", \"fa\": \"کوکابورا\"}}', 1),
(44, 'London Bridge', '{\"xml\": [\"violin for all - london bridge.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"London Bridge\", \"fa\": \"پُل لندن\"}}', 1),
(45, 'Rise Sugar Rise', '{\"xml\": [\"violin for all - rise sugar rise.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Rise Sugar Rise\", \"fa\": \"دوتایی\"}}', 1),
(46, 'Snake Charmer (1845)', '{\"xml\": [\"violin for all - snake charmer.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Snake Charmer (1845)\", \"fa\": \"مارگیر\"}}', 1),
(47, 'Finger Family', '{\"xml\": [\"violin for all - finger family.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Finger Family\", \"fa\": \"خانواده بند انگشتی\"}}', 1),
(48, 'Little Teapot', '{\"xml\": [\"violin for all - little teapot.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Little Teapot\", \"fa\": \"قوری کوچولو\"}}', 1),
(49, 'Snowfight (S.Baghtcheban)', '{\"xml\": [\"violin for all - barf bazi - s.baghcheban.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Snowfight (S.Baghtcheban)\", \"fa\": \"برف بازی (باغچه بان)\"}}', 1),
(50, 'Czech Republic Folk Song', '{\"xml\": [\"violin for all - czech republic.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Czech Republic Folk Song\", \"fa\": \"سرود چک\"}}', 1),
(51, 'Alle meine Entchen (German Folk Song)', '{\"xml\": [\"violin for all - bache haye iran.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Alle meine Entchen (German Folk Song)\", \"fa\": \"بچه های ایران\"}}', 1),
(52, 'Teran (S.Baghtcheban)', '{\"xml\": [\"violin for all - train - s.baghcheban.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Teran (S.Baghtcheban)\", \"fa\": \"تِرَن (ثمین باغچه بان)\"}}', 1),
(53, 'Hungarian Folk Song', '{\"xml\": [\"violin for all - man bozi daram.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Hungarian Folk Song\", \"fa\": \"من بزی دارم\"}}', 1),
(54, 'Exercise 04 (Whole & Half Note)', '{\"xml\": [\"violin_for_all-04.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 04 (Whole & Half Note)\", \"fa\": \"04 تمرین\"}}', 1),
(55, 'Exercise 05', '{\"xml\": [\"violin_for_all-05.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 05\", \"fa\": \"05 تمرین\"}}', 1),
(56, 'Exercise 06', '{\"xml\": [\"violin_for_all-06.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 06\", \"fa\": \"06 تمرین\"}}', 1),
(57, 'Exercise 07 (Half Rest)', '{\"xml\": [\"violin_for_all-07.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 07 (Half Rest)\", \"fa\": \"07 تمرین\"}}', 1),
(58, 'Exercise 08', '{\"xml\": [\"violin_for_all-08.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 08\", \"fa\": \"08 تمرین\"}}', 1),
(59, 'Exercise 09 ', '{\"xml\": [\"violin_for_all-09.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 09 \", \"fa\": \"09 تمرین\"}}', 1),
(60, 'Exercise 10 (Whole Rest)', '{\"xml\": [\"violin_for_all-10.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 10 (Whole Rest)\", \"fa\": \"10 تمرین\"}}', 1),
(61, 'Exercise 11 (Quarter Note)', '{\"xml\": [\"violin_for_all-11.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 11 (Quarter Note)\", \"fa\": \"11 تمرین\"}}', 1),
(62, 'Exercise 12 (Quarter Rest)', '{\"xml\": [\"violin_for_all-12.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 12 (Quarter Rest)\", \"fa\": \"12 تمرین\"}}', 1),
(63, 'Exercise 13 (Pizzicato)', '{\"xml\": [\"violin_for_all-13.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 13 (Pizzicato)\", \"fa\": \"13 تمرین\"}}', 1),
(64, 'Exercise 14 (B - pizz. & arco)', '{\"xml\": [\"violin_for_all-14.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 14 (B - pizz. & arco)\", \"fa\": \"14 تمرین\"}}', 1),
(65, 'Exercise 15 (A B)', '{\"xml\": [\"violin_for_all-15.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 15 (A B)\", \"fa\": \"15 تمرین\"}}', 1),
(66, 'Exercise 16 (A B)', '{\"xml\": [\"violin_for_all-16.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 16 (A B)\", \"fa\": \"16 تمرین\"}}', 1),
(67, 'Exercise 17 (C#)', '{\"xml\": [\"violin_for_all-17.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 17 (C#)\", \"fa\": \"17 تمرین\"}}', 1),
(68, 'Exercise 18 (C#)', '{\"xml\": [\"violin_for_all-18.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 18 (C#)\", \"fa\": \"18 تمرین\"}}', 1),
(69, 'Exercise 19 (C#)', '{\"xml\": [\"violin_for_all-19.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 19 (C#)\", \"fa\": \"19 تمرین\"}}', 1),
(70, 'Exercise 20 (C#)', '{\"xml\": [\"violin_for_all-20.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 20 (C#)\", \"fa\": \"20 تمرین\"}}', 1),
(71, 'Cuckoo', '{\"xml\": [\"violin for all - cuckoo.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Cuckoo\", \"fa\": \"میخونه بوف\"}}', 1),
(72, 'Aroosak Joon (S.Baghtcheban)', '{\"xml\": [\"violin for all - aroosak joon.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Aroosak Joon (S.Baghtcheban)\", \"fa\": \"عروسک جون\"}}', 1),
(73, 'Lullaby (J.Brahms)', '{\"xml\": [\"violin for all - lullaby brahms.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Lullaby (J.Brahms)\", \"fa\": \"لالایی (برامز)\"}}', 1),
(74, 'My Song (Folk Song)', '{\"xml\": [\"violin for all - my song.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"My Song (Folk Song)\", \"fa\": \"آهـنگ من\"}}', 1),
(75, 'Muffin Man', '{\"xml\": [\"violin for all - muffin man.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Muffin Man\", \"fa\": \"قناد باشی\"}}', 1),
(76, 'The Farmer In the Dell', '{\"xml\": [\"violin for all - farmer In the dell.musicxml\\r\\n\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"The Farmer In the Dell\", \"fa\": \"باغبان در مزرعه\"}}', 1),
(77, 'The Wheels On The Bus', '{\"xml\": [\"violin for all - wheels on the bus.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"The Wheels On The Bus\", \"fa\": \"چرخ های اتوبوس\"}}', 1),
(78, 'Exercise 79 (Slur)', '{\"xml\": [\"violin_for_all-79.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 79 (Slur)\", \"fa\": \"79 تمرین\"}}', 1),
(79, 'Exercise 80 (Slur)', '{\"xml\": [\"violin_for_all-80.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 80 (Slur)\", \"fa\": \"80 تمرین\"}}', 1),
(80, 'Exercise 81 (Slur)', '{\"xml\": [\"violin_for_all-81.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 81 (Slur)\", \"fa\": \"81 تمرین\"}}', 1),
(81, 'Exercise 82 (Slur)', '{\"xml\": [\"violin_for_all-82.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 82 (Slur)\", \"fa\": \"82 تمرین\"}}', 1),
(82, 'Exercise 72 (D Major Scale)', '{\"xml\": [\"violin_for_all-72.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 72 (D Major Scale)\", \"fa\": \"72 تمرین\"}}', 1),
(83, 'Symphony No.9 (Ode To Joy)', '{\"xml\": [\"violin for all - ode to joy.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Symphony No.9 (Ode To Joy)\", \"fa\": \"ترانه شادی\"}}', 1),
(84, 'Exercise 71 (DA)', '{\"xml\": [\"violin_for_all-71.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 71 (DA)\", \"fa\": \"71 تمرین\"}}', 1),
(85, 'Exercise 30 (D)', '{\"xml\": [\"violin_for_all-30.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 30 (D)\", \"fa\": \"30 تمرین\"}}', 1),
(86, 'Exercise 27 (D)', '{\"xml\": [\"violin_for_all-27.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 27 (D)\", \"fa\": \"27 تمرین\"}}', 1),
(87, 'Exercise 29 (BCD)', '{\"xml\": [\"violin_for_all-29.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 29 (BCD)\", \"fa\": \"29 تمرین\"}}', 1),
(88, 'Le violon 1 (31) - Mathieu Crickboom', '{\"xml\": [\"violin for all - le violon 1 (31).musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Le violon 1 (31) - Mathieu Crickboom\", \"fa\": \"تمرین 31 کتاب ل ویولن 1\"}}', 1),
(89, 'Exercise 68 (DA)', '{\"xml\": [\"violin_for_all-68.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 68 (DA)\", \"fa\": \"68 تمرین\"}}', 1),
(90, 'Exercise 70 (DA)', '{\"xml\": [\"violin_for_all-70.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 70 (DA)\", \"fa\": \"70 تمرین\"}}', 1),
(91, 'Exercise 65 (DA)', '{\"xml\": [\"violin_for_all-65.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 65 (DA)\", \"fa\": \"65 تمرین\"}}', 1),
(92, 'Exercise 63 (DA)', '{\"xml\": [\"violin_for_all-63.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 63 (DA)\", \"fa\": \"63 تمرین\"}}', 1),
(93, 'Exercise 69 (DA)', '{\"xml\": [\"violin_for_all-69.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 69 (DA)\", \"fa\": \"69 تمرین\"}}', 1),
(94, 'Exercise 67 (DA)', '{\"xml\": [\"violin_for_all-67.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 67 (DA)\", \"fa\": \"67 تمرین\"}}', 1),
(95, 'Exercise 66 (DA)', '{\"xml\": [\"violin_for_all-66.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 66 (DA)\", \"fa\": \"66 تمرین\"}}', 1),
(96, 'Exercise 64 (DA)', '{\"xml\": [\"violin_for_all-64.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 64 (DA)\", \"fa\": \"64 تمرین\"}}', 1),
(97, 'Eine Kleine Nachtmusik (Motzart)', '{\"xml\": [\"violin for all - eine kleine nachtmusik.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Eine Kleine Nachtmusik (Motzart)\", \"fa\": \"موسیقی کوچک شبانه\"}}', 1),
(98, 'Pat & Mat', '{\"xml\": [\"violin for all - pat & mat.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Pat & Mat\", \"fa\": \"پَت و مَت\"}}', 1),
(99, 'Symphony No.40 (Mozart)', '{\"xml\": [\"violin for all - mozart symphony no 40.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Symphony No.40 (Mozart)\", \"fa\": \"سمفونی شماره 40\"}}', 1),
(100, 'Exercise 226 (Bb Major)', '{\"xml\": [\"violin_for_all-226.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 226 (Bb Major)\", \"fa\": \"226 تمرین\"}}', 1),
(101, 'Exercise 227 (Ab Major)', '{\"xml\": [\"violin_for_all-227.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 227 (Ab Major)\", \"fa\": \"227 تمرین\"}}', 1),
(102, 'Segodar (Birjand F.S)', '{\"xml\": [\"violin for all - segodar.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Segodar (Birjand F.S)\", \"fa\": \"سه گدار (بیرجندی)\"}}', 1),
(103, 'Simin Bari', '{\"xml\": [\"violin for all - simin bari.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Simin Bari\", \"fa\": \"سیمین بری\"}}', 1),
(104, 'Dokhtare Boyer Ahmadi', '{\"xml\": [\"violin for all - dokhtar boyerahmadi.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Dokhtare Boyer Ahmadi\", \"fa\": \"دختر بویراحمدی\"}}', 1),
(105, 'Greensleeves (16th-Century)', '{\"xml\": [\"violin for all - greensleeves.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Greensleeves (16th-Century)\", \"fa\": \"آستین سبز\"}}', 1),
(106, 'To Biyo (Nay Nayi)', '{\"xml\": [\"violin for all - nay nay.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"To Biyo (Nay Nayi)\", \"fa\": \"تو بیو (نای نایی)\"}}', 1),
(107, 'Molodejnaya', '{\"xml\": [\"violin for all - molodejnaya.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Molodejnaya\", \"fa\": \"مولودینایا (موسیقی فیلم ولگا)\"}}', 1),
(108, 'Exercise 223 (Double Stops)', '{\"xml\": [\"violin_for_all-223.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 223 (Double Stops)\", \"fa\": \"223 تمرین\"}}', 1),
(109, 'Exercise 224 (Double Stops)', '{\"xml\": [\"violin_for_all-224.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 224 (Double Stops)\", \"fa\": \"224 تمرین\"}}', 1),
(110, 'The Blue Danube (1867)', '{\"xml\": [\"violin for all - blue danube.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"The Blue Danube (1867)\", \"fa\": \"دانوب آبی\"}}', 1),
(111, 'Casatschok (Kozachok 16th century)', '{\"xml\": [\"violin for all - casatschok.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Casatschok (Kozachok 16th century)\", \"fa\": \"کاساچوک\"}}', 1),
(112, 'Pishdaramad-e Esfahan', '{\"xml\": [\"violin for all - pish daramad.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Pishdaramad-e Esfahan\", \"fa\": \"پیش درآمد اصفهان\"}}', 1),
(113, 'Küçələrə su səpmişəm', '{\"xml\": [\"violin for all - koche lar.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Küçələrə su səpmişəm\", \"fa\": \"کوچه لر\"}}', 1),
(114, 'Gole Sangam (1972)', '{\"xml\": [\"violin for all - gole sangam.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Gole Sangam (1972)\", \"fa\": \"گل سنگم\"}}', 1),
(115, 'Soltane Ghalbha (1968)', '{\"xml\": [\"violin for all - soltane ghalbha.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Soltane Ghalbha (1968)\", \"fa\": \"سلطان قلبها\"}}', 1),
(116, 'Shab Bekeyr Koochooloo', '{\"xml\": [\"violin for all - shab bekheyr.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Shab Bekeyr Koochooloo\", \"fa\": \"شب بخیر کوچولو\"}}', 1),
(117, 'Asmar Asmar', '{\"xml\": [\"violin for all - asmar asmar.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Asmar Asmar\", \"fa\": \"اسمر اسمر\"}}', 1),
(118, 'Ay Leyli Bavanem', '{\"xml\": [\"violin for all - ay leyli bavanem.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Ay Leyli Bavanem\", \"fa\": \"آی لیلی باوانم\"}}', 1),
(119, 'The Good the Bad the Ugly', '{\"xml\": [\"violin for all - the good the bad and the ugly.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"The Good the Bad the Ugly\", \"fa\": \"خوب، بد، زشت\"}}', 1),
(120, 'Baby Shark', '{\"xml\": [\"violin for all - baby shark.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Baby Shark\", \"fa\": \"بچه کوسه\"}}', 1),
(121, 'Ezel, Turkish TV Series', '{\"xml\": [\"violin for all - ezal.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Ezel, Turkish TV Series\", \"fa\": \"موسیقی سریال اِزل\"}}', 1),
(122, 'Song From A Secret Garden (1996)', '{\"xml\": [\"violin for all - secret garden.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Song From A Secret Garden (1996)\", \"fa\": \"باغ اسرار\"}}', 1),
(123, 'The Godfather (1972)', '{\"xml\": [\"violin for all - godfather.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"The Godfather (1972)\", \"fa\": \"پدر خوانده\"}}', 1),
(124, 'Aziz Joon', '{\"xml\": [\"violin for all - aziz joon.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Aziz Joon\", \"fa\": \"عزیز جون\"}}', 1),
(125, 'Hava Nagila', '{\"xml\": [\"violin for all - hava nagila.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Hava Nagila\", \"fa\": \"هاوا ناگیلا\"}}', 1),
(126, 'Nokia Ring Tune', '{\"xml\": [\"violin for all - nokia.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Nokia Ring Tune\", \"fa\": \"زنگ موبایل نوکیا\"}}', 1),
(127, 'Exercise 196 (A Major Scale)', '{\"xml\": [\"violin_for_all-196.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Exercise 196 (A Major Scale)\", \"fa\": \"196 تمرین\"}}', 1),
(128, 'Meadow Lands', '{\"xml\": [\"violin for all - meadow lands.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Meadow Lands\", \"fa\": \"چمن زار\"}}', 1),
(129, 'Au Clair de la Lune', '{\"xml\": [\"violin for all - au clair de la lune.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Au Clair de la Lune\", \"fa\": \"محلی فرانسوی\"}}', 1),
(130, 'Tavalodet Mobarak (H.B.D - 1972)', '{\"xml\": [\"violin for all - tavalod.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Tavalodet Mobarak (H.B.D - 1972)\", \"fa\": \"تولد، تولد، تولدت مبارک\"}}', 1),
(131, 'Dokhtar Shirazi', '{\"xml\": [], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Dokhtar Shirazi\", \"fa\": \"دختر شیرازی\"}}', 1),
(132, 'Rashid khan', '{\"xml\": [\"violin for all - rashid khan.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Rashid khan\", \"fa\": \"رشید خان\"}}', 1),
(133, 'Sabzezar', '{\"xml\": [\"violin for all - sabzezar.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Sabzezar\", \"fa\": \"سبزه زار\"}}', 1),
(134, 'Shokofe', '{\"xml\": [], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Shokofe\", \"fa\": \"شکوفه\"}}', 1),
(135, 'Shabe Tolani', '{\"xml\": [], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Shabe Tolani\", \"fa\": \"شب طولانی\"}}', 1),
(136, 'Game of Thrones', '{\"xml\": [], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Game of Thrones\", \"fa\": \"\"}}', 1),
(137, 'Lambada', '{\"xml\": [], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Lambada\", \"fa\": \"\"}}', 1),
(138, 'Itsy Bitsy Spider', '{\"xml\": [\"piano for kids - itsy bitsy spider.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Itsy Bitsy Spider\", \"fa\": \"بیتسیِ عنکبوت\"}}', 1),
(139, 'Old Macdonald', '{\"xml\": [\"piano for kids - old macdonald.musicxml\"], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Old Macdonald\", \"fa\": \"پیرمرد مهربون\"}}', 1),
(140, 'Ezel', '{\"xml\": [], \"lrc\": [], \"ins\": [0], \"names\": {\"en\": \"Ezel\", \"fa\": \"ازل\"}}', 1);

-- --------------------------------------------------------

--
-- Table structure for table `song2link`
--

CREATE TABLE `song2link` (
  `id_link_song` int(11) NOT NULL,
  `id_song` int(11) NOT NULL,
  `song_link` varchar(300) CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `act` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `song2link`
--

INSERT INTO `song2link` (`id_link_song`, `id_song`, `song_link`, `act`) VALUES
(1, 134, 'https://archive.org/download/Favorite_Songs_For_Piano_HamrahanPub/01%20Shokofeh%20-%20Favorite%20Songs%20For%20Piano.mp3', 1),
(2, 135, 'https://archive.org/download/Favorite_Songs_For_Piano_HamrahanPub/05%20Shabe%20Tolini%20-%20Favorite%20Songs%20For%20Piano.mp3', 1),
(3, 136, 'https://archive.org/download/Favorite_Songs_For_Piano_HamrahanPub/15%20Game%20Of%20Thrones%20-%20Favorite%20Songs%20For%20Piano.mp3', 1),
(4, 137, 'https://archive.org/download/Favorite_Songs_For_Piano_HamrahanPub/16%20Lambada%20-%20Favorite%20Songs%20For%20Piano.mp3', 1);

-- --------------------------------------------------------

--
-- Table structure for table `tlgrm_message`
--

CREATE TABLE `tlgrm_message` (
  `id_msg` int(11) NOT NULL,
  `update_id` bigint(20) NOT NULL,
  `msg_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `msg_txt` text CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `msg_date` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `tlgrm_message`
--

INSERT INTO `tlgrm_message` (`id_msg`, `update_id`, `msg_id`, `user_id`, `msg_txt`, `msg_date`) VALUES
(1, 806842969, 39, 7041591410, 'Hi Yaromeh', 1734374613),
(2, 806842970, 40, 5054762894, '/start', 1734374672),
(3, 806842971, 41, 5054762894, 'Hi', 1734374733),
(4, 806842967, 37, 7041591410, 'Jj', 1734367742),
(5, 806842972, 42, 5054762894, '/start', 1734388591);

-- --------------------------------------------------------

--
-- Table structure for table `user`
--

CREATE TABLE `user` (
  `id_user` int(11) NOT NULL,
  `id_tlg` bigint(20) NOT NULL DEFAULT 0,
  `u_name` varchar(100) DEFAULT NULL,
  `u_pass` varchar(255) NOT NULL,
  `f_name` varchar(100) NOT NULL,
  `l_name` varchar(100) NOT NULL,
  `u_email` varchar(100) DEFAULT NULL,
  `u_data` mediumtext NOT NULL,
  `user_token` int(11) NOT NULL DEFAULT 0,
  `u_ref` varchar(255) NOT NULL DEFAULT '0',
  `app_use` tinyint(4) NOT NULL DEFAULT 0,
  `user_log` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `tlg_photo` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `act` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- User account tables follow the same schema and token contracts as Hamrahang.
-- Scorika content types: song=0, book=1, author=2. History is song-only.
--
CREATE TABLE `user_devices` (
  `device_token` varchar(128) NOT NULL,
  `id_user` int(11) NOT NULL,
  `device_type` varchar(32) DEFAULT 'unknown',
  `device_label` varchar(128) DEFAULT NULL,
  `refresh_token_hash` char(64) NOT NULL,
  `ip` varchar(45) DEFAULT NULL,
  `created_at` int(11) NOT NULL,
  `last_active_at` int(11) NOT NULL,
  PRIMARY KEY (`device_token`),
  KEY `idx_user` (`id_user`),
  KEY `idx_refresh` (`refresh_token_hash`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE `user_favorites` (
  `id_user` int(11) NOT NULL,
  `item_type` tinyint(4) NOT NULL,
  `item_id` int(11) NOT NULL,
  `created_at` int(11) NOT NULL,
  PRIMARY KEY (`id_user`,`item_type`,`item_id`),
  KEY `idx_item` (`item_type`,`item_id`),
  KEY `idx_user_time` (`id_user`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `user_history` (
  `id_user` int(11) NOT NULL,
  `item_type` tinyint(4) NOT NULL,
  `item_id` int(11) NOT NULL,
  `played_at` int(11) NOT NULL,
  PRIMARY KEY (`id_user`,`item_type`,`item_id`),
  KEY `idx_user_time` (`id_user`,`played_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `user`
--

INSERT INTO `user` (`id_user`, `id_tlg`, `u_name`, `u_pass`, `f_name`, `l_name`, `u_email`, `u_data`, `user_token`, `u_ref`, `app_use`, `user_log`, `tlg_photo`, `act`) VALUES
(1, '5054762894', 'Yaromeh', '', 'Saeed', 'Yahyazadeh', NULL, '{}', 20000, '', 1, '{login:1734553873},{login:1734678359},{login:1734693668},{login:1734693668},{login:1734693668},{login:1734697755},{login:1734727986},{login:1734728154},{login:1734728968},{login:1734730257},{login:1734730283},{login:1734730842},{login:1734731068},{login:1734731201},{login:1734731422},{login:1734731435},{login:1734731596},{login:1734731792},{login:1734763218},{login:1734893125},{login:1734903252},{login:1734931298},{login:1734971297},{login:1734971582},{login:1734971721},{login:1734972694},{login:1735244740},{login:1735283338},{login:1735504989},{login:1735578803},{login:1735578803},{login:1735583862},{login:1735589910},{login:1735665404},{login:1735768157},{login:1735848721},{login:1735851779},{login:1735946868},{login:1736889541},{login:1737290344},{login:1737370938},{login:1737495291},{login:1737495415},{login:1737546593},{login:1737551765},{login:1737560201},{login:1737580078},{login:1737580798},{login:1737974731},{login:1740234245},{login:1740250470},{login:1744271589},{login:1746552534},{login:1749331299},{login:1749333454},{login:1749333619},', 'https://t.me/i/userpic/320/N5vHcLKXSC1sYVYJNAO2mOjt29a0pdcllqZBPr8okDSf4ddOrghHhIDZeuWYXIVi.svg', 1),
(2, '7041591410', NULL, '', 'Y', '', NULL, '{}', 5000, '5054762894', 1, '{login:1734554169},{login:1735851806},{login:1735903857},', '', 1),
(3, '5635567707', 'Sahel_la', '', 'Sahel', '', NULL, '{}', 2000, '5054762894', 1, '{login:1734627179},', '', 1),
(4, '90022726', NULL, '', 'Maghsoud', '', NULL, '{}', 1000, '5054762894', 1, '{login:1734763437},', '', 1),
(5, '101716276', 'niman0uri', '', 'Mr.', 'nouri', NULL, '{}', 1000, '5054762894', 1, '{login:1735028212},', '', 1),
(6, '5747492698', NULL, '', 'Sodeyf', 'Hamidi', NULL, '{}', 1000, '5054762894', 1, '{login:1735283660},{login:1735473392},{login:1735719197},', '', 1),
(7, '1181160584', NULL, '', 'Farshid', 'Hasani', NULL, '{}', 1000, '5054762894', 1, '{login:1735503424},', '', 1),
(8, '299918276', 'Pouyanrb', '', 'PN', '', NULL, '{}', 1000, '5054762894', 1, '{login:1735848773},', 'https://t.me/i/userpic/320/OTMRICV5Ct_WgCzJd8MPJtBht8gBnAnwcVheBg6JCMY.svg', 1),
(9, '105739818', 'hamidyahyazadeh', '', 'Hamid', 'Yahyazadeh', NULL, '{}', 1000, '', 1, '{login:1745151837},', 'https://t.me/i/userpic/320/EOgJDIb2GMnHtXSAvchnyy32N_Z1i80o7VkRMcHU4f0.svg', 1);

--
-- Table structure for table `advertise`

CREATE TABLE `advertise` (
  `advertise_name` varchar(100) NOT NULL,
  `advertise_data` mediumtext NOT NULL,
  `pos` tinyint(1) NOT NULL DEFAULT 0,
  `advertise_act` tinyint(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`advertise_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `author`
--
ALTER TABLE `author`
  ADD PRIMARY KEY (`id_author`);

--
-- Indexes for table `book`
--
ALTER TABLE `book`
  ADD PRIMARY KEY (`id_book`);

--
-- Indexes for table `book2author`
--
ALTER TABLE `book2author`
  ADD UNIQUE KEY `uq_book_author` (`id_book`,`id_author`);

--
-- Indexes for table `book2song`
--
ALTER TABLE `book2song`
  ADD PRIMARY KEY (`id_book`,`id_song`),
  ADD KEY `idx_song_book` (`id_song`,`id_book`);

--
-- Indexes for table `song2author`
--
ALTER TABLE `song2author`
  ADD PRIMARY KEY (`id_song`,`id_author`),
  ADD KEY `idx_author_song` (`id_author`,`id_song`);

--
-- Indexes for table `midi_instrument`
--
ALTER TABLE `midi_instrument`
  ADD PRIMARY KEY (`id_instrument`),
  ADD UNIQUE KEY `uq_instrument_slug` (`slug`);

--
-- Indexes for table `song`
--
ALTER TABLE `song`
  ADD PRIMARY KEY (`id_song`);

--
-- Indexes for table `song2link`
--
ALTER TABLE `song2link`
  ADD PRIMARY KEY (`id_link_song`);

--
-- Indexes for table `tlgrm_message`
--
ALTER TABLE `tlgrm_message`
  ADD PRIMARY KEY (`id_msg`);

--
-- Indexes for table `user`
--
ALTER TABLE `user`
  ADD PRIMARY KEY (`id_user`),
  ADD UNIQUE KEY `uniq_u_name` (`u_name`),
  ADD UNIQUE KEY `uniq_u_email` (`u_email`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `author`
--
ALTER TABLE `author`
  MODIFY `id_author` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `book`
--
ALTER TABLE `book`
  MODIFY `id_book` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `midi_instrument`
--
ALTER TABLE `midi_instrument`
  MODIFY `id_instrument` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=138;

--
-- AUTO_INCREMENT for table `song`
--
ALTER TABLE `song`
  MODIFY `id_song` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=141;

--
-- AUTO_INCREMENT for table `song2link`
--
ALTER TABLE `song2link`
  MODIFY `id_link_song` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `tlgrm_message`
--
ALTER TABLE `tlgrm_message`
  MODIFY `id_msg` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `user`
--
ALTER TABLE `user`
  MODIFY `id_user` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
