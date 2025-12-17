-- Script SQL pour initialiser la table production_entries
-- Cette table sera créée automatiquement par JPA, mais voici la structure pour référence

-- CREATE TABLE production_entries (
--     id BIGINT AUTO_INCREMENT PRIMARY KEY,
--     product_id BIGINT NOT NULL,
--     quantity INT NOT NULL,
--     notes VARCHAR(500),
--     production_date DATETIME NOT NULL,
--     created_date DATETIME NOT NULL,
--     created_by VARCHAR(100),
--     FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
-- );

-- Index pour améliorer les performances
-- CREATE INDEX idx_production_entries_product_id ON production_entries(product_id);
-- CREATE INDEX idx_production_entries_production_date ON production_entries(production_date);
-- CREATE INDEX idx_production_entries_created_date ON production_entries(created_date);

-- Données d'exemple (optionnel)
-- INSERT INTO production_entries (product_id, quantity, notes, production_date, created_date, created_by) VALUES
-- (1, 50, 'Production matinale de croissants', '2024-01-15 08:00:00', NOW(), 'SYSTEM'),
-- (2, 30, 'Batch de pains au chocolat', '2024-01-15 09:30:00', NOW(), 'SYSTEM'),
-- (3, 25, 'Production de tartes aux pommes', '2024-01-15 14:00:00', NOW(), 'SYSTEM');
