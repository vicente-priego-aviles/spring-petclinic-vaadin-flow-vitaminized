INSERT INTO vets VALUES (default, 'James', 'Carter');
INSERT INTO vets VALUES (default, 'Helen', 'Leary');
INSERT INTO vets VALUES (default, 'Linda', 'Douglas');
INSERT INTO vets VALUES (default, 'Rafael', 'Ortega');
INSERT INTO vets VALUES (default, 'Henry', 'Stevens');
INSERT INTO vets VALUES (default, 'Sharon', 'Jenkins');

INSERT INTO specialties VALUES (default, 'radiology');
INSERT INTO specialties VALUES (default, 'surgery');
INSERT INTO specialties VALUES (default, 'dentistry');

INSERT INTO vet_specialties VALUES (2, 1);
INSERT INTO vet_specialties VALUES (3, 2);
INSERT INTO vet_specialties VALUES (3, 3);
INSERT INTO vet_specialties VALUES (4, 2);
INSERT INTO vet_specialties VALUES (5, 1);

INSERT INTO types VALUES (default, 'cat');
INSERT INTO types VALUES (default, 'dog');
INSERT INTO types VALUES (default, 'lizard');
INSERT INTO types VALUES (default, 'snake');
INSERT INTO types VALUES (default, 'bird');
INSERT INTO types VALUES (default, 'hamster');

INSERT INTO owners VALUES (default, 'George', 'Franklin', '110 W. Liberty St.', 'Madison', '6085551023');
INSERT INTO owners VALUES (default, 'Betty', 'Davis', '638 Cardinal Ave.', 'Sun Prairie', '6085551749');
INSERT INTO owners VALUES (default, 'Eduardo', 'Rodriquez', '2693 Commerce St.', 'McFarland', '6085558763');
INSERT INTO owners VALUES (default, 'Harold', 'Davis', '563 Friendly St.', 'Windsor', '6085553198');
INSERT INTO owners VALUES (default, 'Peter', 'McTavish', '2387 S. Fair Way', 'Madison', '6085552765');
INSERT INTO owners VALUES (default, 'Jean', 'Coleman', '105 N. Lake St.', 'Monona', '6085552654');
INSERT INTO owners VALUES (default, 'Jeff', 'Black', '1450 Oak Blvd.', 'Monona', '6085555387');
INSERT INTO owners VALUES (default, 'Maria', 'Escobito', '345 Maple St.', 'Madison', '6085557683');
INSERT INTO owners VALUES (default, 'David', 'Schroeder', '2749 Blackhawk Trail', 'Madison', '6085559435');
INSERT INTO owners VALUES (default, 'Carlos', 'Estaban', '2335 Independence La.', 'Waunakee', '6085555487');

INSERT INTO pets VALUES (default, 'Leo', '2010-09-07', 1, 1);
INSERT INTO pets VALUES (default, 'Basil', '2012-08-06', 6, 2);
INSERT INTO pets VALUES (default, 'Rosy', '2011-04-17', 2, 3);
INSERT INTO pets VALUES (default, 'Jewel', '2010-03-07', 2, 3);
INSERT INTO pets VALUES (default, 'Iggy', '2010-11-30', 3, 4);
INSERT INTO pets VALUES (default, 'George', '2010-01-20', 4, 5);
INSERT INTO pets VALUES (default, 'Samantha', '2012-09-04', 1, 6);
INSERT INTO pets VALUES (default, 'Max', '2012-09-04', 1, 6);
INSERT INTO pets VALUES (default, 'Lucky', '2011-08-06', 5, 7);
INSERT INTO pets VALUES (default, 'Mulligan', '2007-02-24', 2, 8);
INSERT INTO pets VALUES (default, 'Freddy', '2010-03-09', 5, 9);
INSERT INTO pets VALUES (default, 'Lucky', '2010-06-24', 2, 10);
INSERT INTO pets VALUES (default, 'Sly', '2012-06-08', 1, 10);

