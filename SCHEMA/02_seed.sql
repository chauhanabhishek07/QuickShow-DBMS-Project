USE quickshow;

-- =========================================================
-- 1. Demo Admin & Customer Accounts
-- Password for all demo accounts: password
-- Hash algorithm: BCrypt (strength 10)
-- =========================================================

INSERT INTO Admin (FirstName, MiddleName, LastName, Role, Password, Email)
VALUES
('QuickShow', NULL, 'Admin', 'ADMIN',
 '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
 'admin@quickshow.com');

INSERT INTO Customer
    (FirstName, MiddleName, LastName, DOB, Gender, PhoneNo, Password,
     HouseNo, Street, Area, City, State, PinCode)
VALUES
('Aarav', NULL, 'Sharma', '2001-05-14', 'M', '9811001122',
 '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
 '14B', 'Saket Main Rd', 'Saket', 'New Delhi', 'Delhi', '110017'),

('Priya', NULL, 'Nair', '1999-11-22', 'F', '9820003344',
 '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
 '204', 'Linking Road', 'Bandra West', 'Mumbai', 'Maharashtra', '400050'),

('Rohan', NULL, 'Verma', '2002-08-03', 'M', '9845005566',
 '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
 '88A', '100 Feet Road', 'Indiranagar', 'Bengaluru', 'Karnataka', '560038');

INSERT INTO CustomerEmails (UserID, Email)
VALUES
(1, 'aarav@quickshow.com'),
(2, 'priya@quickshow.com'),
(3, 'rohan@quickshow.com');

-- =========================================================
-- 2. Theatres (12 across major Indian cities)
-- =========================================================

INSERT INTO Theatre
    (Name, ContactNo, BuildingName, Street, Area, City, State, PinCode)
VALUES
('PVR Select Citywalk', '9876543210', 'Select Citywalk Mall',
 'Press Enclave Road', 'Saket', 'New Delhi', 'Delhi', '110017'),

('INOX Nehru Place', '9876543211', 'Nehru Place Mall',
 'Nehru Place Road', 'Nehru Place', 'New Delhi', 'Delhi', '110019'),

('PVR ICON Phoenix', '9876543212', 'Phoenix Palladium',
 'Senapati Bapat Marg', 'Lower Parel', 'Mumbai', 'Maharashtra', '400013'),

('INOX R City', '9876543213', 'R City Mall',
 'LBS Marg', 'Ghatkopar West', 'Mumbai', 'Maharashtra', '400086'),

('PVR Orion Mall', '9876543214', 'Orion Mall',
 'Dr Rajkumar Road', 'Rajajinagar', 'Bengaluru', 'Karnataka', '560055'),

('INOX Garuda Mall', '9876543215', 'Garuda Mall',
 'Magrath Road', 'Ashok Nagar', 'Bengaluru', 'Karnataka', '560025'),

('PVR Next Galleria', '9876543216', 'Next Galleria Mall',
 'Panjagutta Main Road', 'Panjagutta', 'Hyderabad', 'Telangana', '500082'),

('AMB Cinemas', '9876543217', 'Sarath City Capital Mall',
 'Gachibowli-Miyapur', 'Kondapur', 'Hyderabad', 'Telangana', '500084'),

('PVR VR Chennai', '9876543218', 'VR Chennai Mall',
 'Jawaharlal Nehru', 'Anna Nagar', 'Chennai', 'Tamil Nadu', '600040'),

('INOX South City', '9876543219', 'South City Mall',
 'Prince Anwar Shah', 'Jadavpur', 'Kolkata', 'West Bengal', '700068'),

('PVR Lulu Mall', '9876543220', 'Lulu Mall',
 'Amar Shaheed Path', 'Sushant Golf City', 'Lucknow', 'Uttar Pradesh', '226030'),

('IP Cinemas', '9876543221', 'IP Vijaya Mall',
 'Bhelupur Road', 'Bhelupur', 'Varanasi', 'Uttar Pradesh', '221010');

