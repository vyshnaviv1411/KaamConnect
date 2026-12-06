-- KaamConnect public seed data: service catalogue and fee configuration.

SET FOREIGN_KEY_CHECKS=0;

INSERT INTO `service_categories` (`category_id`,`active`,`category_name`,`created_at`,`description`,`updated_at`) VALUES
(1,1,'Electrical Services','2026-11-04 17:29:29.000000','Installation, maintenance and electrical repairs','2026-11-04 17:30:52.000000'),
(2,1,'Plumbing','2026-11-04 17:29:39.000000','Plumbing installation and repair services','2026-11-04 17:29:39.000000'),
(3,1,'Home Cleaning','2026-11-13 17:02:23.000000','Deep cleaning, bathroom cleaning, kitchen cleaning and household cleaning services','2026-11-13 17:02:23.000000'),
(4,1,'Painting','2026-11-13 17:02:23.000000','Interior painting, exterior painting, wall painting and repainting services','2026-11-13 17:02:23.000000'),
(5,1,'Carpentry','2026-11-13 17:02:23.000000','Furniture repair, furniture installation and custom woodwork services','2026-11-13 17:02:23.000000'),
(6,1,'Appliance Repair','2026-11-13 17:02:23.000000','Repair and maintenance of refrigerators, washing machines and other household appliances','2026-11-13 17:02:23.000000'),
(7,1,'AC Services','2026-11-13 17:02:23.000000','Air conditioner installation, servicing, maintenance and repair','2026-11-13 17:02:23.000000'),
(8,1,'Pest Control','2026-11-13 17:02:23.000000','Household pest inspection, prevention and treatment services','2026-11-13 17:02:23.000000'),
(9,1,'Gardening','2026-11-13 17:02:23.000000','Garden maintenance, plant care and outdoor landscaping services','2026-11-13 17:02:23.000000'),
(10,1,'Handyman Services','2026-11-13 17:02:23.000000','General household maintenance, installations and minor repairs','2026-11-13 17:02:23.000000');

