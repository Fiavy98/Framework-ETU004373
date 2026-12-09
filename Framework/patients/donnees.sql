USE gestion_patient;
SET NAMES utf8mb4;
START TRANSACTION;

-- Comptes de démonstration uniquement. Mot de passe commun des deux patients : DemoPatient2026!
-- Mot de passe du médecin : DemoMedecin2026!
-- Les mots de passe ci-dessous sont des hashes PHP password_hash().
INSERT IGNORE INTO utilisateurs (email, mot_de_passe, role) VALUES
('patient1@example.test', '$2y$10$XsgpxVmV2bHo2i43fFk/ROaQT9HgjGmJmPm7H63a.Gd/Anwsc.BfC', 'PATIENT'),
('patient2@example.test', '$2y$10$XsgpxVmV2bHo2i43fFk/ROaQT9HgjGmJmPm7H63a.Gd/Anwsc.BfC', 'PATIENT'),
('medecin@example.test', '$2y$10$RNL2e8Tj8DGhfZrcac.ctemi4viVfSS.2aP0WhpzS5LADtSCIllvu', 'MEDECIN');

INSERT INTO patients (utilisateur_id, nom, prenom, date_naissance, sexe, telephone, adresse)
SELECT u.id, 'Rasoanaivo', 'Mamy', '1995-04-12', 'F', '+261 34 00 000 01', 'Antananarivo'
FROM utilisateurs u
WHERE u.email = 'patient1@example.test' AND u.role = 'PATIENT'
  AN000D NOT EXISTS (SELECT 1 FROM patients p WHERE p.utilisateur_id = u.id);

INSERT INTO patients (utilisateur_id, nom, prenom, date_naissance, sexe, telephone, adresse)
SELECT u.id, 'Andrianina', 'Tojo', '1988-09-23', 'M', '+261 34 00 000 02', 'Antananarivo'
FROM utilisateurs u
WHERE u.email = 'patient2@example.test' AND u.role = 'PATIENT'
  AND NOT EXISTS (SELECT 1 FROM patients p WHERE p.utilisateur_id = u.id);

INSERT INTO medecins (utilisateur_id, nom, prenom, specialite)
SELECT u.id, 'Rakoto', 'Hery', 'Médecine générale'
FROM utilisateurs u
WHERE u.email = 'medecin@example.test' AND u.role = 'MEDECIN'
  AND NOT EXISTS (SELECT 1 FROM medecins m WHERE m.utilisateur_id = u.id);

INSERT INTO dossiers_medicaux (patient_id, medecin_utilisateur_id, groupe_sanguin, allergies, antecedents_medicaux)
SELECT p.id, m.utilisateur_id, 'O+', 'Aucune allergie connue', 'Aucun antécédent déclaré'
FROM patients p
JOIN utilisateurs pu ON pu.id = p.utilisateur_id
JOIN medecins m ON m.utilisateur_id = (SELECT id FROM utilisateurs WHERE email = 'medecin@example.test' AND role = 'MEDECIN' LIMIT 1)
WHERE pu.email = 'patient1@example.test'
  AND NOT EXISTS (SELECT 1 FROM dossiers_medicaux d WHERE d.patient_id = p.id);

INSERT INTO dossiers_medicaux (patient_id, medecin_utilisateur_id, groupe_sanguin, allergies, antecedents_medicaux)
SELECT p.id, m.utilisateur_id, 'A+', 'Pollen', 'Asthme léger durant l’enfance'
FROM patients p
JOIN utilisateurs pu ON pu.id = p.utilisateur_id
JOIN medecins m ON m.utilisateur_id = (SELECT id FROM utilisateurs WHERE email = 'medecin@example.test' AND role = 'MEDECIN' LIMIT 1)
WHERE pu.email = 'patient2@example.test'
  AND NOT EXISTS (SELECT 1 FROM dossiers_medicaux d WHERE d.patient_id = p.id);

COMMIT;
