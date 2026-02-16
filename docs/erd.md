# ERD (Entity Relationship Diagram)

## auth_db

```mermaid
erDiagram
    users {
        BIGINT id PK
        VARCHAR email UK
        VARCHAR password
        VARCHAR name
        VARCHAR role
        DATETIME created_at
        DATETIME updated_at
    }

    social_accounts {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR provider
        VARCHAR provider_id
        DATETIME created_at
    }

    users ||--o{ social_accounts : has
```

## concert_db

```mermaid
erDiagram
    buildings {
        BIGINT id PK
        VARCHAR name
        VARCHAR address
        DATETIME created_at
    }

    hall_templates {
        BIGINT id PK
        BIGINT building_id FK
        VARCHAR hall_name
        INT total_seats
        INT total_rows
        DATETIME created_at
        DATETIME updated_at
    }

    hall_seat_positions {
        BIGINT id PK
        BIGINT hall_template_id FK
        INT row_num
        INT seat_num
        DOUBLE x_coord
        DOUBLE y_coord
    }

    concerts {
        BIGINT id PK
        BIGINT hall_template_id FK
        VARCHAR title
        VARCHAR artist
        TEXT description
        VARCHAR poster_url
        DATETIME start_date
        DATETIME end_date
        DATETIME booking_start_at
        DATETIME booking_end_at
        VARCHAR concert_status
        VARCHAR genre
        BIGINT view_count
        INT min_price
        INT max_price
        DATETIME created_at
        DATETIME updated_at
    }

    concert_sections {
        BIGINT id PK
        BIGINT concert_id FK
        VARCHAR section_label
        INT row_start
        INT row_end
        INT price
        VARCHAR color
    }

    concert_seats {
        BIGINT id PK
        BIGINT concert_id FK
        BIGINT hall_seat_position_id FK
        VARCHAR section_label
        VARCHAR seat_status
    }

    buildings ||--o{ hall_templates : contains
    hall_templates ||--o{ hall_seat_positions : has
    hall_templates ||--o{ concerts : hosts
    concerts ||--o{ concert_sections : has
    concerts ||--o{ concert_seats : has
    hall_seat_positions ||--o{ concert_seats : maps
```

## booking_db

```mermaid
erDiagram
    reservations {
        BIGINT id PK
        BIGINT user_id
        BIGINT concert_id
        BIGINT seat_id
        INT price
        VARCHAR reservation_status
        DATETIME reserved_at
        DATETIME confirmed_at
        DATETIME cancelled_at
        DATETIME expires_at
        DATETIME created_at
        DATETIME updated_at
    }
```

## payment_db

```mermaid
erDiagram
    payments {
        BIGINT id PK
        BIGINT reservation_id
        VARCHAR order_id UK
        DECIMAL amount
        VARCHAR payment_method
        VARCHAR payment_status
        VARCHAR pg_transaction_id
        VARCHAR pg_response_code
        DATETIME initiated_at
        DATETIME confirmed_at
        DATETIME refunded_at
        DATETIME created_at
        DATETIME updated_at
    }

    payment_logs {
        BIGINT id PK
        BIGINT payment_id FK
        VARCHAR action
        VARCHAR status
        TEXT message
        DATETIME created_at
    }

    payments ||--o{ payment_logs : has
```
