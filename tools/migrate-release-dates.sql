-- Nullable additions only. Run once BEFORE deploying the new service WAR. Safe to repeat.
SET @statement = IF(
    EXISTS (SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'movies' AND column_name = 'release_date'),
    'SELECT "release_date already exists" AS migration',
    'ALTER TABLE movies ADD COLUMN release_date DATE NULL');
PREPARE migration FROM @statement;
EXECUTE migration;
DEALLOCATE PREPARE migration;

SET @statement = IF(
    EXISTS (SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'movies' AND column_name = 'release_region'),
    'SELECT "release_region already exists" AS migration',
    'ALTER TABLE movies ADD COLUMN release_region VARCHAR(80) NULL');
PREPARE migration FROM @statement;
EXECUTE migration;
DEALLOCATE PREPARE migration;

SET @statement = IF(
    EXISTS (SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'movies' AND column_name = 'release_source'),
    'SELECT "release_source already exists" AS migration',
    'ALTER TABLE movies ADD COLUMN release_source VARCHAR(500) NULL');
PREPARE migration FROM @statement;
EXECUTE migration;
DEALLOCATE PREPARE migration;

SET @statement = IF(
    EXISTS (SELECT 1 FROM information_schema.columns
            WHERE table_schema = DATABASE() AND table_name = 'movies' AND column_name = 'release_checked_on'),
    'SELECT "release_checked_on already exists" AS migration',
    'ALTER TABLE movies ADD COLUMN release_checked_on DATE NULL');
PREPARE migration FROM @statement;
EXECUTE migration;
DEALLOCATE PREPARE migration;