INSERT INTO visits VALUES (default, 7, '2013-01-01', 'rabies shot');
INSERT INTO visits VALUES (default, 8, '2013-01-02', 'rabies shot');
INSERT INTO visits VALUES (default, 8, '2013-01-03', 'neutered');
INSERT INTO visits VALUES (default, 7, '2013-01-04', 'spayed');

INSERT INTO medical_records VALUES (default, 1, 1, '2023-03-15', 'Annual wellness examination - healthy', 'Routine vaccination and physical exam completed', 'Feline distemper vaccine', '2024-03-15', 'Cat is in excellent health. Weight stable at 4.5kg.');
INSERT INTO medical_records VALUES (default, 1, 2, '2023-08-20', 'Minor skin irritation on left ear', 'Topical antifungal treatment prescribed', 'Miconazole cream 2%', '2023-09-03', 'Apply cream twice daily for 2 weeks. Monitor for improvement.');
INSERT INTO medical_records VALUES (default, 2, 3, '2023-05-10', 'Dental disease - moderate tartar buildup', 'Professional dental cleaning performed under anesthesia', 'Clindamycin 75mg', '2023-05-24', 'Dental cleaning successful. Recommend dental treats and regular brushing.');
INSERT INTO medical_records VALUES (default, 3, 4, '2023-06-22', 'Limping on right front leg - suspected sprain', 'Rest and anti-inflammatory medication prescribed', 'Carprofen 25mg', '2023-07-06', 'Restrict activity for 2 weeks. Follow up if no improvement.');
INSERT INTO medical_records VALUES (default, 3, 4, '2023-07-06', 'Follow-up: Sprain resolved', 'Physical examination shows full recovery', NULL, NULL, 'Dog has fully recovered. Normal activity can resume.');
INSERT INTO medical_records VALUES (default, 7, 5, '2023-01-15', 'Respiratory infection - upper respiratory symptoms', 'Antibiotic therapy initiated', 'Amoxicillin 50mg', '2023-01-29', 'Sneezing and nasal discharge present. Keep warm and hydrated.');
INSERT INTO medical_records VALUES (default, 7, 5, '2023-01-29', 'Follow-up: Respiratory infection resolved', 'Symptoms cleared, treatment completed successfully', NULL, NULL, 'Full recovery. No further treatment needed.');
INSERT INTO medical_records VALUES (default, 8, 6, '2023-02-14', 'Gastrointestinal upset - vomiting and diarrhea', 'Bland diet and probiotics recommended', 'Metronidazole 125mg', '2023-02-21', 'Likely dietary indiscretion. Monitor food intake closely.');
INSERT INTO medical_records VALUES (default, 9, 1, '2023-04-05', 'Wing feather damage - broken flight feathers', 'Feathers trimmed, nutritional supplements prescribed', 'Calcium supplement', '2023-05-05', 'Bird is otherwise healthy. Feathers should regrow in 4-6 weeks.');