-- =========================================================
-- 3. Movies (20 titles, dynamic ReleaseDate within -13 to -1 days)
-- =========================================================

INSERT INTO Movie
    (Title, Poster, Language, Genre, Duration, ReleaseDate, IMDbRating, Certificate, Director, Description)
VALUES
('Interstellar',
 'https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg',
 'English', 'Sci-Fi', 169, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 8.7, 'UA_13_PLUS', 'Christopher Nolan',
 'A team of explorers travels through a wormhole beyond our galaxy to discover whether humanity has a future among the stars.'),

('Inception',
 'https://image.tmdb.org/t/p/w500/oYuLEt3zVCKq57qu2F8dT7NIa6f.jpg',
 'English', 'Sci-Fi Thriller', 148, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 8.8, 'UA_13_PLUS', 'Christopher Nolan',
 'A skilled extractor enters corporate targets dreams to steal secrets and is offered a chance to erase his criminal past.'),

('The Dark Knight',
 'https://image.tmdb.org/t/p/w500/qJ2tW6WMUDux911r6m7haRef0WH.jpg',
 'English', 'Action Crime', 152, DATE_SUB(CURDATE(), INTERVAL 6 DAY), 9.0, 'UA_16_PLUS', 'Christopher Nolan',
 'Batman faces the Joker, an anarchic mastermind who pushes Gotham City to the brink of chaos.'),

('Oppenheimer',
 'https://image.tmdb.org/t/p/w500/8Gxv8gSFCU0XGDykEGv7zR1n2ua.jpg',
 'English', 'Biography Drama', 180, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 8.3, 'A', 'Christopher Nolan',
 'The story of physicist J. Robert Oppenheimer and his pivotal role in developing the first atomic weapon.'),

('Dune',
 'https://image.tmdb.org/t/p/w500/v1tRXZ4JtD2Iv6fjkPvT4GiwslV.jpg',
 'English', 'Sci-Fi Adventure', 155, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 8.0, 'UA_13_PLUS', 'Denis Villeneuve',
 'A gifted young nobleman travels to the most dangerous desert planet in the universe to secure the future of his people.'),

('Spider-Man: Across the Spider-Verse',
 'https://image.tmdb.org/t/p/w500/8Vt6mWEReuy4Of61Lnj5Xj704m8.jpg',
 'English', 'Animation Action', 140, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 8.6, 'U', 'Joaquim Dos Santos',
 'Miles Morales catapults across the Multiverse and encounters a team of Spider-People charged with protecting its existence.'),

('The Matrix',
 'https://image.tmdb.org/t/p/w500/f89U3ADr1oiB1s9GkdPOEpXUk5H.jpg',
 'English', 'Sci-Fi Action', 136, DATE_SUB(CURDATE(), INTERVAL 8 DAY), 8.7, 'A', 'Lana Wachowski',
 'A computer hacker learns from mysterious rebels about the true nature of his simulated reality and his role in the war against its controllers.'),

('Gladiator',
 'https://image.tmdb.org/t/p/w500/ty8TGRuvJLPUmAR1H1nRIsgwvim.jpg',
 'English', 'Action Drama', 155, DATE_SUB(CURDATE(), INTERVAL 10 DAY), 8.5, 'UA_16_PLUS', 'Ridley Scott',
 'A betrayed Roman general rises through the ranks of the gladiatorial arena to avenge the murder of his family and emperor.'),

('Fight Club',
 'https://image.tmdb.org/t/p/w500/jSziioSwPVrOy9Yow3XhWIBDjq1.jpg',
 'English', 'Drama Thriller', 139, DATE_SUB(CURDATE(), INTERVAL 11 DAY), 8.8, 'A', 'David Fincher',
 'An insomniac office worker and a charismatic soap maker form an underground club that spirals far beyond their control.'),

