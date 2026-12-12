-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: localhost:3306
-- Generation Time: Dec 12, 2026 at 08:50 PM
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
-- Table structure for table `audio`
--

CREATE TABLE `audio` (
  `id_audio` int(11) NOT NULL,
  `id_song` int(11) NOT NULL,
  `id_book` int(11) NOT NULL,
  `aud_title` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `aud_title_fa` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `audio`
--

INSERT INTO `audio` (`id_audio`, `id_song`, `id_book`, `aud_title`, `aud_title_fa`) VALUES
(1, 1, 4, 'Shokofe', 'شکوفه');

-- --------------------------------------------------------

--
-- Table structure for table `audio_link`
--

CREATE TABLE `audio_link` (
  `id_aud_link` int(11) NOT NULL,
  `id_audio` int(11) NOT NULL,
  `aud_link` tinytext NOT NULL,
  `act` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `audio_link`
--

INSERT INTO `audio_link` (`id_aud_link`, `id_audio`, `aud_link`, `act`) VALUES
(1, 1, 'https://archive.org/download/Favorite_Songs_For_Piano_HamrahanPub/01%20Shokofeh%20-%20Favorite%20Songs%20For%20Piano.mp3', 1);

-- --------------------------------------------------------

--
-- Table structure for table `author`
--

CREATE TABLE `author` (
  `id_author` int(11) NOT NULL,
  `author_title_en` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `author_title_fa` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `author_nik` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `author_about` tinytext CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `act` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `author`
--

INSERT INTO `author` (`id_author`, `author_title_en`, `author_title_fa`, `author_nik`, `author_about`, `act`) VALUES
(1, 'Saeed Yahyazadeh', 'سعید یحیی زاده', 'Yaromeh', '', 1),
(2, 'Fatemeh Kahe', 'فاطمه کاهه', '', '', 1),
(3, 'Mahtab Jamali', 'مهتاب جمالی', '', '', 1),
(4, 'Mehdi Alimardani', 'مهدی علیمردانی', '', '', 1);

-- --------------------------------------------------------

--
-- Table structure for table `book`
--

CREATE TABLE `book` (
  `id_book` int(11) NOT NULL,
  `book_en` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `book_fa` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `book_data` tinytext CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `book_des` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `book_ins` tinytext CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `book_act` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `book`
--

INSERT INTO `book` (`id_book`, `book_en`, `book_fa`, `book_data`, `book_des`, `book_ins`, `book_act`) VALUES
(1, 'Ghasedakha', 'قاصدک ها', '{\"tmb\":[\"ghasedakha-saeed-yahyazadeh.jpg\"],\"lrc\":[]}', 'Learning & Playing Music', 'vibraphone,marimba,acoustic_grand_piano,recorder,violin', 2),
(2, 'My Beautiful Recorder', 'ریکوردر قشنگم', '{\"tmb\":[\"recorder-saeed-yahyazadeh.jpg\"]}', 'Learning & Playing Flute Recorder', 'piccolo,recorder,pan_flute,flute,acoustic_grand_piano', 2),
(3, 'Violin For All', 'ویولن برای همه', '{\"tmb\":[\"Violin For All - Saeed Yahyazadeh.jpg\"]}', 'Playing & Learning Violin Easily', 'violin,viola,cello,acoustic_grand_piano,marimba', 2),
(4, 'My First Piano', 'اولین پیانوی من', '{\"tmb\":[\"my_first_piano_saeed_yahyazadeh.jpg\"]}', '', '', 2),
(5, 'Piano For Kids', 'پیانو برای کودکان', '{\"tmb\":[\"Piano For Kids - Saeed Yahyazadeh.png\"]}', 'Learning & Playing Piano', 'acoustic_grand_piano,vibraphone,marimba,violin', 2),
(6, 'Favorite Songs For Piano', 'قطعه های آشنا برای پیانو', '{\"tmb\":[\"Favorite Songs For Piano - Mahtab Jamali.jpg\"]}', '', 'acoustic_grand_piano', 1),
(7, 'Handpan', 'هندپن', '{\"tmb\":[\"pandpan_mehdi_alimardani.jpg\"]}', '', 'acoustic_grand_piano', 1);

-- --------------------------------------------------------

--
-- Table structure for table `link_baa`
--

CREATE TABLE `link_baa` (
  `id_link_bak` int(11) NOT NULL,
  `id_book` tinyint(4) NOT NULL,
  `id_author` tinyint(4) NOT NULL,
  `act` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

--
-- Dumping data for table `link_baa`
--

INSERT INTO `link_baa` (`id_link_bak`, `id_book`, `id_author`, `act`) VALUES
(1, 1, 1, 1),
(2, 2, 1, 1),
(3, 3, 1, 1),
(4, 4, 1, 1),
(5, 7, 3, 1),
(6, 5, 1, 1),
(7, 6, 4, 1);

-- --------------------------------------------------------

--
-- Table structure for table `link_song`
--

CREATE TABLE `link_song` (
  `id_link_song` int(11) NOT NULL,
  `id_song` int(11) NOT NULL,
  `song_link` varchar(300) CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `song_bit` tinyint(1) NOT NULL DEFAULT 0,
  `act` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `link_song`
--

INSERT INTO `link_song` (`id_link_song`, `id_song`, `song_link`, `song_bit`, `act`) VALUES
(1, 134, 'https://archive.org/download/Favorite_Songs_For_Piano_HamrahanPub/01%20Shokofeh%20-%20Favorite%20Songs%20For%20Piano.mp3', 0, 1),
(2, 135, 'https://archive.org/download/Favorite_Songs_For_Piano_HamrahanPub/05%20Shabe%20Tolini%20-%20Favorite%20Songs%20For%20Piano.mp3', 0, 1),
(3, 136, 'https://archive.org/download/Favorite_Songs_For_Piano_HamrahanPub/15%20Game%20Of%20Thrones%20-%20Favorite%20Songs%20For%20Piano.mp3', 0, 1),
(4, 137, 'https://archive.org/download/Favorite_Songs_For_Piano_HamrahanPub/16%20Lambada%20-%20Favorite%20Songs%20For%20Piano.mp3', 0, 1);

-- --------------------------------------------------------

--
-- Table structure for table `song`
--

CREATE TABLE `song` (
  `id_song` int(11) NOT NULL,
  `id_book` int(11) NOT NULL,
  `id_link_song` int(11) NOT NULL DEFAULT 0,
  `song_en` varchar(100) NOT NULL,
  `song_fa` varchar(100) NOT NULL,
  `song_xml` varchar(100) CHARACTER SET latin1 COLLATE latin1_swedish_ci NOT NULL,
  `song_midi` tinytext NOT NULL,
  `song_txt` text NOT NULL,
  `song_data` tinytext NOT NULL,
  `song_num` tinyint(1) NOT NULL DEFAULT 0,
  `song_ins` tinyint(1) NOT NULL DEFAULT 0,
  `song_act` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

--
-- Dumping data for table `song`
--

INSERT INTO `song` (`id_song`, `id_book`, `id_link_song`, `song_en`, `song_fa`, `song_xml`, `song_midi`, `song_txt`, `song_data`, `song_num`, `song_ins`, `song_act`) VALUES
(1, 1, 1, 'Hey Hey Look at Me', 'تاب، تاب، تاب بازی', 'ghasedakha - tab-tab-abasi.musicxml', '', 'تاب، تاب، تاب بازی\\nخدا منو نندازی', '', 0, 1, 1),
(2, 1, 2, 'Rain, Rain Go Away', 'زاغی کجایی؟', 'ghasedakha - zaghi-kojayi.musicxml', '', '', '', 0, 1, 1),
(3, 1, 3, 'Hot Cross Buns', 'پیشی جون', 'ghasedakha - hot-cross-buns.musicxml', '', '', '', 0, 1, 1),
(4, 1, 4, 'Row Row Your Boat', 'قایقران', 'ghasedakha - row-row-your-boat.musicxml', '', '', '', 0, 1, 1),
(5, 2, 1, 'Hey Hey Look at Me', 'تاب، تاب، تاب بازی', 'recorder - tab-tab-tabbazi.musicxml', '', '', '', 0, 0, 1),
(6, 3, 1, 'Hey Hey Look at Me', 'تاب، تاب، تاب بازی', 'violin_for_all- tab_tab_abasi.musicxml', '', 'تاب، تاب، تاب بازی کوچولوی ناز نازی خُدا مَنو نندازی تاب، تاب، تاب بازی Hey Hey Look at Me American Folk Song Hey! Hey! Look At Me You Can Swing After Me', '', 0, 0, 1),
(7, 3, 0, 'Exercise 01 (Whole Note)', '01 تمرین', 'violin_for_all-01.musicxml', '', '', '', 0, 0, 1),
(12, 3, 5, 'SUO-GAN', 'لالایی شوگان', 'violin_for_all-suo_gan.musicxml', '', 'Gently sleep, Rest your head. Gently sleep, In your bed. Gently sleep, Night is near, Gently sleep, Night is here.', '', 0, 0, 1),
(13, 3, 0, 'Exercise 02 (A)', '02 تمرین', 'violin_for_all-02.musicxml', '', '', '', 0, 0, 1),
(14, 3, 0, 'Exercise 03 (Half Note)', '03 تمرین', 'violin_for_all-03.musicxml', '', '', '', 0, 0, 1),
(15, 3, 6, 'Happy Birthday To You', 'تولدت مبارک', 'violin_for_all-happy_birthday.musicxml', '', '', '', 0, 0, 1),
(16, 3, 7, 'Majnoon Nabodom', 'مجنون نبودم', 'violin_for_all-majnon_nabodom.musicxml', '', '', '', 0, 0, 1),
(17, 3, 0, 'I’m here', 'من اینجا تو آنجا', 'violin for all - man inja.musicxml', '', 'من اینجا تو آنجا روی درخت نشستی من پایین تو بالا از اون بالا نیُفتی', '', 0, 0, 1),
(18, 3, 0, 'Hot Cross Buns', 'پیشی جون', 'violin for all - hot cross buns.musicxml', '', 'پیشی جون پیشی جون بیا با هم بریم بازی تو ایوون', '', 0, 0, 1),
(19, 3, 0, 'Mary Had a Little Lamb', 'خورشید خانم', 'violin for all - khorshid khanoom.musicxml', '', 'خورشید خانوم آفتاب کن آفتاب کن آفتاب کن خورشید خانومِ زیبا به ما نگاه کُن', '', 0, 0, 1),
(20, 3, 0, 'Donkeys Love Carrots', 'الاغ ها هویج دوست دارند', 'violin for all - donkeys and carrots.musicxml', '', '', '', 0, 0, 1),
(21, 3, 0, '', 'قورباغه کوچولو', 'violin for all - ghorbaghe.musicxml', '', '', '', 0, 0, 1),
(22, 3, 0, 'When The Circus Comes To Town', 'سیرک در شهر', 'violin for all - circus comes.musicxml\r\n', '', '', '', 0, 0, 1),
(23, 3, 0, 'Snowfight', 'برف بازی', 'violin for all - barf bazi.musicxml', '', '', '', 0, 0, 1),
(24, 3, 0, 'Lullaby', 'لالایی', 'violin for all - lalayi.musicxml', '', '', '', 0, 0, 1),
(25, 3, 0, 'Le violon 1 (32) - Mathieu Crickboom', 'تمرین 32 کتاب ل ویولن 1', 'violin for all - le violon 1 (32).musicxml', '', '', '', 0, 0, 1),
(26, 3, 0, 'Row Row Row Your Boat', 'قایقران', 'violin for all - row row row your boat.musicxml', '', '', '', 0, 0, 1),
(27, 3, 0, 'Au Clair de la Lune (Jean Baptiste Lully)', 'ماه تو آسمونه', 'violin for all - mah to asemone.musicxml', '', '', '', 0, 0, 1),
(28, 3, 0, 'Dodo I’enfant Do', 'بارون', 'violin for all - dodo I’enfant do.musicxml', '', '', '', 0, 0, 1),
(29, 3, 0, 'Aura Lee (first part)', 'بچه ی بازیگوش', 'violin for all - aura lee.musicxml', '', '', '', 0, 0, 1),
(30, 3, 0, 'Baroon Baroone', 'بارون بارونه', 'violin for all - baroon barooneh.musicxml', '', '', '', 0, 0, 1),
(31, 3, 0, 'Chair Game Song', 'صندلی بازی', 'violin for all - sandali bazi.musicxml', '', '', '', 0, 0, 1),
(32, 3, 0, 'Snowman', 'آدم برفی', 'violin for all - snowman.musicxml', '', '', '', 0, 0, 1),
(33, 3, 0, 'Sweetly Sings The Donkey', 'ویولن قشنگ من', 'violin for all - sweetly sings the donkey.musicxml', '', '', '', 0, 0, 1),
(34, 3, 0, 'Good King Wenceslas (first part)', 'شاهزاده ی مهربون', 'violin for all - good king wenceslas (D).musicxml', '', '', '', 0, 0, 1),
(35, 3, 0, 'Lucy Locket', 'بادبادکها', 'violin for all - lucy locket.musicxml', '', '', '', 0, 0, 1),
(36, 3, 0, 'Jingle Bells (1857 J.S.Perpont)', 'جینگل بلز', 'violin for all - jingle bells.musicxml', '', '', '', 0, 0, 1),
(37, 3, 0, 'Dreidel, Dreidel', 'دریدل، دریدل', 'violin for all - dreidel.musicxml', '', '', '', 0, 0, 1),
(38, 3, 0, 'Bohemian Folk Song', 'محلی بوهمیا', 'violin for all - bohemian folk song.musicxml', '', '', '', 0, 0, 1),
(39, 3, 0, 'Frog in the Meadow', 'قورباغه در مزرعه', 'violin for all - frog in the meadow.musicxml', '', '', '', 0, 0, 1),
(40, 3, 0, 'Brother John', 'داداش جونم', 'violin for all - brother john.musicxml', '', '', '', 0, 0, 1),
(41, 3, 0, 'Twinkle, Twinkle', 'ساعت', 'violin for all - twinkle twinkle.musicxml', '', '', '', 0, 0, 1),
(42, 3, 0, 'MacDonald Had a Farm', 'پیرمرد مهربون', 'violin for all - old macdonald.musicxml', '', '', '', 0, 0, 1),
(43, 3, 0, 'Kookaburra', 'کوکابورا', 'violin for all - kookaburra.musicxml', '', '', '', 0, 0, 1),
(44, 3, 0, 'London Bridge', 'پُل لندن', 'violin for all - london bridge.musicxml', '', '', '', 0, 0, 1),
(45, 3, 0, 'Rise Sugar Rise', 'دوتایی', 'violin for all - rise sugar rise.musicxml', '', '', '', 0, 0, 1),
(46, 3, 0, 'Snake Charmer (1845)', 'مارگیر', 'violin for all - snake charmer.musicxml', '', '', '', 0, 0, 1),
(47, 3, 0, 'Finger Family', 'خانواده بند انگشتی', 'violin for all - finger family.musicxml', '', '', '', 0, 0, 1),
(48, 3, 0, 'Little Teapot', 'قوری کوچولو', 'violin for all - little teapot.musicxml', '', '', '', 0, 0, 1),
(49, 3, 0, 'Snowfight (S.Baghtcheban)', 'برف بازی (باغچه بان)', 'violin for all - barf bazi - s.baghcheban.musicxml', '', '', '', 0, 0, 1),
(50, 3, 0, 'Czech Republic Folk Song', 'سرود چک', 'violin for all - czech republic.musicxml', '', '', '', 0, 0, 1),
(51, 3, 0, 'Alle meine Entchen (German Folk Song)', 'بچه های ایران', 'violin for all - bache haye iran.musicxml', '', '', '', 0, 0, 1),
(52, 3, 0, 'Teran (S.Baghtcheban)', 'تِرَن (ثمین باغچه بان)', 'violin for all - train - s.baghcheban.musicxml', '', '', '', 0, 0, 1),
(53, 3, 0, 'Hungarian Folk Song', 'من بزی دارم', 'violin for all - man bozi daram.musicxml', '', '', '', 0, 0, 1),
(54, 3, 0, 'Exercise 04 (Whole & Half Note)', '04 تمرین', 'violin_for_all-04.musicxml', '', '', '', 0, 0, 1),
(55, 3, 0, 'Exercise 05', '05 تمرین', 'violin_for_all-05.musicxml', '', '', '', 0, 0, 1),
(56, 3, 0, 'Exercise 06', '06 تمرین', 'violin_for_all-06.musicxml', '', '', '', 0, 0, 1),
(57, 3, 0, 'Exercise 07 (Half Rest)', '07 تمرین', 'violin_for_all-07.musicxml', '', '', '', 0, 0, 1),
(58, 3, 0, 'Exercise 08', '08 تمرین', 'violin_for_all-08.musicxml', '', '', '', 0, 0, 1),
(59, 3, 0, 'Exercise 09 ', '09 تمرین', 'violin_for_all-09.musicxml', '', '', '', 0, 0, 1),
(60, 3, 0, 'Exercise 10 (Whole Rest)', '10 تمرین', 'violin_for_all-10.musicxml', '', '', '', 0, 0, 1),
(61, 3, 0, 'Exercise 11 (Quarter Note)', '11 تمرین', 'violin_for_all-11.musicxml', '', '', '', 0, 0, 1),
(62, 3, 0, 'Exercise 12 (Quarter Rest)', '12 تمرین', 'violin_for_all-12.musicxml', '', '', '', 0, 0, 1),
(63, 3, 0, 'Exercise 13 (Pizzicato)', '13 تمرین', 'violin_for_all-13.musicxml', '', '', '', 0, 0, 1),
(64, 3, 0, 'Exercise 14 (B - pizz. & arco)', '14 تمرین', 'violin_for_all-14.musicxml', '', '', '', 0, 0, 1),
(65, 3, 0, 'Exercise 15 (A B)', '15 تمرین', 'violin_for_all-15.musicxml', '', '', '', 0, 0, 1),
(66, 3, 0, 'Exercise 16 (A B)', '16 تمرین', 'violin_for_all-16.musicxml', '', '', '', 0, 0, 1),
(67, 3, 0, 'Exercise 17 (C#)', '17 تمرین', 'violin_for_all-17.musicxml', '', '', '', 0, 0, 1),
(68, 3, 0, 'Exercise 18 (C#)', '18 تمرین', 'violin_for_all-18.musicxml', '', '', '', 0, 0, 1),
(69, 3, 0, 'Exercise 19 (C#)', '19 تمرین', 'violin_for_all-19.musicxml', '', '', '', 0, 0, 1),
(70, 3, 0, 'Exercise 20 (C#)', '20 تمرین', 'violin_for_all-20.musicxml', '', '', '', 0, 0, 1),
(71, 3, 0, 'Cuckoo', 'میخونه بوف', 'violin for all - cuckoo.musicxml', '', '', '', 0, 0, 1),
(72, 3, 0, 'Aroosak Joon (S.Baghtcheban)', 'عروسک جون', 'violin for all - aroosak joon.musicxml', '', '', '', 0, 0, 1),
(73, 3, 0, 'Lullaby (J.Brahms)', 'لالایی (برامز)', 'violin for all - lullaby brahms.musicxml', '', '', '', 0, 0, 1),
(74, 3, 0, 'My Song (Folk Song)', 'آهـنگ من', 'violin for all - my song.musicxml', '', '', '', 0, 0, 1),
(75, 3, 0, 'Muffin Man', 'قناد باشی', 'violin for all - muffin man.musicxml', '', '', '', 0, 0, 1),
(76, 3, 0, 'The Farmer In the Dell', 'باغبان در مزرعه', 'violin for all - farmer In the dell.musicxml\r\n', '', '', '', 0, 0, 1),
(77, 3, 0, 'The Wheels On The Bus', 'چرخ های اتوبوس', 'violin for all - wheels on the bus.musicxml', '', '', '', 0, 0, 1),
(78, 3, 0, 'Exercise 79 (Slur)', '79 تمرین', 'violin_for_all-79.musicxml', '', '', '', 0, 0, 1),
(79, 3, 0, 'Exercise 80 (Slur)', '80 تمرین', 'violin_for_all-80.musicxml', '', '', '', 0, 0, 1),
(80, 3, 0, 'Exercise 81 (Slur)', '81 تمرین', 'violin_for_all-81.musicxml', '', '', '', 0, 0, 1),
(81, 3, 0, 'Exercise 82 (Slur)', '82 تمرین', 'violin_for_all-82.musicxml', '', '', '', 0, 0, 1),
(82, 3, 0, 'Exercise 72 (D Major Scale)', '72 تمرین', 'violin_for_all-72.musicxml', '', '', '', 0, 0, 1),
(83, 3, 0, 'Symphony No.9 (Ode To Joy)', 'ترانه شادی', 'violin for all - ode to joy.musicxml', '', '', '', 0, 0, 1),
(84, 3, 0, 'Exercise 71 (DA)', '71 تمرین', 'violin_for_all-71.musicxml', '', '', '', 0, 0, 1),
(85, 3, 0, 'Exercise 30 (D)', '30 تمرین', 'violin_for_all-30.musicxml', '', '', '', 0, 0, 1),
(86, 3, 0, 'Exercise 27 (D)', '27 تمرین', 'violin_for_all-27.musicxml', '', '', '', 0, 0, 1),
(87, 3, 0, 'Exercise 29 (BCD)', '29 تمرین', 'violin_for_all-29.musicxml', '', '', '', 0, 0, 1),
(88, 3, 0, 'Le violon 1 (31) - Mathieu Crickboom', 'تمرین 31 کتاب ل ویولن 1', 'violin for all - le violon 1 (31).musicxml', '', '', '', 0, 0, 1),
(89, 3, 0, 'Exercise 68 (DA)', '68 تمرین', 'violin_for_all-68.musicxml', '', '', '', 0, 0, 1),
(90, 3, 0, 'Exercise 70 (DA)', '70 تمرین', 'violin_for_all-70.musicxml', '', '', '', 0, 0, 1),
(91, 3, 0, 'Exercise 65 (DA)', '65 تمرین', 'violin_for_all-65.musicxml', '', '', '', 0, 0, 1),
(92, 3, 0, 'Exercise 63 (DA)', '63 تمرین', 'violin_for_all-63.musicxml', '', '', '', 0, 0, 1),
(93, 3, 0, 'Exercise 69 (DA)', '69 تمرین', 'violin_for_all-69.musicxml', '', '', '', 0, 0, 1),
(94, 3, 0, 'Exercise 67 (DA)', '67 تمرین', 'violin_for_all-67.musicxml', '', '', '', 0, 0, 1),
(95, 3, 0, 'Exercise 66 (DA)', '66 تمرین', 'violin_for_all-66.musicxml', '', '', '', 0, 0, 1),
(96, 3, 0, 'Exercise 64 (DA)', '64 تمرین', 'violin_for_all-64.musicxml', '', '', '', 0, 0, 1),
(97, 3, 0, 'Eine Kleine Nachtmusik (Motzart)', 'موسیقی کوچک شبانه', 'violin for all - eine kleine nachtmusik.musicxml', '', '', '', 0, 0, 1),
(98, 3, 0, 'Pat & Mat', 'پَت و مَت', 'violin for all - pat & mat.musicxml', '', '', '', 0, 0, 1),
(99, 3, 0, 'Symphony No.40 (Mozart)', 'سمفونی شماره 40', 'violin for all - mozart symphony no 40.musicxml', '', '', '', 0, 0, 1),
(100, 3, 0, 'Exercise 226 (Bb Major)', '226 تمرین', 'violin_for_all-226.musicxml', '', '', '', 0, 0, 1),
(101, 3, 0, 'Exercise 227 (Ab Major)', '227 تمرین', 'violin_for_all-227.musicxml', '', '', '', 0, 0, 1),
(102, 3, 0, 'Segodar (Birjand F.S)', 'سه گدار (بیرجندی)', 'violin for all - segodar.musicxml', '', '', '', 0, 0, 1),
(103, 3, 0, 'Simin Bari', 'سیمین بری', 'violin for all - simin bari.musicxml', '', '', '', 0, 0, 1),
(104, 3, 0, 'Dokhtare Boyer Ahmadi', 'دختر بویراحمدی', 'violin for all - dokhtar boyerahmadi.musicxml', '', '', '', 0, 0, 1),
(105, 3, 0, 'Greensleeves (16th-Century)', 'آستین سبز', 'violin for all - greensleeves.musicxml', '', '', '', 0, 0, 1),
(106, 3, 0, 'To Biyo (Nay Nayi)', 'تو بیو (نای نایی)', 'violin for all - nay nay.musicxml', '', '', '', 0, 0, 1),
(107, 3, 0, 'Molodejnaya', 'مولودینایا (موسیقی فیلم ولگا)', 'violin for all - molodejnaya.musicxml', '', '', '', 0, 0, 1),
(108, 3, 0, 'Exercise 223 (Double Stops)', '223 تمرین', 'violin_for_all-223.musicxml', '', '', '', 0, 0, 1),
(109, 3, 0, 'Exercise 224 (Double Stops)', '224 تمرین', 'violin_for_all-224.musicxml', '', '', '', 0, 0, 1),
(110, 3, 0, 'The Blue Danube (1867)', 'دانوب آبی', 'violin for all - blue danube.musicxml', '', '', '', 0, 0, 1),
(111, 3, 0, 'Casatschok (Kozachok 16th century)', 'کاساچوک', 'violin for all - casatschok.musicxml', '', '', '', 0, 0, 1),
(112, 3, 0, 'Pishdaramad-e Esfahan', 'پیش درآمد اصفهان', 'violin for all - pish daramad.musicxml', '', '', '', 0, 0, 1),
(113, 3, 0, 'Küçələrə su səpmişəm', 'کوچه لر', 'violin for all - koche lar.musicxml', '', '', '', 0, 0, 1),
(114, 3, 0, 'Gole Sangam (1972)', 'گل سنگم', 'violin for all - gole sangam.musicxml', '', '', '', 0, 0, 1),
(115, 3, 0, 'Soltane Ghalbha (1968)', 'سلطان قلبها', 'violin for all - soltane ghalbha.musicxml', '', '', '', 0, 0, 1),
(116, 3, 0, 'Shab Bekeyr Koochooloo', 'شب بخیر کوچولو', 'violin for all - shab bekheyr.musicxml', '', '', '', 0, 0, 1),
(117, 3, 0, 'Asmar Asmar', 'اسمر اسمر', 'violin for all - asmar asmar.musicxml', '', '', '', 0, 0, 1),
(118, 3, 0, 'Ay Leyli Bavanem', 'آی لیلی باوانم', 'violin for all - ay leyli bavanem.musicxml', '', '', '', 0, 0, 1),
(119, 3, 0, 'The Good the Bad the Ugly', 'خوب، بد، زشت', 'violin for all - the good the bad and the ugly.musicxml', '', '', '', 0, 0, 1),
(120, 3, 0, 'Baby Shark', 'بچه کوسه', 'violin for all - baby shark.musicxml', '', '', '', 0, 0, 1),
(121, 3, 0, 'Ezel, Turkish TV Series', 'موسیقی سریال اِزل', 'violin for all - ezal.musicxml', '', '', '', 0, 0, 1),
(122, 3, 0, 'Song From A Secret Garden (1996)', 'باغ اسرار', 'violin for all - secret garden.musicxml', '', '', '', 0, 0, 1),
(123, 3, 0, 'The Godfather (1972)', 'پدر خوانده', 'violin for all - godfather.musicxml', '', '', '', 0, 0, 1),
(124, 3, 0, 'Aziz Joon', 'عزیز جون', 'violin for all - aziz joon.musicxml', '', '', '', 0, 0, 1),
(125, 3, 0, 'Hava Nagila', 'هاوا ناگیلا', 'violin for all - hava nagila.musicxml', '', '', '', 0, 0, 1),
(126, 3, 0, 'Nokia Ring Tune', 'زنگ موبایل نوکیا', 'violin for all - nokia.musicxml', '', '', '', 0, 0, 1),
(127, 3, 0, 'Exercise 196 (A Major Scale)', '196 تمرین', 'violin_for_all-196.musicxml', '', '', '', 0, 0, 1),
(128, 3, 0, 'Meadow Lands', 'چمن زار', 'violin for all - meadow lands.musicxml', '', '', '', 0, 0, 1),
(129, 3, 0, 'Au Clair de la Lune', 'محلی فرانسوی', 'violin for all - au clair de la lune.musicxml', '', '', '', 0, 0, 1),
(130, 3, 0, 'Tavalodet Mobarak (H.B.D - 1972)', 'تولد، تولد، تولدت مبارک', 'violin for all - tavalod.musicxml', '', '', '', 0, 0, 1),
(131, 3, 0, 'Dokhtar Shirazi', 'دختر شیرازی', '', '', '', '', 0, 0, 1),
(132, 3, 0, 'Rashid khan', 'رشید خان', 'violin for all - rashid khan.musicxml', '', '', '', 0, 0, 1),
(133, 3, 0, 'Sabzezar', 'سبزه زار', 'violin for all - sabzezar.musicxml', '', '', '', 0, 0, 1),
(134, 6, 0, 'Shokofe', 'شکوفه', '', '', '', '', 1, 0, 1),
(135, 6, 0, 'Shabe Tolani', 'شب طولانی', '', '', '', '', 5, 0, 1),
(136, 6, 0, 'Game of Thrones', '', '', '', '', '', 15, 0, 1),
(137, 6, 0, 'Lambada', '', '', '', '', '', 16, 0, 1),
(138, 5, 0, 'Itsy Bitsy Spider', 'بیتسیِ عنکبوت', 'piano for kids - itsy bitsy spider.musicxml', '', '', '', 0, 0, 1),
(139, 5, 0, 'Old Macdonald', 'پیرمرد مهربون', 'piano for kids - old macdonald.musicxml', '', '', '', 0, 0, 1),
(140, 7, 0, 'Ezel', 'ازل', '', '', '', '', 0, 0, 1);

-- --------------------------------------------------------

--
-- Table structure for table `song_name`
--

CREATE TABLE `song_name` (
  `id_song` int(11) NOT NULL,
  `song_title_en` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `song_title_fa` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `act` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `song_name`
--

INSERT INTO `song_name` (`id_song`, `song_title_en`, `song_title_fa`, `act`) VALUES
(1, 'Hey Hey Look at Me', 'تاب تاب عباسی', 1),
(2, 'Rain, Rain Go Away', 'زاغی کجایی؟', 1),
(3, 'Hot Cross Buns', 'کولوچه داغ', 1),
(4, 'Row Row Your Boat', 'قایق خود را بران', 1),
(5, 'SUO-GAN', 'لالایی شوگان', 1),
(6, 'Happy Birthday To You', 'تودلت مبارک', 1),
(7, 'Majnoon Nabodom', 'مجنون نبودُم', 1),
(8, 'Baroon Baroone', 'بارون بارونه', 1);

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
  `tlg_id` varchar(20) NOT NULL,
  `tlg_user` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `tlg_fname` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `tlg_lname` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `user_token` int(11) NOT NULL DEFAULT 0,
  `frid` varchar(50) NOT NULL,
  `app_use` tinyint(4) NOT NULL DEFAULT 0,
  `user_log` text CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `tlg_photo` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_unicode_ci NOT NULL,
  `act` tinyint(4) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

--
-- Dumping data for table `user`
--

INSERT INTO `user` (`id_user`, `tlg_id`, `tlg_user`, `tlg_fname`, `tlg_lname`, `user_token`, `frid`, `app_use`, `user_log`, `tlg_photo`, `act`) VALUES
(1, '5054762894', 'Yaromeh', 'Saeed', 'Yahyazadeh', 20000, '', 1, '{login:1734553873},{login:1734678359},{login:1734693668},{login:1734693668},{login:1734693668},{login:1734697755},{login:1734727986},{login:1734728154},{login:1734728968},{login:1734730257},{login:1734730283},{login:1734730842},{login:1734731068},{login:1734731201},{login:1734731422},{login:1734731435},{login:1734731596},{login:1734731792},{login:1734763218},{login:1734893125},{login:1734903252},{login:1734931298},{login:1734971297},{login:1734971582},{login:1734971721},{login:1734972694},{login:1735244740},{login:1735283338},{login:1735504989},{login:1735578803},{login:1735578803},{login:1735583862},{login:1735589910},{login:1735665404},{login:1735768157},{login:1735848721},{login:1735851779},{login:1735946868},{login:1736889541},{login:1737290344},{login:1737370938},{login:1737495291},{login:1737495415},{login:1737546593},{login:1737551765},{login:1737560201},{login:1737580078},{login:1737580798},{login:1737974731},{login:1740234245},{login:1740250470},{login:1744271589},{login:1746552534},{login:1749331299},{login:1749333454},{login:1749333619},', 'https://t.me/i/userpic/320/N5vHcLKXSC1sYVYJNAO2mOjt29a0pdcllqZBPr8okDSf4ddOrghHhIDZeuWYXIVi.svg', 1),
(2, '7041591410', '', 'Y', '', 5000, '5054762894', 1, '{login:1734554169},{login:1735851806},{login:1735903857},', '', 1),
(3, '5635567707', 'Sahel_la', 'Sahel', '', 2000, '5054762894', 1, '{login:1734627179},', '', 1),
(4, '90022726', '', 'Maghsoud', '', 1000, '5054762894', 1, '{login:1734763437},', '', 1),
(5, '101716276', 'niman0uri', 'Mr.', 'nouri', 1000, '5054762894', 1, '{login:1735028212},', '', 1),
(6, '5747492698', '', 'Sodeyf', 'Hamidi', 1000, '5054762894', 1, '{login:1735283660},{login:1735473392},{login:1735719197},', '', 1),
(7, '1181160584', '', 'Farshid', 'Hasani', 1000, '5054762894', 1, '{login:1735503424},', '', 1),
(8, '299918276', 'Pouyanrb', 'PN', '', 1000, '5054762894', 1, '{login:1735848773},', 'https://t.me/i/userpic/320/OTMRICV5Ct_WgCzJd8MPJtBht8gBnAnwcVheBg6JCMY.svg', 1),
(9, '105739818', 'hamidyahyazadeh', 'Hamid', 'Yahyazadeh', 1000, '', 1, '{login:1745151837},', 'https://t.me/i/userpic/320/EOgJDIb2GMnHtXSAvchnyy32N_Z1i80o7VkRMcHU4f0.svg', 1);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `audio`
--
ALTER TABLE `audio`
  ADD PRIMARY KEY (`id_audio`);

--
-- Indexes for table `audio_link`
--
ALTER TABLE `audio_link`
  ADD PRIMARY KEY (`id_aud_link`);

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
-- Indexes for table `link_baa`
--
ALTER TABLE `link_baa`
  ADD PRIMARY KEY (`id_link_bak`);

--
-- Indexes for table `link_song`
--
ALTER TABLE `link_song`
  ADD PRIMARY KEY (`id_link_song`);

--
-- Indexes for table `song`
--
ALTER TABLE `song`
  ADD PRIMARY KEY (`id_song`);

--
-- Indexes for table `song_name`
--
ALTER TABLE `song_name`
  ADD PRIMARY KEY (`id_song`);

--
-- Indexes for table `tlgrm_message`
--
ALTER TABLE `tlgrm_message`
  ADD PRIMARY KEY (`id_msg`);

--
-- Indexes for table `user`
--
ALTER TABLE `user`
  ADD PRIMARY KEY (`id_user`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `audio`
--
ALTER TABLE `audio`
  MODIFY `id_audio` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `audio_link`
--
ALTER TABLE `audio_link`
  MODIFY `id_aud_link` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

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
-- AUTO_INCREMENT for table `link_baa`
--
ALTER TABLE `link_baa`
  MODIFY `id_link_bak` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `link_song`
--
ALTER TABLE `link_song`
  MODIFY `id_link_song` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `song`
--
ALTER TABLE `song`
  MODIFY `id_song` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=141;

--
-- AUTO_INCREMENT for table `song_name`
--
ALTER TABLE `song_name`
  MODIFY `id_song` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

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
