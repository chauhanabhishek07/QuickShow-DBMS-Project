-- Active: 1786878025380@@127.0.0.1@3306@quickshow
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


 INSERT INTO Movie
    (Title, Poster, Language, Genre, Duration, ReleaseDate, IMDbRating, Certificate, Director, Description)
VALUES
('Interstellar', 'interstellar.jpg', 'English', 'Sci-Fi', 169, '2014-11-07', 8.7, 'UA_13_PLUS', 'Christopher Nolan', 'A team of explorers travels beyond this galaxy to discover whether mankind has a future among the stars.'),

('Inception', 'inception.jpg', 'English', 'Sci-Fi Thriller', 148, '2010-07-16', 8.8, 'UA_13_PLUS', 'Christopher Nolan', 'A skilled thief enters peoples dreams to steal secrets and is offered a chance to erase his criminal past.'),

('The Dark Knight', 'dark_knight.jpg', 'English', 'Action Crime', 152, '2008-07-18', 9.0, 'UA_16_PLUS', 'Christopher Nolan', 'Batman faces the Joker, a criminal mastermind who creates chaos across Gotham City.'),

('Oppenheimer', 'oppenheimer.jpg', 'English', 'Biography Drama', 180, '2023-07-21', 8.3, 'A', 'Christopher Nolan', 'The story of J Robert Oppenheimer and his role in the development of the atomic bomb.'),

('Dangal', 'dangal.jpg', 'Hindi', 'Sports Drama', 161, '2016-12-23', 8.3, 'U', 'Nitesh Tiwari', 'A former wrestler trains his daughters to become world-class wrestlers.'),

('3 Idiots', '3_idiots.jpg', 'Hindi', 'Comedy Drama', 170, '2009-12-25', 8.4, 'UA_13_PLUS', 'Rajkumar Hirani', 'Three engineering students challenge conventional education and discover the meaning of success and friendship.'),

('Drishyam', 'drishyam.jpg', 'Hindi', 'Mystery Thriller', 163, '2015-07-31', 8.2, 'UA_13_PLUS', 'Nishikant Kamat', 'A common man uses intelligence and careful planning to protect his family after an unexpected incident.'),

('Jawan', 'jawan.jpg', 'Hindi', 'Action Thriller', 169, '2023-09-07', 6.9, 'UA_16_PLUS', 'Atlee', 'A man takes on a mission to fight corruption and deliver justice through a series of daring operations.'),

('Kalki 2898 AD', 'kalki_2898_ad.jpg', 'Telugu', 'Sci-Fi Action', 181, '2024-06-27', 7.0, 'UA_13_PLUS', 'Nag Ashwin', 'In a dystopian future, a group of people embarks on a journey connected to a mysterious child and an ancient prophecy.'),

('RRR', 'rrr.jpg', 'Telugu', 'Action Drama', 187, '2022-03-25', 7.8, 'UA_13_PLUS', 'S S Rajamouli', 'Two revolutionaries form an extraordinary friendship while fighting against colonial rule.'),

('Baahubali 2 The Conclusion', 'baahubali_2.jpg', 'Telugu', 'Action Fantasy', 167, '2017-04-28', 8.2, 'UA_13_PLUS', 'S S Rajamouli', 'A young man discovers his royal heritage and uncovers the truth behind his fathers death.'),

('Vikram', 'vikram.jpg', 'Tamil', 'Action Thriller', 175, '2022-06-03', 8.3, 'A', 'Lokesh Kanagaraj', 'A special investigation team uncovers a dangerous network of criminals and a mysterious vigilante.'),

('Leo', 'leo.jpg', 'Tamil', 'Action Thriller', 164, '2023-10-19', 7.2, 'A', 'Lokesh Kanagaraj', 'A quiet cafe owner is forced to confront his mysterious past when violent criminals target him.'),

('Manjummel Boys', 'manjummel_boys.jpg', 'Malayalam', 'Adventure Thriller', 135, '2024-02-22', 8.2, 'UA_13_PLUS', 'Chidambaram', 'A group of friends from Kerala faces a dangerous rescue mission during their trip to Kodaikanal.'),

('Premalu', 'premalu.jpg', 'Malayalam', 'Romantic Comedy', 156, '2024-02-09', 7.8, 'U', 'Girish A D', 'A young man navigates friendship, love and career uncertainty while living in Hyderabad.'),

('Kantara', 'kantara.jpg', 'Kannada', 'Action Thriller', 148, '2022-09-30', 8.2, 'UA_16_PLUS', 'Rishab Shetty', 'A village faces a conflict involving tradition, land ownership and supernatural forces.'),

