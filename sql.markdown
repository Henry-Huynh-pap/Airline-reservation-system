
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS passengers;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS flights;
DROP TYPE  IF EXISTS ticket_class_type;
DROP TYPE  IF EXISTS booking_status_type;
DROP TYPE  IF EXISTS user_role_type;

-- PHẦN 2. KIỂU ENUM (PostgreSQL phải tạo kiểu riêng trước khi dùng trong bảng)

CREATE TYPE ticket_class_type   AS ENUM ('ECONOMY', 'BUSINESS');
CREATE TYPE booking_status_type AS ENUM ('CONFIRMED', 'CANCELLED');
CREATE TYPE user_role_type      AS ENUM ('ADMIN', 'CUSTOMER');

-- PHẦN 3. BẢNG users (TÀI KHOẢN ĐĂNG NHẬP)

CREATE TABLE users (
user_id       INT            GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
email         VARCHAR(100)   NOT NULL UNIQUE,
password_hash VARCHAR(255)   NOT NULL,
role          user_role_type NOT NULL DEFAULT 'CUSTOMER'
);

-- PHẦN 4. BẢNG flights (CHUYẾN BAY)

CREATE TABLE flights (
flight_id       INT           GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
flight_code     VARCHAR(10)   NOT NULL UNIQUE,
origin          VARCHAR(50)   NOT NULL,
destination     VARCHAR(50)   NOT NULL,
departure_time  TIMESTAMP     NOT NULL,
arrival_time    TIMESTAMP     NOT NULL,
total_seats     INT           NOT NULL,
available_seats INT           NOT NULL,
base_price      DECIMAL(12,2) NOT NULL,
CONSTRAINT chk_flight_route CHECK (origin <> destination),
CONSTRAINT chk_flight_time  CHECK (arrival_time > departure_time),
CONSTRAINT chk_flight_seats CHECK (total_seats > 0
AND available_seats BETWEEN 0 AND total_seats),
CONSTRAINT chk_flight_price CHECK (base_price >= 0)
);

-- PHẦN 5. BẢNG passengers (HÀNH KHÁCH) - mỗi hành khách thuộc về 1 tài khoản users
-- Đã bỏ cột email (dùng users.email). user_id vừa là khóa ngoại vừa UNIQUE => quan hệ 1-1.