('Joker',
 'https://image.tmdb.org/t/p/w500/udDclJoHjfjb8Ekgsd4FDteOkCU.jpg',
 'English', 'Crime Drama', 122, DATE_SUB(CURDATE(), INTERVAL 12 DAY), 8.4, 'A', 'Todd Phillips',
 'Isolated and disregarded by society, a struggling stand-up comedian in Gotham descends into madness and ignites a citywide uprising.'),

('Dangal',
 'https://image.tmdb.org/t/p/w500/cJRPOLEexI7qp2DKtFfCh7YaaUG.jpg',
 'Hindi', 'Sports Drama', 161, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 8.3, 'U', 'Nitesh Tiwari',
 'A former wrestler defies social expectations to train his daughters into world-class championship wrestlers.'),

('3 Idiots',
 'https://image.tmdb.org/t/p/w500/66A9MqXOyVFCssoloscw79z8Tew.jpg',
 'Hindi', 'Comedy Drama', 170, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 8.4, 'UA_13_PLUS', 'Rajkumar Hirani',
 'Two friends search for their long-lost college companion while revisiting how he challenged rigid engineering education.'),

('Andhadhun',
 'https://image.tmdb.org/t/p/w500/dy3K6hNvwE05siGgiLJcEiwgpdO.jpg',
 'Hindi', 'Mystery Thriller', 139, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 8.2, 'UA_13_PLUS', 'Sriram Raghavan',
 'A series of bizarre twists upends the life of a pianist pretending to be blind after he becomes the sole witness to a murder.'),

('Jawan',
 'https://image.tmdb.org/t/p/w500/jFt1gS4BGHlK8xt76Y81Alp4dbt.jpg',
 'Hindi', 'Action Thriller', 169, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 6.9, 'UA_16_PLUS', 'Atlee',
 'A vigilante driven by a personal vendetta leads a skilled crew in daring operations to expose systemic corruption.'),

('Chak De! India',
 'https://image.tmdb.org/t/p/w500/mmFMgEsTRCAGAtwffGpuo3mJsxN.jpg',
 'Hindi', 'Sports Drama', 153, DATE_SUB(CURDATE(), INTERVAL 9 DAY), 8.1, 'U', 'Shimit Amin',
 'A disgraced former hockey captain coaches the Indian national womens team toward redemption at the World Cup.'),

('Rang De Basanti',
 'https://image.tmdb.org/t/p/w500/f1bF8CHzEu621bPSIg6XiUNAabh.jpg',
 'Hindi', 'Drama History', 167, DATE_SUB(CURDATE(), INTERVAL 13 DAY), 8.1, 'UA_13_PLUS', 'Rakeysh Omprakash Mehra',
 'A group of carefree Delhi students cast in a documentary about Indian revolutionaries undergo a profound awakening after a tragedy.'),

('RRR',
 'https://image.tmdb.org/t/p/w500/nEufeZlyAOLqO2brrs0yeF1lgXO.jpg',
 'Telugu', 'Action Drama', 187, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 7.8, 'UA_13_PLUS', 'S S Rajamouli',
 'Two legendary revolutionaries forge an intense brotherhood while fighting against colonial rule in 1920s India.'),

('Manjummel Boys',
 'https://image.tmdb.org/t/p/w500/awOxXBZHh3jvFEOLJvTaJOX5urU.jpg',
 'Malayalam', 'Adventure Thriller', 135, DATE_SUB(CURDATE(), INTERVAL 6 DAY), 8.2, 'UA_13_PLUS', 'Chidambaram',
 'A trip to Kodaikanal turns into a desperate survival rescue when one friend falls into the treacherous Guna Caves.'),

('Parasite',
 'https://image.tmdb.org/t/p/w500/7IiTTgloJzvGI1TAYymCfbfl3vT.jpg',
 'Korean', 'Drama Thriller', 132, DATE_SUB(CURDATE(), INTERVAL 7 DAY), 8.5, 'A', 'Bong Joon-ho',
 'A struggling family schemes to infiltrate a wealthy household one job at a time until an unexpected secret unravels everything.'),