INSERT INTO vet_schedules VALUES (default, 1, 'MONDAY', '08:00:00', '18:00:00', TRUE, '12:00:00', '13:00:00', 8);
INSERT INTO vet_schedules VALUES (default, 1, 'TUESDAY', '08:00:00', '18:00:00', TRUE, '12:00:00', '13:00:00', 8);
INSERT INTO vet_schedules VALUES (default, 1, 'WEDNESDAY', '08:00:00', '18:00:00', TRUE, '12:00:00', '13:00:00', 8);
INSERT INTO vet_schedules VALUES (default, 1, 'THURSDAY', '08:00:00', '18:00:00', TRUE, '12:00:00', '13:00:00', 8);
INSERT INTO vet_schedules VALUES (default, 1, 'FRIDAY', '08:00:00', '16:00:00', TRUE, '12:00:00', '13:00:00', 6);
INSERT INTO vet_schedules VALUES (default, 2, 'MONDAY', '09:00:00', '17:00:00', TRUE, '12:30:00', '13:30:00', 8);
INSERT INTO vet_schedules VALUES (default, 2, 'TUESDAY', '09:00:00', '17:00:00', TRUE, '12:30:00', '13:30:00', 8);
INSERT INTO vet_schedules VALUES (default, 2, 'WEDNESDAY', '09:00:00', '17:00:00', TRUE, '12:30:00', '13:30:00', 8);
INSERT INTO vet_schedules VALUES (default, 2, 'THURSDAY', '09:00:00', '17:00:00', TRUE, '12:30:00', '13:30:00', 8);
INSERT INTO vet_schedules VALUES (default, 2, 'FRIDAY', '09:00:00', '17:00:00', TRUE, '12:30:00', '13:30:00', 8);
INSERT INTO vet_schedules VALUES (default, 3, 'MONDAY', '08:00:00', '18:00:00', TRUE, '12:00:00', '13:00:00', 10);
INSERT INTO vet_schedules VALUES (default, 3, 'TUESDAY', '08:00:00', '18:00:00', TRUE, '12:00:00', '13:00:00', 10);
INSERT INTO vet_schedules VALUES (default, 3, 'WEDNESDAY', '08:00:00', '14:00:00', TRUE, NULL, NULL, 5);
INSERT INTO vet_schedules VALUES (default, 3, 'THURSDAY', '08:00:00', '18:00:00', TRUE, '12:00:00', '13:00:00', 10);
INSERT INTO vet_schedules VALUES (default, 3, 'FRIDAY', '08:00:00', '18:00:00', TRUE, '12:00:00', '13:00:00', 10);
INSERT INTO vet_schedules VALUES (default, 4, 'TUESDAY', '10:00:00', '19:00:00', TRUE, '14:00:00', '15:00:00', 8);
INSERT INTO vet_schedules VALUES (default, 4, 'WEDNESDAY', '10:00:00', '19:00:00', TRUE, '14:00:00', '15:00:00', 8);
INSERT INTO vet_schedules VALUES (default, 4, 'THURSDAY', '10:00:00', '19:00:00', TRUE, '14:00:00', '15:00:00', 8);
INSERT INTO vet_schedules VALUES (default, 4, 'FRIDAY', '10:00:00', '19:00:00', TRUE, '14:00:00', '15:00:00', 8);
INSERT INTO vet_schedules VALUES (default, 4, 'SATURDAY', '09:00:00', '14:00:00', TRUE, NULL, NULL, 5);
INSERT INTO vet_schedules VALUES (default, 5, 'MONDAY', '08:00:00', '16:00:00', TRUE, '12:00:00', '12:30:00', 8);
INSERT INTO vet_schedules VALUES (default, 5, 'WEDNESDAY', '08:00:00', '16:00:00', TRUE, '12:00:00', '12:30:00', 8);
INSERT INTO vet_schedules VALUES (default, 5, 'FRIDAY', '08:00:00', '16:00:00', TRUE, '12:00:00', '12:30:00', 8);
INSERT INTO vet_schedules VALUES (default, 6, 'MONDAY', '07:00:00', '15:00:00', TRUE, '11:00:00', '11:30:00', 8);
INSERT INTO vet_schedules VALUES (default, 6, 'TUESDAY', '07:00:00', '15:00:00', TRUE, '11:00:00', '11:30:00', 8);
INSERT INTO vet_schedules VALUES (default, 6, 'WEDNESDAY', '07:00:00', '15:00:00', TRUE, '11:00:00', '11:30:00', 8);
INSERT INTO vet_schedules VALUES (default, 6, 'THURSDAY', '07:00:00', '15:00:00', TRUE, '11:00:00', '11:30:00', 8);
INSERT INTO vet_schedules VALUES (default, 6, 'FRIDAY', '07:00:00', '15:00:00', TRUE, '11:00:00', '11:30:00', 8);

INSERT INTO vet_unavailability VALUES (default, 1, '2025-12-24 00:00:00', '2025-12-26 23:59:59', 'Christmas Holiday', 'VACATION', TRUE, FALSE, NULL);
INSERT INTO vet_unavailability VALUES (default, 2, '2025-12-31 00:00:00', '2026-01-02 23:59:59', 'New Year Holiday', 'VACATION', TRUE, FALSE, NULL);
INSERT INTO vet_unavailability VALUES (default, 3, '2026-01-15 09:00:00', '2026-01-17 18:00:00', 'Veterinary Conference', 'CONFERENCE', FALSE, FALSE, NULL);
INSERT INTO vet_unavailability VALUES (default, 4, '2025-12-20 00:00:00', '2025-12-20 23:59:59', 'Personal day', 'PERSONAL', TRUE, FALSE, NULL);