('777 Charlie', '777_charlie.jpg', 'Kannada', 'Adventure Drama', 164, '2022-06-10', 8.0, 'U', 'Kiranraj K', 'A lonely factory worker experiences a transformation in life after meeting a dog named Charlie.'),

('Sita Ramam', 'sita_ramam.jpg', 'Telugu', 'Romantic Drama', 163, '2022-08-05', 8.5, 'U', 'Hanu Raghavapudi', 'A military officer receives mysterious letters from a woman and discovers an unforgettable love story.'),

('Chhichhore', 'chhichhore.jpg', 'Hindi', 'Comedy Drama', 143, '2019-09-06', 8.3, 'UA_13_PLUS', 'Nitesh Tiwari', 'A group of former college friends reunites and remembers their experiences of friendship and failure.'),

('Zindagi Na Milegi Dobara', 'znmd.jpg', 'Hindi', 'Adventure Comedy', 155, '2011-07-15', 8.2, 'UA_13_PLUS', 'Zoya Akhtar', 'Three friends embark on a road trip across Spain that changes their perspectives on life.');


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
    UNION ALL SELECT 'Dangal', 'Aamir Khan'
    UNION ALL SELECT 'Dangal', 'Fatima Sana Shaikh'
    UNION ALL SELECT 'Dangal', 'Sanya Malhotra'
    UNION ALL SELECT '3 Idiots', 'Aamir Khan'
    UNION ALL SELECT '3 Idiots', 'R. Madhavan'
    UNION ALL SELECT '3 Idiots', 'Sharman Joshi'
    UNION ALL SELECT 'Drishyam', 'Ajay Devgn'
    UNION ALL SELECT 'Drishyam', 'Tabu'
    UNION ALL SELECT 'Drishyam', 'Shriya Saran'
    UNION ALL SELECT 'Jawan', 'Shah Rukh Khan'
    UNION ALL SELECT 'Jawan', 'Nayanthara'
    UNION ALL SELECT 'Jawan', 'Vijay Sethupathi'
    UNION ALL SELECT 'Kalki 2898 AD', 'Prabhas'
    UNION ALL SELECT 'Kalki 2898 AD', 'Deepika Padukone'
    UNION ALL SELECT 'Kalki 2898 AD', 'Amitabh Bachchan'
    UNION ALL SELECT 'RRR', 'N. T. Rama Rao Jr.'
    UNION ALL SELECT 'RRR', 'Ram Charan'
    UNION ALL SELECT 'RRR', 'Alia Bhatt'
    UNION ALL SELECT 'Baahubali 2 The Conclusion', 'Prabhas'
    UNION ALL SELECT 'Baahubali 2 The Conclusion', 'Rana Daggubati'
    UNION ALL SELECT 'Baahubali 2 The Conclusion', 'Anushka Shetty'
    UNION ALL SELECT 'Vikram', 'Kamal Haasan'
    UNION ALL SELECT 'Vikram', 'Vijay Sethupathi'
    UNION ALL SELECT 'Vikram', 'Fahadh Faasil'
    UNION ALL SELECT 'Leo', 'Vijay'
    UNION ALL SELECT 'Leo', 'Trisha Krishnan'
    UNION ALL SELECT 'Leo', 'Sanjay Dutt'
    UNION ALL SELECT 'Manjummel Boys', 'Soubin Shahir'
    UNION ALL SELECT 'Manjummel Boys', 'Sreenath Bhasi'
    UNION ALL SELECT 'Manjummel Boys', 'Balu Varghese'
    UNION ALL SELECT 'Premalu', 'Naslen'
    UNION ALL SELECT 'Premalu', 'Mamitha Baiju'
    UNION ALL SELECT 'Premalu', 'Sangeeth Prathap'
    UNION ALL SELECT 'Kantara', 'Rishab Shetty'
    UNION ALL SELECT 'Kantara', 'Kishore'
    UNION ALL SELECT 'Kantara', 'Achyuth Kumar'
    UNION ALL SELECT '777 Charlie', 'Rakshit Shetty'
    UNION ALL SELECT '777 Charlie', 'Sangeetha Sringeri'
    UNION ALL SELECT '777 Charlie', 'Raj B. Shetty'
    UNION ALL SELECT 'Sita Ramam', 'Dulquer Salmaan'
    UNION ALL SELECT 'Sita Ramam', 'Mrunal Thakur'
    UNION ALL SELECT 'Sita Ramam', 'Rashmika Mandanna'
    UNION ALL SELECT 'Chhichhore', 'Sushant Singh Rajput'
    UNION ALL SELECT 'Chhichhore', 'Shraddha Kapoor'
    UNION ALL SELECT 'Chhichhore', 'Varun Sharma'
    UNION ALL SELECT 'Zindagi Na Milegi Dobara', 'Hrithik Roshan'
    UNION ALL SELECT 'Zindagi Na Milegi Dobara', 'Farhan Akhtar'
    UNION ALL SELECT 'Zindagi Na Milegi Dobara', 'Abhay Deol'
) x ON x.Title = m.Title;

