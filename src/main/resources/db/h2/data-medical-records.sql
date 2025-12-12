-- Sample Medical Records Data for H2 Database
-- This file contains sample data for the medical_records table
-- Note: This data is also included in the main data.sql file

-- Medical records for Leo (pet_id=1, owner: George Franklin)
INSERT INTO medical_records VALUES (default, 1, 1, '2023-03-15', 'Annual wellness examination - healthy', 'Routine vaccination and physical exam completed', 'Feline distemper vaccine', '2024-03-15', 'Cat is in excellent health. Weight stable at 4.5kg.');
INSERT INTO medical_records VALUES (default, 1, 2, '2023-08-20', 'Minor skin irritation on left ear', 'Topical antifungal treatment prescribed', 'Miconazole cream 2%', '2023-09-03', 'Apply cream twice daily for 2 weeks. Monitor for improvement.');

-- Medical records for Basil (pet_id=2, owner: Betty Davis)
INSERT INTO medical_records VALUES (default, 2, 3, '2023-05-10', 'Dental disease - moderate tartar buildup', 'Professional dental cleaning performed under anesthesia', 'Clindamycin 75mg', '2023-05-24', 'Dental cleaning successful. Recommend dental treats and regular brushing.');

-- Medical records for Rosy (pet_id=3, owner: Eduardo Rodriquez)
INSERT INTO medical_records VALUES (default, 3, 4, '2023-06-22', 'Limping on right front leg - suspected sprain', 'Rest and anti-inflammatory medication prescribed', 'Carprofen 25mg', '2023-07-06', 'Restrict activity for 2 weeks. Follow up if no improvement.');
INSERT INTO medical_records VALUES (default, 3, 4, '2023-07-06', 'Follow-up: Sprain resolved', 'Physical examination shows full recovery', NULL, NULL, 'Dog has fully recovered. Normal activity can resume.');

-- Medical records for Samantha (pet_id=7, owner: Jean Coleman)
INSERT INTO medical_records VALUES (default, 7, 5, '2023-01-15', 'Respiratory infection - upper respiratory symptoms', 'Antibiotic therapy initiated', 'Amoxicillin 50mg', '2023-01-29', 'Sneezing and nasal discharge present. Keep warm and hydrated.');
INSERT INTO medical_records VALUES (default, 7, 5, '2023-01-29', 'Follow-up: Respiratory infection resolved', 'Symptoms cleared, treatment completed successfully', NULL, NULL, 'Full recovery. No further treatment needed.');

-- Medical records for Max (pet_id=8, owner: Jean Coleman)
INSERT INTO medical_records VALUES (default, 8, 6, '2023-02-14', 'Gastrointestinal upset - vomiting and diarrhea', 'Bland diet and probiotics recommended', 'Metronidazole 125mg', '2023-02-21', 'Likely dietary indiscretion. Monitor food intake closely.');

-- Medical records for Lucky (pet_id=9, owner: Jeff Black)
INSERT INTO medical_records VALUES (default, 9, 1, '2023-04-05', 'Wing feather damage - broken flight feathers', 'Feathers trimmed, nutritional supplements prescribed', 'Calcium supplement', '2023-05-05', 'Bird is otherwise healthy. Feathers should regrow in 4-6 weeks.');