INSERT INTO appointments VALUES (default, 1, 1, '2025-12-15 09:00:00', 30, 'CHECKUP', 'SCHEDULED', 'Annual wellness checkup', 'Please check ears as well', NULL, '2025-12-10 10:00:00', '2025-12-10 10:00:00', NULL, FALSE, NULL, NULL, FALSE, FALSE, 0);
INSERT INTO appointments VALUES (default, 2, 2, '2025-12-15 10:00:00', 15, 'VACCINATION', 'CONFIRMED', 'Rabies vaccination booster', NULL, NULL, '2025-12-08 14:30:00', '2025-12-09 09:00:00', NULL, FALSE, NULL, NULL, FALSE, TRUE, 0);
INSERT INTO appointments VALUES (default, 3, 3, '2025-12-16 11:00:00', 120, 'SURGERY', 'SCHEDULED', 'Dental surgery - tooth extraction', 'Dog has been fasting since last night', NULL, '2025-12-05 16:00:00', '2025-12-05 16:00:00', NULL, FALSE, NULL, NULL, FALSE, FALSE, 0);
INSERT INTO appointments VALUES (default, 4, 4, '2025-12-16 14:00:00', 30, 'CONSULTATION', 'SCHEDULED', 'Discuss diet and weight management', 'Concerned about weight gain', NULL, '2025-12-10 11:00:00', '2025-12-10 11:00:00', NULL, FALSE, NULL, NULL, FALSE, FALSE, 0);
INSERT INTO appointments VALUES (default, 7, 5, '2025-12-17 08:30:00', 30, 'CHECKUP', 'CONFIRMED', 'Post-surgery follow-up', NULL, 'Recovery progressing well', '2025-12-01 09:00:00', '2025-12-02 10:00:00', NULL, FALSE, NULL, NULL, TRUE, TRUE, 0);
INSERT INTO appointments VALUES (default, 8, 6, '2025-12-17 09:00:00', 45, 'EMERGENCY', 'COMPLETED', 'Sudden lethargy and loss of appetite', 'Started yesterday evening', 'Prescribed antibiotics, follow up in 1 week', '2025-12-11 07:00:00', '2025-12-11 10:30:00', NULL, FALSE, NULL, NULL, TRUE, TRUE, 0);
INSERT INTO appointments VALUES (default, 9, 1, '2025-12-18 10:00:00', 30, 'CHECKUP', 'CANCELLED', 'Routine wing examination', NULL, NULL, '2025-12-06 12:00:00', '2025-12-10 08:00:00', 'Owner rescheduled due to travel', FALSE, NULL, NULL, FALSE, FALSE, 0);
INSERT INTO appointments VALUES (default, 10, 2, '2025-12-18 11:00:00', 30, 'VACCINATION', 'SCHEDULED', 'Annual vaccinations', 'First time at this clinic', NULL, '2025-12-11 15:00:00', '2025-12-11 15:00:00', NULL, FALSE, NULL, NULL, FALSE, FALSE, 0);
INSERT INTO appointments VALUES (default, 11, 3, '2025-12-19 09:00:00', 20, 'FOLLOW_UP', 'SCHEDULED', 'Check healing progress', NULL, NULL, '2025-12-10 14:00:00', '2025-12-10 14:00:00', NULL, FALSE, NULL, NULL, FALSE, FALSE, 0);
INSERT INTO appointments VALUES (default, 12, 4, '2025-12-19 15:00:00', 30, 'CONSULTATION', 'WAITLISTED', 'Skin allergy consultation', 'Has been scratching a lot lately', NULL, '2025-12-11 16:00:00', '2025-12-11 16:00:00', NULL, FALSE, NULL, NULL, FALSE, FALSE, 0);
