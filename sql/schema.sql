-- MemeVerse database schema (MySQL 8+)
CREATE DATABASE IF NOT EXISTS memeverse CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE memeverse;

CREATE TABLE users (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    email           VARCHAR(120) NOT NULL UNIQUE,
    password_hash   VARCHAR(72)  NOT NULL,
    campus_domain   VARCHAR(80)  NOT NULL COMMENT 'Extracted from .edu email, e.g. stanford.edu',
    display_name    VARCHAR(80)  NOT NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE friendships (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    requester_id    INT NOT NULL,
    addressee_id    INT NOT NULL,
    status          ENUM('PENDING', 'ACCEPTED', 'DECLINED') NOT NULL DEFAULT 'PENDING',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_friend_pair (requester_id, addressee_id),
    FOREIGN KEY (requester_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (addressee_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE meme_templates (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    uploader_id     INT NOT NULL,
    title           VARCHAR(120) NOT NULL,
    filename        VARCHAR(255) NOT NULL,
    tags            VARCHAR(255) DEFAULT '',
    use_count       INT DEFAULT 0,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (uploader_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE memes (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NOT NULL,
    template_id     INT NOT NULL,
    image_filename  VARCHAR(255) NOT NULL COMMENT 'Rendered meme image',
    top_text        VARCHAR(200) DEFAULT '',
    bottom_text     VARCHAR(200) DEFAULT '',
    caption         VARCHAR(500) DEFAULT '',
    parent_meme_id  INT NULL COMMENT 'Remix chain: meme this was inspired by',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (template_id) REFERENCES meme_templates(id) ON DELETE CASCADE,
    FOREIGN KEY (parent_meme_id) REFERENCES memes(id) ON DELETE SET NULL
);

CREATE TABLE reactions (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    meme_id         INT NOT NULL,
    user_id         INT NOT NULL,
    reaction_type   ENUM('FIRE', 'SKULL', 'LAUGH', 'CAP') NOT NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_meme (meme_id, user_id),
    FOREIGN KEY (meme_id) REFERENCES memes(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE comments (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    meme_id         INT NOT NULL,
    user_id         INT NOT NULL,
    body            VARCHAR(500) NOT NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (meme_id) REFERENCES memes(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Standout feature: weekly Campus Meme Battles (themed contests per .edu domain)
CREATE TABLE campus_battles (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(120) NOT NULL,
    theme           VARCHAR(255) NOT NULL,
    campus_domain   VARCHAR(80)  NOT NULL,
    created_by      INT NOT NULL,
    starts_at       DATETIME NOT NULL,
    ends_at         DATETIME NOT NULL,
    status          ENUM('UPCOMING', 'ACTIVE', 'ENDED') NOT NULL DEFAULT 'UPCOMING',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE battle_entries (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    battle_id       INT NOT NULL,
    meme_id         INT NOT NULL,
    user_id         INT NOT NULL,
    vote_count      INT DEFAULT 0,
    entered_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_battle_meme (battle_id, meme_id),
    UNIQUE KEY uk_battle_user (battle_id, user_id),
    FOREIGN KEY (battle_id) REFERENCES campus_battles(id) ON DELETE CASCADE,
    FOREIGN KEY (meme_id) REFERENCES memes(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE battle_votes (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    battle_id       INT NOT NULL,
    entry_id        INT NOT NULL,
    voter_id        INT NOT NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_voter_entry (battle_id, voter_id),
    FOREIGN KEY (battle_id) REFERENCES campus_battles(id) ON DELETE CASCADE,
    FOREIGN KEY (entry_id) REFERENCES battle_entries(id) ON DELETE CASCADE,
    FOREIGN KEY (voter_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_memes_user ON memes(user_id);
CREATE INDEX idx_memes_created ON memes(created_at DESC);
CREATE INDEX idx_users_campus ON users(campus_domain);
CREATE INDEX idx_battles_campus ON campus_battles(campus_domain, status);
