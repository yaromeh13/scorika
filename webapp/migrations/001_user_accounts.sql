-- Scorika user-account migration (run once on an existing database).
-- Back up the database before applying this migration.
-- Existing Telegram columns and records are retained.

ALTER TABLE `user`
  MODIFY `id_tlg` bigint(20) NOT NULL DEFAULT 0,
  MODIFY `u_name` varchar(100) DEFAULT NULL,
  ADD COLUMN `u_pass` varchar(255) NOT NULL DEFAULT '' AFTER `u_name`,
  MODIFY `f_name` varchar(100) NOT NULL,
  MODIFY `l_name` varchar(100) NOT NULL,
  ADD COLUMN `u_email` varchar(100) DEFAULT NULL AFTER `l_name`,
  ADD COLUMN `u_data` mediumtext NULL AFTER `u_email`,
  MODIFY `u_ref` varchar(255) NOT NULL DEFAULT '0',
  MODIFY `act` tinyint(1) NOT NULL DEFAULT 1;

ALTER TABLE `user` MODIFY `u_pass` varchar(255) NOT NULL;
UPDATE `user` SET `u_data` = '{}' WHERE `u_data` IS NULL OR `u_data` = '';
ALTER TABLE `user` MODIFY `u_data` mediumtext NOT NULL;
ALTER TABLE `user` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Empty Telegram usernames are not login names; NULL allows multiple such users.
UPDATE `user` SET `u_name` = NULL WHERE TRIM(COALESCE(`u_name`, '')) = '';

-- Keep the earliest account's username if legacy data contains duplicates.
UPDATE `user` newer
INNER JOIN `user` older
  ON older.`u_name` = newer.`u_name`
 AND older.`id_user` < newer.`id_user`
SET newer.`u_data` = JSON_SET(COALESCE(NULLIF(newer.`u_data`, ''), '{}'), '$.legacy_u_name', newer.`u_name`),
    newer.`u_name` = NULL;

ALTER TABLE `user`
  ADD UNIQUE KEY `uniq_u_name` (`u_name`),
  ADD UNIQUE KEY `uniq_u_email` (`u_email`);

CREATE TABLE IF NOT EXISTS `user_devices` (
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

CREATE TABLE IF NOT EXISTS `user_favorites` (
  `id_user` int(11) NOT NULL,
  `item_type` tinyint(4) NOT NULL,
  `item_id` int(11) NOT NULL,
  `created_at` int(11) NOT NULL,
  PRIMARY KEY (`id_user`,`item_type`,`item_id`),
  KEY `idx_item` (`item_type`,`item_id`),
  KEY `idx_user_time` (`id_user`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `user_history` (
  `id_user` int(11) NOT NULL,
  `item_type` tinyint(4) NOT NULL,
  `item_id` int(11) NOT NULL,
  `played_at` int(11) NOT NULL,
  PRIMARY KEY (`id_user`,`item_type`,`item_id`),
  KEY `idx_user_time` (`id_user`,`played_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
