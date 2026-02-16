CREATE TABLE reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    concert_id BIGINT NOT NULL,
    seat_id BIGINT NOT NULL,
    price INT NOT NULL DEFAULT 0,
    reservation_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    reserved_at DATETIME(6) NOT NULL,
    confirmed_at DATETIME(6),
    cancelled_at DATETIME(6),
    expires_at DATETIME(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
);

CREATE INDEX idx_reservation_user ON reservations(user_id);
CREATE INDEX idx_reservation_concert ON reservations(concert_id);
CREATE INDEX idx_reservation_seat ON reservations(seat_id);
CREATE INDEX idx_reservation_status ON reservations(reservation_status);
CREATE INDEX idx_reservation_expires ON reservations(expires_at);
