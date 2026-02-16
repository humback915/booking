CREATE TABLE buildings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(300) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
);

CREATE TABLE hall_templates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    building_id BIGINT NOT NULL,
    hall_name VARCHAR(50) NOT NULL,
    total_seats INT NOT NULL,
    total_rows INT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_hall_building UNIQUE (building_id, hall_name),
    CONSTRAINT fk_hall_building FOREIGN KEY (building_id) REFERENCES buildings(id)
);

CREATE TABLE hall_seat_positions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hall_template_id BIGINT NOT NULL,
    row_num INT NOT NULL,
    seat_num INT NOT NULL,
    x_coord DOUBLE,
    y_coord DOUBLE,
    CONSTRAINT uk_seat_position UNIQUE (hall_template_id, row_num, seat_num),
    CONSTRAINT fk_seat_hall FOREIGN KEY (hall_template_id) REFERENCES hall_templates(id)
);

CREATE TABLE concerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hall_template_id BIGINT NOT NULL,
    title VARCHAR(300) NOT NULL,
    artist VARCHAR(200),
    description TEXT,
    poster_url VARCHAR(500),
    start_date DATETIME(6) NOT NULL,
    end_date DATETIME(6) NOT NULL,
    booking_start_at DATETIME(6) NOT NULL,
    booking_end_at DATETIME(6) NOT NULL,
    concert_status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    genre VARCHAR(30) NOT NULL,
    view_count BIGINT NOT NULL DEFAULT 0,
    min_price INT,
    max_price INT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_concert_hall FOREIGN KEY (hall_template_id) REFERENCES hall_templates(id)
);

CREATE TABLE concert_sections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    concert_id BIGINT NOT NULL,
    section_label VARCHAR(20) NOT NULL,
    row_start INT NOT NULL,
    row_end INT NOT NULL,
    price INT NOT NULL DEFAULT 0,
    color VARCHAR(7) NOT NULL DEFAULT '#808080',
    CONSTRAINT fk_section_concert FOREIGN KEY (concert_id) REFERENCES concerts(id)
);

CREATE TABLE concert_seats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    concert_id BIGINT NOT NULL,
    hall_seat_position_id BIGINT NOT NULL,
    section_label VARCHAR(20) NOT NULL,
    seat_status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    CONSTRAINT uk_concert_seat UNIQUE (concert_id, hall_seat_position_id),
    CONSTRAINT fk_cseat_concert FOREIGN KEY (concert_id) REFERENCES concerts(id),
    CONSTRAINT fk_cseat_position FOREIGN KEY (hall_seat_position_id) REFERENCES hall_seat_positions(id)
);

CREATE INDEX idx_concert_status ON concerts(concert_status);
CREATE INDEX idx_concert_genre ON concerts(genre);
CREATE INDEX idx_concert_booking_start ON concerts(booking_start_at);
CREATE INDEX idx_cseat_concert ON concert_seats(concert_id);
CREATE INDEX idx_cseat_status ON concert_seats(seat_status);