INSERT INTO `service_specialisations` (`specialisation_id`,`active`,`created_at`,`description`,`specialisation_name`,`updated_at`,`category_id`) VALUES
(1,1,'2026-11-04 17:31:15.000000','Residential electrical wiring services','Residential Wiring','2026-11-04 17:32:59.000000',1),
(2,1,'2026-11-04 17:31:23.000000','Installation and replacement of ceiling fans','Fan Installation','2026-11-04 17:31:23.000000',1),
(3,1,'2026-11-13 17:05:01.000000','Repair and replacement of damaged switches and electrical sockets','Switch and Socket Repair','2026-11-13 17:05:01.000000',1),
(4,1,'2026-11-13 17:05:01.000000','Installation of ceiling lights, LED lights and decorative lighting','Lighting Installation','2026-11-13 17:05:01.000000',1),
(5,1,'2026-11-13 17:05:01.000000','Diagnosis and repair of common household electrical faults','Electrical Fault Repair','2026-11-13 17:05:01.000000',1),
(6,1,'2026-11-13 17:05:01.000000','Repair and replacement of leaking taps and faucets','Tap and Faucet Repair','2026-11-13 17:05:01.000000',2),
(7,1,'2026-11-13 17:05:01.000000','Detection and repair of leaking household water pipes','Pipe Leakage Repair','2026-11-13 17:05:01.000000',2),
(8,1,'2026-11-13 17:05:01.000000','Installation and repair of bathroom plumbing fixtures','Bathroom Plumbing','2026-11-13 17:05:01.000000',2),
(9,1,'2026-11-13 17:05:01.000000','Cleaning and clearing of blocked household drains','Drain Cleaning','2026-11-13 17:05:01.000000',2),
(10,1,'2026-11-13 17:05:01.000000','Installation and maintenance of household water tanks','Water Tank Installation','2026-11-13 17:05:01.000000',2),
(11,1,'2026-11-13 17:05:01.000000','Complete cleaning of living rooms, bedrooms and common areas','Full Home Cleaning','2026-11-13 17:05:01.000000',3),
(12,1,'2026-11-13 17:05:01.000000','Detailed cleaning and sanitisation of bathroom surfaces','Bathroom Deep Cleaning','2026-11-13 17:05:01.000000',3),
(13,1,'2026-11-13 17:05:01.000000','Deep cleaning of kitchen counters, cabinets and surfaces','Kitchen Deep Cleaning','2026-11-13 17:05:01.000000',3),
(14,1,'2026-11-13 17:05:01.000000','Cleaning and maintenance of upholstered sofas and furniture','Sofa Cleaning','2026-11-13 17:05:01.000000',3),
(15,1,'2026-11-13 17:05:01.000000','Detailed home cleaning before moving in or after moving out','Move-in/Move-out Cleaning','2026-11-13 17:05:01.000000',3),
(16,1,'2026-11-13 17:05:01.000000','Painting and finishing of interior residential walls','Interior Wall Painting','2026-11-13 17:05:01.000000',4),
(17,1,'2026-11-13 17:05:01.000000','Painting and protection of exterior home walls','Exterior Painting','2026-11-13 17:05:01.000000',4),
(18,1,'2026-11-13 17:05:01.000000','Decorative textured finishes for residential walls','Texture Painting','2026-11-13 17:05:01.000000',4),
(19,1,'2026-11-13 17:05:01.000000','Refreshing existing walls with a new coat of paint','Wall Repainting','2026-11-13 17:05:01.000000',4),
(20,1,'2026-11-13 17:05:01.000000','Repair of damaged wooden furniture and fittings','Furniture Repair','2026-11-13 17:05:01.000000',5),
(21,1,'2026-11-13 17:05:01.000000','Repair and adjustment of wooden doors and fittings','Door Repair','2026-11-13 17:05:01.000000',5),
(22,1,'2026-11-13 17:05:01.000000','Assembly and installation of household furniture','Furniture Assembly','2026-11-13 17:05:01.000000',5),
(23,1,'2026-11-13 17:05:01.000000','Installation of wall shelves and storage units','Shelf Installation','2026-11-13 17:05:01.000000',5),
(24,1,'2026-11-13 17:05:01.000000','Diagnosis and repair of household refrigerator problems','Refrigerator Repair','2026-11-13 17:05:01.000000',6),
(25,1,'2026-11-13 17:05:01.000000','Repair and maintenance of household washing machines','Washing Machine Repair','2026-11-13 17:05:01.000000',6),
(26,1,'2026-11-13 17:05:01.000000','Diagnosis and repair of microwave oven issues','Microwave Repair','2026-11-13 17:05:01.000000',6),
(27,1,'2026-11-13 17:05:01.000000','Repair and maintenance of household water purifiers','Water Purifier Repair','2026-11-13 17:05:01.000000',6),
(28,1,'2026-11-13 17:05:01.000000','Installation of residential air conditioning systems','AC Installation','2026-11-13 17:05:01.000000',7),
(29,1,'2026-11-13 17:05:01.000000','Routine air conditioner cleaning and maintenance','AC General Service','2026-11-13 17:05:01.000000',7),
(30,1,'2026-11-13 17:05:01.000000','Inspection and refrigerant refilling when required','AC Gas Refilling','2026-11-13 17:05:01.000000',7),
(31,1,'2026-11-13 17:05:01.000000','Diagnosis and repair of air conditioner faults','AC Repair','2026-11-13 17:05:01.000000',7),
(32,1,'2026-11-13 17:05:01.000000','Treatment and prevention of household cockroach infestations','Cockroach Control','2026-11-13 17:05:01.000000',8),
(33,1,'2026-11-13 17:05:01.000000','Inspection and treatment for termite infestations','Termite Treatment','2026-11-13 17:05:01.000000',8),
(34,1,'2026-11-13 17:05:01.000000','Mosquito prevention and household treatment services','Mosquito Control','2026-11-13 17:05:01.000000',8),
(35,1,'2026-11-13 17:05:01.000000','Inspection and treatment for household rodent problems','Rodent Control','2026-11-13 17:05:01.000000',8),
(36,1,'2026-11-13 17:05:01.000000','Routine maintenance and care of residential gardens','Garden Maintenance','2026-11-13 17:05:01.000000',9),
(37,1,'2026-11-13 17:05:01.000000','Pruning, watering and general care of household plants','Plant Care','2026-11-13 17:05:01.000000',9),
(38,1,'2026-11-13 17:05:01.000000','Lawn mowing, trimming and general lawn maintenance','Lawn Maintenance','2026-11-13 17:05:01.000000',9),
(39,1,'2026-11-13 17:05:01.000000','Plant selection and installation for home gardens','Plant Installation','2026-11-13 17:05:01.000000',9),
(40,1,'2026-11-13 17:05:01.000000','General minor household repairs and maintenance','Minor Home Repairs','2026-11-13 17:05:01.000000',10),
(41,1,'2026-11-13 17:05:01.000000','Installation and adjustment of curtain rods and brackets','Curtain Rod Installation','2026-11-13 17:05:01.000000',10),
(42,1,'2026-11-13 17:05:01.000000','Installation of wall-mounted television brackets','TV Mounting','2026-11-13 17:05:01.000000',10),
(43,1,'2026-11-13 17:05:01.000000','Installation of common household fixtures and fittings','Fixture Installation','2026-11-13 17:05:01.000000',10);

INSERT INTO `inspection_fee_configurations` (`configuration_id`,`active`,`base_inspection_fee`,`configuration_key`,`created_at`,`currency_code`,`maximum_inspection_fee`,`minimum_inspection_fee`,`travel_charge_per_km`,`updated_at`) VALUES
(1,1,29.00,'DEFAULT','2026-11-06 20:33:57.000000','INR',140.00,29.00,3.00,'2026-12-04 11:42:59.000000');

INSERT INTO `category_inspection_fee_configurations` (`category_configuration_id`,`active`,`base_inspection_fee`,`created_at`,`maximum_inspection_fee`,`minimum_inspection_fee`,`travel_charge_per_km`,`updated_at`,`category_id`) VALUES
(1,0,50.00,'2026-11-07 15:25:29.000000',450.00,70.00,12.00,'2026-11-17 16:09:17.000000',1);

SET FOREIGN_KEY_CHECKS=1;
