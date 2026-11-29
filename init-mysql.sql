-- Script d'initialisation de la base de données pour l'application familia
-- Exécuter ce script sur MySQL via Docker ou localement

-- Créer la base de données si elle n'existe pas
CREATE DATABASE IF NOT EXISTS familytree_db;
USE familytree_db;

-- 1. Table ROLES - Rôles hiérarchiques (ADMIN, CORDO, VIEWER)
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Identifiant technique',
    name VARCHAR(50) NOT NULL UNIQUE COMMENT 'Nom du rôle : ADMIN, CORDO, VIEWER',
    root_node_id BIGINT NULL COMMENT 'rootNodeId pour périmètre hiérarchique (CORDO/VIEWER)',
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    INDEX idx_name (name),
    INDEX idx_root_node_id (root_node_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Rôles hiérarchiques avec périmètre';

-- 2. Table PERSONS - Membres de la famille
CREATE TABLE IF NOT EXISTS persons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Identifiant technique',
    first_name VARCHAR(100) NOT NULL COMMENT 'Prénom',
    last_name VARCHAR(100) NOT NULL COMMENT 'Nom',
    birth_date DATE NOT NULL COMMENT 'Date de naissance',
    city VARCHAR(100) COMMENT 'Ville de résidence',
    gender ENUM('HOMME', 'FEMME') NOT NULL DEFAULT 'HOMME' COMMENT 'Genre : HOMME ou FEMME',
    
    -- Métadonnées cycle de vie des mots de passe
    must_change_password BOOLEAN DEFAULT FALSE COMMENT 'Forcer changement à première connexion',
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    
    INDEX idx_gender (gender),
    INDEX idx_city (city),
    INDEX idx_first_name_last_name (first_name, last_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Membres de la famille';

-- 3. Table MARRIAGES - Relations de mariage (un homme peut avoir plusieurs mariages avec différentes femmes)
CREATE TABLE IF NOT EXISTS marriages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Identifiant technique',
    person_id BIGINT NOT NULL COMMENT 'Identifiant de l''HOMME (marié)',
    spouse_id BIGINT NOT NULL COMMENT 'Identifiant de la FEMME (épouse)',
    marriage_date DATE NOT NULL COMMENT 'Date du mariage',
    
    -- Contraintes pour éviter les mariages en double
    CONSTRAINT unique_marriage_person_spouse_date UNIQUE (person_id, spouse_id, marriage_date),
    CONSTRAINT fk_marriage_person FOREIGN KEY (person_id) REFERENCES persons(id) ON DELETE CASCADE,
    CONSTRAINT fk_marriage_spouse FOREIGN KEY (spouse_id) REFERENCES persons(id) ON DELETE CASCADE,
    
    INDEX idx_person_id (person_id),
    INDEX idx_spouse_id (spouse_id),
    INDEX idx_marriage_date (marriage_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Mariages entre membres de la famille';

-- 4. Table FAMILY_LINKS - Liens mère-enfant (un enfant rattaché uniquement à sa mère)
CREATE TABLE IF NOT EXISTS family_links (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Identifiant technique',
    mother_id BIGINT NOT NULL COMMENT 'Identifiant de la mère (FEMME)',
    child_id BIGINT NOT NULL COMMENT 'Identifiant de l''enfant',
    
    -- Contrainte pour éviter les liens en double
    CONSTRAINT unique_family_link_mother_child UNIQUE (mother_id, child_id),
    CONSTRAINT fk_family_link_mother FOREIGN KEY (mother_id) REFERENCES persons(id) ON DELETE CASCADE,
    CONSTRAINT fk_family_link_child FOREIGN KEY (child_id) REFERENCES persons(id) ON DELETE CASCADE,
    
    INDEX idx_mother_id (mother_id),
    INDEX idx_child_id (child_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Liens de filiation mère-enfant';

-- 5. Table USERS - Utilisateurs de l'application
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Identifiant technique',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT 'Nom d''utilisateur (login)',
    password VARCHAR(255) NOT NULL COMMENT 'Mot de passe hashé BCrypt',
    enabled BOOLEAN DEFAULT TRUE COMMENT 'Activé/Désactivé',
    
    -- Métadonnées cycle de vie mots de passe
    must_change_password BOOLEAN DEFAULT FALSE COMMENT 'Forcer changement à première connexion',
    
    -- Périmètre hiérarchique pour CORDO/VIEWER
    root_node_id BIGINT NULL,
    
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    
    INDEX idx_username (username),
    INDEX idx_enabled (enabled),
    INDEX idx_root_node_id (root_node_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Utilisateurs de l''application';

-- 6. Table USER_ROLES - Associations utilisateurs-rôles
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Associations utilisateurs-rôles';

-- 7. Table USER_PERMISSIONS - Permissions granulaires (optionnel, pour droits spécifiques)
CREATE TABLE IF NOT EXISTS user_permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Identifiant technique',
    user_id BIGINT NOT NULL COMMENT 'Utilisateur qui a le droit',
    person_id BIGINT NULL COMMENT 'Personne concernée (NULL = accès global)',
    permission_type VARCHAR(50) NOT NULL COMMENT 'Type de permission : CREATE, READ, UPDATE, DELETE',
    
    -- Contrainte pour éviter les doublons
    CONSTRAINT unique_user_permission UNIQUE (user_id, person_id, permission_type),
    
    CONSTRAINT fk_user_permissions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_permissions_person FOREIGN KEY (person_id) REFERENCES persons(id) ON DELETE CASCADE,
    
    INDEX idx_user_id (user_id),
    INDEX idx_person_id (person_id),
    INDEX idx_permission_type (permission_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Permissions granulaires pour l''accès aux nœuds';

-- === DONNÉES DE TEST (COMMENTER EN PRODUCTION) ===
-- Ces données sont créées uniquement si aucune personne n'existe déjà
-- Décommentez cette section en développement, commentez en production

/*
INSERT INTO roles (name) VALUES ('ADMIN') ON DUPLICATE KEY UPDATE name=name;
INSERT INTO roles (name) VALUES ('CORDO') ON DUPLICATE KEY UPDATE name=name;
INSERT INTO roles (name) VALUES ('VIEWER') ON DUPLICATE KEY UPDATE name=name;

-- Créer un utilisateur admin si n'existe pas
INSERT IGNORE INTO users (username, password, enabled, must_change_password) 
VALUES ('admin', '$2a$10$YourEncodedPasswordHere', TRUE, TRUE);

-- Associer le rôle ADMIN à l'utilisateur admin
INSERT IGNORE INTO user_roles (user_id, role_id) 
SELECT u.id, r.id FROM users u, roles r 
WHERE u.username = 'admin' AND r.name = 'ADMIN';
*/

-- === VUES UTILES ===

-- Vue pour voir tous les membres de la famille avec leur rôle et permissions
CREATE OR REPLACE VIEW IF NOT EXISTS v_family_tree_with_access AS
SELECT 
    p.id as person_id,
    p.first_name,
    p.last_name,
    p.birth_date,
    p.city,
    p.gender,
    r.name as role_name,
    up.permission_type as has_permission
FROM persons p
LEFT JOIN user_roles ur ON p.id = (SELECT person_id FROM marriages m WHERE m.spouse_id = p.id LIMIT 1)
LEFT JOIN users u ON ur.user_id = u.id
LEFT JOIN roles r ON ur.role_id = r.id
LEFT JOIN user_permissions up ON u.id = up.user_id;

-- === DONNÉES DE DÉMONSTRATION (pour la vue épurée initiale) ===
/*
-- Créer le père (HOMME)
INSERT INTO persons (first_name, last_name, birth_date, city, gender) VALUES 
('Jean', 'Dupont', '1965-05-15', 'Paris', 'HOMME');

-- Créer la mère (FEMME)
INSERT INTO persons (first_name, last_name, birth_date, city, gender) VALUES 
('Marie', 'Dupont', '1970-08-22', 'Lyon', 'FEMME');

-- Créer le lien de mariage
INSERT INTO marriages (person_id, spouse_id, marriage_date) VALUES 
((SELECT id FROM persons WHERE first_name='Jean' AND last_name='Dupont'),
 (SELECT id FROM persons WHERE first_name='Marie' AND last_name='Dupont'),
 '1995-06-10');

-- Créer un enfant (HOMME)
INSERT INTO persons (first_name, last_name, birth_date, city, gender) VALUES 
('Thomas', 'Dupont', '2000-03-05', 'Paris', 'HOMME');

-- Créer le lien mère-enfant
INSERT INTO family_links (mother_id, child_id) VALUES 
((SELECT id FROM persons WHERE first_name='Marie' AND last_name='Dupont'),
 (SELECT id FROM persons WHERE first_name='Thomas' AND last_name='Dupont'));

-- Créer une fille (FEMME)
INSERT INTO persons (first_name, last_name, birth_date, city, gender) VALUES 
('Sophie', 'Dupont', '2003-11-18', 'Lyon', 'FEMME');

-- Créer le lien mère-enfant pour la seconde fille
INSERT INTO family_links (mother_id, child_id) VALUES 
((SELECT id FROM persons WHERE first_name='Marie' AND last_name='Dupont'),
 (SELECT id FROM persons WHERE first_name='Sophie' AND last_name='Dupont'));
*/