('Spirited Away',
 'https://image.tmdb.org/t/p/w500/39wmItIWsg5sZMyRUHLkWBcuVCM.jpg',
 'Japanese', 'Animation Fantasy', 125, DATE_SUB(CURDATE(), INTERVAL 8 DAY), 8.6, 'U', 'Hayao Miyazaki',
 'A young girl wanders into a mysterious spirit realm and must work in an enchanted bathhouse to free her transformed parents.');

-- =========================================================
-- 4. Movie Cast
-- =========================================================

INSERT INTO MovieCast (MovieID, Actor)
SELECT m.MovieID, x.Actor
FROM Movie m
JOIN (
    SELECT 'Interstellar' AS Title, 'Matthew McConaughey' AS Actor
    UNION ALL SELECT 'Interstellar', 'Anne Hathaway'
    UNION ALL SELECT 'Interstellar', 'Jessica Chastain'
    UNION ALL SELECT 'Inception', 'Leonardo DiCaprio'
    UNION ALL SELECT 'Inception', 'Joseph Gordon-Levitt'
    UNION ALL SELECT 'Inception', 'Elliot Page'
    UNION ALL SELECT 'The Dark Knight', 'Christian Bale'
    UNION ALL SELECT 'The Dark Knight', 'Heath Ledger'
    UNION ALL SELECT 'The Dark Knight', 'Aaron Eckhart'
    UNION ALL SELECT 'Oppenheimer', 'Cillian Murphy'
    UNION ALL SELECT 'Oppenheimer', 'Emily Blunt'
    UNION ALL SELECT 'Oppenheimer', 'Robert Downey Jr.'
    UNION ALL SELECT 'Dune', 'Timothee Chalamet'
    UNION ALL SELECT 'Dune', 'Rebecca Ferguson'
    UNION ALL SELECT 'Dune', 'Oscar Isaac'
    UNION ALL SELECT 'Spider-Man: Across the Spider-Verse', 'Shameik Moore'
    UNION ALL SELECT 'Spider-Man: Across the Spider-Verse', 'Hailee Steinfeld'
    UNION ALL SELECT 'Spider-Man: Across the Spider-Verse', 'Oscar Isaac'
    UNION ALL SELECT 'The Matrix', 'Keanu Reeves'
    UNION ALL SELECT 'The Matrix', 'Laurence Fishburne'
    UNION ALL SELECT 'The Matrix', 'Carrie-Anne Moss'
    UNION ALL SELECT 'Gladiator', 'Russell Crowe'
    UNION ALL SELECT 'Gladiator', 'Joaquin Phoenix'
    UNION ALL SELECT 'Gladiator', 'Connie Nielsen'
    UNION ALL SELECT 'Fight Club', 'Brad Pitt'
    UNION ALL SELECT 'Fight Club', 'Edward Norton'
    UNION ALL SELECT 'Fight Club', 'Helena Bonham Carter'
    UNION ALL SELECT 'Joker', 'Joaquin Phoenix'
    UNION ALL SELECT 'Joker', 'Robert De Niro'
    UNION ALL SELECT 'Joker', 'Zazie Beetz'
    UNION ALL SELECT 'Dangal', 'Aamir Khan'
    UNION ALL SELECT 'Dangal', 'Fatima Sana Shaikh'
    UNION ALL SELECT 'Dangal', 'Sanya Malhotra'
    UNION ALL SELECT '3 Idiots', 'Aamir Khan'
    UNION ALL SELECT '3 Idiots', 'R. Madhavan'
    UNION ALL SELECT '3 Idiots', 'Sharman Joshi'
    UNION ALL SELECT 'Andhadhun', 'Ayushmann Khurrana'
    UNION ALL SELECT 'Andhadhun', 'Tabu'
    UNION ALL SELECT 'Andhadhun', 'Radhika Apte'
    UNION ALL SELECT 'Jawan', 'Shah Rukh Khan'
    UNION ALL SELECT 'Jawan', 'Nayanthara'
    UNION ALL SELECT 'Jawan', 'Vijay Sethupathi'
    UNION ALL SELECT 'Chak De! India', 'Shah Rukh Khan'
    UNION ALL SELECT 'Chak De! India', 'Vidya Malvade'
    UNION ALL SELECT 'Chak De! India', 'Sagarika Ghatge'
    UNION ALL SELECT 'Rang De Basanti', 'Aamir Khan'
    UNION ALL SELECT 'Rang De Basanti', 'Siddharth'
    UNION ALL SELECT 'Rang De Basanti', 'Sharman Joshi'
    UNION ALL SELECT 'RRR', 'N. T. Rama Rao Jr.'
    UNION ALL SELECT 'RRR', 'Ram Charan'
    UNION ALL SELECT 'RRR', 'Alia Bhatt'
    UNION ALL SELECT 'Manjummel Boys', 'Soubin Shahir'
    UNION ALL SELECT 'Manjummel Boys', 'Sreenath Bhasi'
    UNION ALL SELECT 'Manjummel Boys', 'Balu Varghese'
    UNION ALL SELECT 'Parasite', 'Song Kang-ho'
    UNION ALL SELECT 'Parasite', 'Lee Sun-kyun'
    UNION ALL SELECT 'Parasite', 'Cho Yeo-jeong'
    UNION ALL SELECT 'Spirited Away', 'Rumi Hiiragi'
    UNION ALL SELECT 'Spirited Away', 'Miyu Irino'
    UNION ALL SELECT 'Spirited Away', 'Mari Natsuki'
) x ON x.Title = m.Title;