INSERT INTO Screen
(ScreenName, ScreenType, SeatingCapacity, TheatreID)
VALUES
('Screen 1', 'TWO_D', 150, 25),
('Screen 2', 'THREE_D', 120, 25),
('Screen 3', 'IMAX', 250, 25),

('Screen 1', 'TWO_D', 180, 26),
('Screen 2', 'THREE_D', 140, 26),

('Screen 1', 'TWO_D', 100, 27),
('Screen 2', 'THREE_D', 90, 27),
('Screen 3', 'IMAX_3D', 220, 27),

('Screen 1', 'TWO_D', 160, 28),
('Screen 2', 'THREE_D', 130, 28),
('Screen 3', 'FOUR_DX', 80, 28),

('Screen 1', 'TWO_D', 200, 29),
('Screen 2', 'THREE_D', 150, 29),

('Screen 1', 'TWO_D', 120, 30),
('Screen 2', 'THREE_D', 100, 30),
('Screen 3', 'IMAX', 280, 30),

('Screen 1', 'TWO_D', 170, 31),
('Screen 2', 'THREE_D', 140, 31),

('Screen 1', 'TWO_D', 110, 32),
('Screen 2', 'THREE_D', 95, 32),
('Screen 3', 'FOUR_DX', 75, 32),

('Screen 1', 'TWO_D', 190, 33),
('Screen 2', 'IMAX_3D', 240, 33),

('Screen 1', 'TWO_D', 140, 34),
('Screen 2', 'THREE_D', 115, 34),
('Screen 3', 'IMAX', 260, 34),

('Screen 1', 'TWO_D', 130, 35),
('Screen 2', 'THREE_D', 110, 35),

('Screen 1', 'TWO_D', 180, 36),
('Screen 2', 'THREE_D', 145, 36),
('Screen 3', 'FOUR_DX', 85, 36);


INSERT INTO Seat (ScreenID, SeatID, RowNo, SeatNo)
WITH RECURSIVE SeatNumbers AS (
    SELECT 1 AS n

    UNION ALL

    SELECT n + 1
    FROM SeatNumbers
    WHERE n < (
        SELECT MAX(SeatingCapacity)
        FROM Screen
        WHERE ScreenID BETWEEN 1 AND 30
    )
)
SELECT
    s.ScreenID,
    sn.n AS SeatID,
    CHAR(65 + FLOOR((sn.n - 1) / 10)) AS RowNo,
    MOD(sn.n - 1, 10) + 1 AS SeatNo
FROM Screen s
JOIN SeatNumbers sn
    ON sn.n <= s.SeatingCapacity
WHERE s.ScreenID BETWEEN 1 AND 30
ORDER BY s.ScreenID, sn.n;


INSERT INTO `Show`
(
    ShowDate,
    ShowTime,
    TicketPrice,
    AvailableSeats,
    ShowStatus,
    MovieID,
    ScreenID
)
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
    UNION ALL
    SELECT 2, '14:00:00'
    UNION ALL
    SELECT 3, '18:00:00'
    UNION ALL
    SELECT 4, '21:30:00'
)
SELECT
    DATE_ADD(CURDATE(), INTERVAL d.day_no DAY),

    ss.show_time,

    CASE ss.slot_no
        WHEN 1 THEN 150
        WHEN 2 THEN 200
        WHEN 3 THEN 250
        WHEN 4 THEN 300
    END,

    sc.SeatingCapacity,

    'SCHEDULED',

    1 + MOD(
        sc.ScreenID * 7 + d.day_no * 3 + ss.slot_no * 5,
        20
    ),

    sc.ScreenID

FROM Screen sc
CROSS JOIN Dates d
CROSS JOIN ShowSlots ss

WHERE sc.ScreenID BETWEEN 1 AND 30

ORDER BY d.day_no, sc.ScreenID, ss.slot_no;



INSERT INTO ShowSeatAllocates
(
    ShowID,
    SeatID,
    ScreenID,
    Status,
    ReservedByBookingID
)
SELECT
    sh.ShowID,
    s.SeatID,
    s.ScreenID,
    'AVAILABLE',
    NULL
FROM `Show` sh
JOIN Seat s
    ON sh.ScreenID = s.ScreenID
WHERE sh.ScreenID BETWEEN 1 AND 31;


UPDATE Movie
SET ReleaseDate = DATE_ADD(
    '2026-12-01',
    INTERVAL FLOOR(RAND() * 10) DAY
)
WHERE MovieID BETWEEN 1 AND 20;