CREATE TABLE passengers (
passenger_id INT          GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
user_id      INT          NOT NULL UNIQUE,
full_name    VARCHAR(100) NOT NULL,
id_number    VARCHAR(20)  NOT NULL UNIQUE,
phone        VARCHAR(15),

    CONSTRAINT fk_passenger_user
        FOREIGN KEY (user_id) REFERENCES users (user_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- PHẦN 6. BẢNG bookings (VÉ ĐÃ ĐẶT) - BẢNG TRUNG GIAN

CREATE TABLE bookings (
booking_id   INT                 GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
flight_id    INT                 NOT NULL,
passenger_id INT                 NOT NULL,
seat_number  VARCHAR(5)          NOT NULL,
ticket_class ticket_class_type   NOT NULL DEFAULT 'ECONOMY',
price        DECIMAL(12,2)       NOT NULL,
booking_time TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
status       booking_status_type NOT NULL DEFAULT 'CONFIRMED',

    CONSTRAINT fk_booking_flight
        FOREIGN KEY (flight_id) REFERENCES flights (flight_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,

    CONSTRAINT fk_booking_passenger
        FOREIGN KEY (passenger_id) REFERENCES passengers (passenger_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,

    CONSTRAINT chk_booking_price CHECK (price >= 0)
);

-- Mỗi ghế chỉ có 1 vé CONFIRMED. Vé CANCELLED không chiếm ghế nữa.
-- (CREATE UNIQUE INDEX phải nằm NGOÀI câu CREATE TABLE)
CREATE UNIQUE INDEX uq_flight_seat_confirmed
ON bookings (flight_id, seat_number)
WHERE status = 'CONFIRMED';

-- PHẦN 7. INSERT - THÊM DỮ LIỆU MẪU

-- 7.1 Thêm tài khoản: 1 admin và 2 customer
-- password_hash đang là chữ tạm, CHƯA đăng nhập được.
-- Khi viết xong phần băm mật khẩu bên Java, hãy UPDATE lại bằng hash thật
-- (hoặc xóa các dòng này và đăng ký tài khoản mới từ chương trình).
INSERT INTO users (email, password_hash, role)
VALUES
('admin@example.com',        'CHUA_CO_HASH', 'ADMIN'),
('an.nguyen@example.com',    'CHUA_CO_HASH', 'CUSTOMER'),
('binh.tran@example.com',    'CHUA_CO_HASH', 'CUSTOMER');

-- 7.2 Thêm 3 chuyến bay (lúc đầu ghế trống = tổng ghế, sẽ trừ ở bước 7.4)
INSERT INTO flights
(flight_code, origin, destination, departure_time, arrival_time,
total_seats, available_seats, base_price)
VALUES
('VN123', 'Da Nang', 'Hanoi',            '2026-12-01 08:00:00', '2026-12-01 09:25:00', 180, 180, 1500000),
('VJ456', 'Da Nang', 'Ho Chi Minh City', '2026-12-02 14:30:00', '2026-12-02 16:00:00', 160, 160, 1200000),
('QH789', 'Hanoi',   'Da Nang',          '2026-12-03 19:00:00', '2026-12-03 20:20:00', 170, 170, 1350000);

-- 7.3 Thêm 2 hành khách, gắn với tài khoản customer bằng email (không phụ thuộc số id)
INSERT INTO passengers (user_id, full_name, id_number, phone)
SELECT u.user_id, 'Nguyen Van An', '048200012345', '0905123456'
FROM users u
WHERE u.email = 'an.nguyen@example.com';

INSERT INTO passengers (user_id, full_name, id_number, phone)
SELECT u.user_id, 'Tran Thi Binh', '048200067890', '0935654321'
FROM users u
WHERE u.email = 'binh.tran@example.com';

-- 7.4 Thêm 1 vé: hành khách An (CCCD 048200012345) đặt ghế 12A chuyến VN123
-- Đặt vé và trừ ghế trống trong cùng 1 transaction để số liệu luôn khớp nhau.
BEGIN;

INSERT INTO bookings (flight_id, passenger_id, seat_number, ticket_class, price)
SELECT f.flight_id, p.passenger_id, '12A', 'ECONOMY', 1500000
FROM flights f
JOIN passengers p ON p.id_number = '048200012345'
WHERE f.flight_code = 'VN123';

UPDATE flights
SET available_seats = available_seats - 1
WHERE flight_code = 'VN123' AND available_seats > 0;

COMMIT;

-- PHẦN 8. SELECT VÀ JOIN - TRUY VẤN DỮ LIỆU

-- 8.1 Tìm chuyến bay còn chỗ
SELECT flight_code, origin, destination, departure_time, available_seats, base_price
FROM flights
WHERE origin = 'Da Nang'
AND destination = 'Hanoi'
AND departure_time >= '2026-12-01'
AND departure_time <  '2026-12-02'
AND available_seats > 0;

-- 8.2 Danh sách vé đã đặt (ghép 3 bảng bằng JOIN)
SELECT b.booking_id, p.full_name, f.flight_code, f.origin, f.destination,
b.seat_number, b.ticket_class, b.price, b.status
FROM bookings b
JOIN passengers p ON b.passenger_id = p.passenger_id
JOIN flights    f ON b.flight_id    = f.flight_id
ORDER BY b.booking_time DESC;

-- 8.3 Hành khách và email đăng nhập của họ (ghép passengers với users)
SELECT p.passenger_id, p.full_name, u.email, u.role
FROM passengers p
JOIN users u ON p.user_id = u.user_id;

SELECT * FROM users;
SELECT * FROM passengers;
SELECT * FROM flights;
SELECT * FROM bookings;

-- PHẦN 9. TRANSACTION - ĐẶT VÉ AN TOÀN (đang để dạng ghi chú, muốn thử thì bỏ "-- ")
-- Hành khách Binh đặt ghế 5C hạng BUSINESS chuyến VJ456.
-- BEGIN;
-- INSERT INTO bookings (flight_id, passenger_id, seat_number, ticket_class, price)
-- SELECT f.flight_id, p.passenger_id, '5C', 'BUSINESS', 1800000
-- FROM flights f
-- JOIN passengers p ON p.id_number = '048200067890'
-- WHERE f.flight_code = 'VJ456';
-- UPDATE flights SET available_seats = available_seats - 1
--     WHERE flight_code = 'VJ456' AND available_seats > 0;
-- COMMIT;