-- =========================================================
-- 5. Screens (31 screens dynamically linked by Theatre Name)
-- Capacities: 60-100 seats (Rows A-J, 10 seats per row)
-- =========================================================

INSERT INTO Screen (ScreenName, ScreenType, SeatingCapacity, TheatreID)
SELECT x.ScreenName, x.ScreenType, x.SeatingCapacity, t.TheatreID
FROM Theatre t
JOIN (
    SELECT 'PVR Select Citywalk' AS TheatreName, 'Screen 1' AS ScreenName, 'TWO_D' AS ScreenType, 80 AS SeatingCapacity
    UNION ALL SELECT 'PVR Select Citywalk', 'Screen 2', 'THREE_D', 70
    UNION ALL SELECT 'PVR Select Citywalk', 'Screen 3', 'IMAX', 100

    UNION ALL SELECT 'INOX Nehru Place', 'Screen 1', 'TWO_D', 80
    UNION ALL SELECT 'INOX Nehru Place', 'Screen 2', 'THREE_D', 70

    UNION ALL SELECT 'PVR ICON Phoenix', 'Screen 1', 'TWO_D', 70
    UNION ALL SELECT 'PVR ICON Phoenix', 'Screen 2', 'THREE_D', 60
    UNION ALL SELECT 'PVR ICON Phoenix', 'Screen 3', 'IMAX_3D', 100

    UNION ALL SELECT 'INOX R City', 'Screen 1', 'TWO_D', 80
    UNION ALL SELECT 'INOX R City', 'Screen 2', 'THREE_D', 70
    UNION ALL SELECT 'INOX R City', 'Screen 3', 'FOUR_DX', 60

    UNION ALL SELECT 'PVR Orion Mall', 'Screen 1', 'TWO_D', 90
    UNION ALL SELECT 'PVR Orion Mall', 'Screen 2', 'THREE_D', 70

    UNION ALL SELECT 'INOX Garuda Mall', 'Screen 1', 'TWO_D', 70
    UNION ALL SELECT 'INOX Garuda Mall', 'Screen 2', 'THREE_D', 60
    UNION ALL SELECT 'INOX Garuda Mall', 'Screen 3', 'IMAX', 100

    UNION ALL SELECT 'PVR Next Galleria', 'Screen 1', 'TWO_D', 80
    UNION ALL SELECT 'PVR Next Galleria', 'Screen 2', 'THREE_D', 70

    UNION ALL SELECT 'AMB Cinemas', 'Screen 1', 'TWO_D', 80
    UNION ALL SELECT 'AMB Cinemas', 'Screen 2', 'THREE_D', 70
    UNION ALL SELECT 'AMB Cinemas', 'Screen 3', 'FOUR_DX', 60

    UNION ALL SELECT 'PVR VR Chennai', 'Screen 1', 'TWO_D', 80
    UNION ALL SELECT 'PVR VR Chennai', 'Screen 2', 'IMAX_3D', 100

    UNION ALL SELECT 'INOX South City', 'Screen 1', 'TWO_D', 70
    UNION ALL SELECT 'INOX South City', 'Screen 2', 'THREE_D', 60
    UNION ALL SELECT 'INOX South City', 'Screen 3', 'IMAX', 100

    UNION ALL SELECT 'PVR Lulu Mall', 'Screen 1', 'TWO_D', 80
    UNION ALL SELECT 'PVR Lulu Mall', 'Screen 2', 'THREE_D', 70

    UNION ALL SELECT 'IP Cinemas', 'Screen 1', 'TWO_D', 80
    UNION ALL SELECT 'IP Cinemas', 'Screen 2', 'THREE_D', 70
    UNION ALL SELECT 'IP Cinemas', 'Screen 3', 'FOUR_DX', 60
) x ON x.TheatreName = t.Name
ORDER BY t.TheatreID, x.ScreenName;

