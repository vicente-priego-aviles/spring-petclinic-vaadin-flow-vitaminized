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
