CREATE TABLE IF NOT EXISTS random_user_generations (
    id VARCHAR(32) PRIMARY KEY,
    seed VARCHAR(255),
    results BIGINT,
    page BIGINT,
    version VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS roles (
    id VARCHAR(32) PRIMARY KEY,
    role VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(32) PRIMARY KEY,
    random_user_generation_id VARCHAR(32),
    gender VARCHAR(10),
    title VARCHAR(255),
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    street_number BIGINT,
    street_name VARCHAR(255),
    city VARCHAR(255),
    state VARCHAR(255),
    country VARCHAR(255),
    postcode VARCHAR(255),
    latitude FLOAT,
    longitude FLOAT,
    timezone_offset VARCHAR(255),
    timezone_description VARCHAR(255),
    email VARCHAR(255),
    uuid VARCHAR(255),
    username VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    salt VARCHAR(255),
    md5 VARCHAR(255),
    sha1 VARCHAR(255),
    sha256 VARCHAR(255),
    dob_date TIMESTAMP,
    dob_age INT,
    registered_date TIMESTAMP,
    registered_age INT,
    phone VARCHAR(255),
    cell VARCHAR(255),
    userid_name VARCHAR(255),
    userid_value VARCHAR(255),
    large VARCHAR(255),
    medium VARCHAR(255),
    thumbnail VARCHAR(255),
    nat VARCHAR(255),
    FOREIGN KEY (random_user_generation_id)
        REFERENCES random_user_generations(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS users_roles (
    user_id VARCHAR(32) NOT NULL,
    role_id VARCHAR(32) NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS tokens (
    id VARCHAR(32) PRIMARY KEY,
    access_token VARCHAR(255) UNIQUE NOT NULL,
    refresh_token VARCHAR(255) UNIQUE NOT NULL,
    is_logged_out BOOLEAN NOT NULL DEFAULT false,
    user_id VARCHAR(32) NOT NULL,
    expiration_date TIMESTAMP NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS outbox (
    id VARCHAR(32) PRIMARY KEY,
    topic VARCHAR(255) NOT NULL,
    payload JSONB,
    create_time TIMESTAMP NOT NULL,
    processed BOOLEAN NOT NULL DEFAULT false,
    processed_at TIMESTAMP
);

INSERT INTO roles (id, role)
VALUES
    ('6ba7b8109dad11d180b400c04fd430c8', 'ADMIN'),
    ('6ba7b8119dad11d180b400c04fd430c8', 'USER');

INSERT INTO users (
    id,
    first_name,
    last_name,
    username,
    password,
    email
)
VALUES (
    '550e8400e29b41d4a716446655440000',
    'Admin',
    'User',
    'admin',
    'admin',
    'admin@example.com'
);

INSERT INTO users_roles (user_id, role_id)
VALUES (
    '550e8400e29b41d4a716446655440000',
    '6ba7b8109dad11d180b400c04fd430c8'
);