-- =========================================================
-- 6. Seats (Rows A..J, Seats 1..10 per row for ALL screens)
-- =========================================================

INSERT INTO Seat (ScreenID, SeatID, RowNo, SeatNo)
WITH RECURSIVE SeatNumbers AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1
    FROM SeatNumbers
    WHERE n < (SELECT MAX(SeatingCapacity) FROM Screen)
)
SELECT
    s.ScreenID,
    sn.n AS SeatID,
    CHAR(65 + FLOOR((sn.n - 1) / 10)) AS RowNo,
    MOD(sn.n - 1, 10) + 1 AS SeatNo
FROM Screen s
JOIN SeatNumbers sn
    ON sn.n <= s.SeatingCapacity
ORDER BY s.ScreenID, sn.n;

-- =========================================================
-- 7. Shows (Next 10 days from CURDATE(), 4 slots/day, ALL screens)
-- =========================================================

INSERT INTO `Show`
    (ShowDate, ShowTime, TicketPrice, AvailableSeats, ShowStatus, MovieID, ScreenID)
WITH RECURSIVE
Dates AS (
    SELECT 0 AS day_no
    UNION ALL
    SELECT day_no + 1
    FROM Dates
    WHERE day_no < 9
),
ShowSlots AS (
    SELECT 1 AS slot_no, '10:00:00' AS show_time
    UNION ALL SELECT 2, '14:00:00'
    UNION ALL SELECT 3, '18:00:00'
    UNION ALL SELECT 4, '21:30:00'
)
SELECT
    DATE_ADD(CURDATE(), INTERVAL d.day_no DAY) AS ShowDate,
    ss.show_time AS ShowTime,
    CASE ss.slot_no
        WHEN 1 THEN 180
        WHEN 2 THEN 220
        WHEN 3 THEN 280
        WHEN 4 THEN 340
    END AS TicketPrice,
    sc.SeatingCapacity AS AvailableSeats,
    'SCHEDULED' AS ShowStatus,
    1 + MOD(sc.ScreenID * 7 + d.day_no * 3 + ss.slot_no * 5, 20) AS MovieID,
    sc.ScreenID
FROM Screen sc
CROSS JOIN Dates d
CROSS JOIN ShowSlots ss
ORDER BY d.day_no, sc.ScreenID, ss.slot_no;

-- =========================================================
-- 8. Show Seat Allocations (All seats initialized AVAILABLE)
-- =========================================================

INSERT INTO ShowSeatAllocates
    (ShowID, SeatID, ScreenID, Status, ReservedByBookingID)
