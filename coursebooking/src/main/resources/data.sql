-- Insertions d'etudiants
INSERT INTO student (student_id, name) VALUES
('c72f7641-e4aa-4f0e-abb9-d940c998b469', 'Alice Dupont'),
('31b137d6-f0a6-4fd4-8cd8-cb77304d51e6', 'Bob Martin');

-- Insertion d un cours avec une capacite de 2 pour que le cours soit disponible
INSERT INTO course (course_id, name, capacity) VALUES
('7995ac15-7bcc-4f77-a385-b281b78a8744', 'Spring Boot Basics', 2);

-- Insertion d un cours avec une capacite de 0 pour que le cours soit complet
INSERT INTO course (course_id, name, capacity) VALUES
('ae3eb0ef-e563-414b-83ca-1543b4289391', 'Kafka for Beginners', 0);
