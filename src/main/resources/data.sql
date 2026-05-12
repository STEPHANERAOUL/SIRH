-- Insertion des rôles par défaut
INSERT INTO roles (name, description) VALUES
                                          ('SUPER_ADMIN', 'Super Administrateur - Tous les droits'),
                                          ('ADMIN_GENERAL', 'Administrateur Général - Configuration globale'),
                                          ('ADMIN', 'Administrateur - Gestion opérationnelle'),
                                          ('DRH', 'Directeur des Ressources Humaines'),
                                          ('RH', 'Responsable RH'),
                                          ('PERSONNEL_MANAGER', 'Manager du personnel'),
                                          ('EMPLOYE', 'Employé standard');

-- Insertion d'un utilisateur SUPER_ADMIN par défaut
INSERT INTO users (username, email, password, is_active, is_2fa_enabled)
VALUES ('superadmin', 'superadmin@todayholding.com', '$2a$12$N9qo8uLOickgx2ZMRZoMy.Mrq4H3Q6fQ5J6F4Q1z4J5Q1z4J5Q1z4J5', true, false);

-- Lier l'utilisateur SUPER_ADMIN au rôle SUPER_ADMIN
INSERT INTO user_roles (user_id, role_id)
VALUES (1, 1);