-- Events
INSERT INTO events (name, description, date, location, price, total_seats, available_seats, event_type, venue_layout) VALUES ('მაიკლი', 'საუკეთესო კონცერტი თბილისში', '2026-06-20 21:45:00', 'კავეა ისთ პოინთი', 25.00, 130, 130, 'MOVIE_THEATER', '10x18');

INSERT INTO events (name, description, date, location, price, total_seats, available_seats, event_type, venue_layout) VALUES ('Champions League Final', 'UEFA Champions League Final 2026', '2026-06-01 20:00:00', 'დინამო არენა', 80.00, 500, 500, 'STADIUM', null);

INSERT INTO events (name, description, date, location, price, total_seats, available_seats, event_type, venue_layout) VALUES ('Rock Fest Tbilisi', 'Biggest rock concert of the year', '2026-07-15 21:00:00', 'Tbilisi Arena', 49.99, 500, 500, 'ROCK_CONCERT', null);

-- Movie Theater seats (event id 1)
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('5', 'A', null, 'VIP', 'AVAILABLE', 50.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('6', 'A', null, 'VIP', 'AVAILABLE', 50.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('7', 'A', null, 'VIP', 'AVAILABLE', 50.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('8', 'A', null, 'ACCESSIBILITY', 'AVAILABLE', 15.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('9', 'A', null, 'ACCESSIBILITY', 'AVAILABLE', 15.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('10', 'A', null, 'ACCESSIBILITY', 'AVAILABLE', 15.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('1', 'A', null, 'ECONOMY', 'AVAILABLE', 10.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('2', 'A', null, 'ECONOMY', 'AVAILABLE', 10.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('3', 'A', null, 'ECONOMY', 'AVAILABLE', 10.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('4', 'A', null, 'ECONOMY', 'AVAILABLE', 10.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('11', 'A', null, 'ECONOMY', 'AVAILABLE', 10.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('12', 'A', null, 'ECONOMY', 'AVAILABLE', 10.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('13', 'A', null, 'ECONOMY', 'AVAILABLE', 10.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('1', 'B', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('2', 'B', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('3', 'B', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('4', 'B', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('5', 'B', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('6', 'B', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('7', 'B', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('8', 'B', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('9', 'B', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('10', 'B', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('1', 'C', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('2', 'C', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('3', 'C', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('4', 'C', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('5', 'C', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('6', 'C', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('7', 'C', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('8', 'C', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('9', 'C', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('10', 'C', null, 'REGULAR', 'AVAILABLE', 25.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('1', 'J', null, 'ECONOMY', 'AVAILABLE', 10.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('2', 'J', null, 'ECONOMY', 'AVAILABLE', 10.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('15', 'J', null, 'ECONOMY', 'AVAILABLE', 10.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('16', 'J', null, 'ECONOMY', 'AVAILABLE', 10.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('17', 'J', null, 'ECONOMY', 'AVAILABLE', 10.00, 1);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('18', 'J', null, 'ECONOMY', 'AVAILABLE', 10.00, 1);

-- Stadium seats (event id 2)
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('1', 'A', '8', 'VIP', 'AVAILABLE', 150.00, 2);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('2', 'A', '8', 'VIP', 'AVAILABLE', 150.00, 2);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('3', 'A', '8', 'VIP', 'AVAILABLE', 150.00, 2);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('1', 'A', '9', 'VIP', 'AVAILABLE', 150.00, 2);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('2', 'A', '9', 'VIP', 'AVAILABLE', 150.00, 2);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('1', 'A', '6', 'REGULAR', 'AVAILABLE', 80.00, 2);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('2', 'A', '6', 'REGULAR', 'AVAILABLE', 80.00, 2);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('3', 'A', '6', 'REGULAR', 'AVAILABLE', 80.00, 2);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('1', 'A', '11', 'REGULAR', 'AVAILABLE', 80.00, 2);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('2', 'A', '11', 'REGULAR', 'AVAILABLE', 80.00, 2);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('1', 'A', '23', 'ECONOMY', 'AVAILABLE', 30.00, 2);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('2', 'A', '23', 'ECONOMY', 'AVAILABLE', 30.00, 2);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('3', 'A', '23', 'ECONOMY', 'AVAILABLE', 30.00, 2);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('1', 'A', '24', 'ECONOMY', 'AVAILABLE', 30.00, 2);
INSERT INTO seats (seat_number, row, section, seat_type, status, price, event_id) VALUES ('2', 'A', '24', 'ECONOMY', 'AVAILABLE', 30.00, 2);