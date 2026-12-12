CREATE TABLE IF NOT EXISTS rider (
                                     id   BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     name VARCHAR(100) NOT NULL UNIQUE
    );

CREATE TABLE IF NOT EXISTS ride (
                                    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
                                    title         VARCHAR(150) NOT NULL,
    ride_date     DATE NOT NULL,
    meeting_point VARCHAR(150) NOT NULL,
    difficulty    VARCHAR(20) NOT NULL,
    organizer_id  BIGINT NOT NULL,
    FOREIGN KEY (organizer_id) REFERENCES rider(id)
    );

CREATE TABLE IF NOT EXISTS ride_participant (
                                                ride_id  BIGINT NOT NULL,
                                                rider_id BIGINT NOT NULL,
                                                PRIMARY KEY (ride_id, rider_id),
    FOREIGN KEY (ride_id)  REFERENCES ride(id)  ON DELETE CASCADE,
    FOREIGN KEY (rider_id) REFERENCES rider(id) ON DELETE CASCADE
    );