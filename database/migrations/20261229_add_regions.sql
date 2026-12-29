-- Apply once to aduin_db before using api/master endpoints.
-- Existing category and institution tables are assumed to be present.
CREATE TABLE regions (
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    village VARCHAR(100) NOT NULL,
    district VARCHAR(100) NOT NULL,
    city VARCHAR(100) NOT NULL,
    province VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_regions_search (province, city, district, village)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE institutions
    ADD COLUMN region_id INT UNSIGNED NULL,
    ADD KEY idx_institutions_region_id (region_id);
