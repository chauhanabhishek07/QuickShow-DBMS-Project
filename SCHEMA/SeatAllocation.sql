-- Active: 1786878025380@@127.0.0.1@3306@quickshow
CREATE TABLE ShowSeatAllocates (
    ShowID INT,
    SeatID INT,
    ScreenID INT,
    Status ENUM(
        'AVAILABLE',
        'BOOKED'
    ) NOT NULL DEFAULT 'AVAILABLE',

    PRIMARY KEY (ShowID, ScreenID, SeatID),

    FOREIGN KEY (ShowID) REFERENCES `Show`(ShowID),
    FOREIGN KEY (ScreenID, SeatID) REFERENCES Seat(ScreenID, SeatID)
);


ALTER TABLE ShowSeatAllocates
MODIFY COLUMN Status ENUM(
    'AVAILABLE',
    'RESERVED',
    'BOOKED'
) NOT NULL DEFAULT 'AVAILABLE';


ALTER TABLE ShowSeatAllocates
ADD COLUMN ReservedByBookingID INT NULL;

ALTER TABLE ShowSeatAllocates
ADD CONSTRAINT fk_seat_allocation_reserved_booking
FOREIGN KEY (ReservedByBookingID)
REFERENCES Booking(BookingID)
ON DELETE RESTRICT;