SELECT
    sh.ShowID,
    s.SeatID,
    s.ScreenID,
    'AVAILABLE',
    NULL
FROM `Show` sh
JOIN Seat s
    ON sh.ScreenID = s.ScreenID;

-- =========================================================
-- 9. Sample Bookings, Payments & Pre-Booked Seats
-- Populates User Bookings + Admin Statistics dashboards immediately
-- =========================================================

INSERT INTO Booking
    (UserID, BookingDateTime, BookingStatus, TotalAmount, TotalSeatsCount)
SELECT 1, NOW(), 'CONFIRMED', TicketPrice * 3, 3 FROM `Show` WHERE ShowID = 1
UNION ALL
SELECT 2, NOW(), 'CONFIRMED', TicketPrice * 2, 2 FROM `Show` WHERE ShowID = 2
UNION ALL
SELECT 3, NOW(), 'CONFIRMED', TicketPrice * 4, 4 FROM `Show` WHERE ShowID = 3
UNION ALL
SELECT 1, NOW(), 'FAILED',    TicketPrice * 2, 2 FROM `Show` WHERE ShowID = 4;

INSERT INTO Payment
    (PaymentMethod, TransactionID, PaymentAmount, PaymentDateTime, PaymentStatus, BookingID)
SELECT 'UPI',         'TXN-DEMO-10001', TotalAmount, NOW(), 'SUCCESS', BookingID FROM Booking WHERE BookingID = 1
UNION ALL
SELECT 'CREDIT_CARD', 'TXN-DEMO-10002', TotalAmount, NOW(), 'SUCCESS', BookingID FROM Booking WHERE BookingID = 2
UNION ALL
SELECT 'DEBIT_CARD',  'TXN-DEMO-10003', TotalAmount, NOW(), 'SUCCESS', BookingID FROM Booking WHERE BookingID = 3
UNION ALL
SELECT 'UPI',         'TXN-DEMO-10004', TotalAmount, NOW(), 'FAILED',  BookingID FROM Booking WHERE BookingID = 4;

-- Mark seats BOOKED for the 3 confirmed bookings
UPDATE ShowSeatAllocates ssa
JOIN `Show` sh
    ON sh.ShowID = ssa.ShowID
   AND sh.ScreenID = ssa.ScreenID
SET ssa.Status = 'BOOKED'
WHERE (ssa.ShowID = 1 AND ssa.SeatID IN (15, 16, 17))
   OR (ssa.ShowID = 2 AND ssa.SeatID IN (24, 25))
   OR (ssa.ShowID = 3 AND ssa.SeatID IN (33, 34, 35, 36));

INSERT INTO BookedSeats (BookingID, ShowID, ScreenID, SeatID)
SELECT 1, sh.ShowID, sh.ScreenID, s.SeatID
FROM `Show` sh
JOIN Seat s ON s.ScreenID = sh.ScreenID
WHERE sh.ShowID = 1 AND s.SeatID IN (15, 16, 17)
UNION ALL
SELECT 2, sh.ShowID, sh.ScreenID, s.SeatID
FROM `Show` sh
JOIN Seat s ON s.ScreenID = sh.ScreenID
WHERE sh.ShowID = 2 AND s.SeatID IN (24, 25)
UNION ALL
SELECT 3, sh.ShowID, sh.ScreenID, s.SeatID
FROM `Show` sh
JOIN Seat s ON s.ScreenID = sh.ScreenID
WHERE sh.ShowID = 3 AND s.SeatID IN (33, 34, 35, 36);

-- Keep Show.AvailableSeats strictly synchronized with ShowSeatAllocates
UPDATE `Show` sh
JOIN (
    SELECT ShowID, COUNT(*) AS booked_count
    FROM ShowSeatAllocates
    WHERE Status <> 'AVAILABLE'
    GROUP BY ShowID
) agg ON agg.ShowID = sh.ShowID
SET sh.AvailableSeats = sh.AvailableSeats - agg.booked_count;