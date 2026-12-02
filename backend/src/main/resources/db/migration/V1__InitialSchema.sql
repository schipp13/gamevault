CREATE TABLE dbo.games (
    id BIGINT IDENTITY(1,1) NOT NULL,
    title VARCHAR(120) NOT NULL,
    platform VARCHAR(60) NOT NULL,
    genre VARCHAR(60) NOT NULL,
    description VARCHAR(1500) NULL,
    status VARCHAR(20) NOT NULL,
    favorite BIT NOT NULL,
    progress INT NOT NULL,
    rating INT NULL,
    review VARCHAR(2000) NULL,
    CONSTRAINT PK_games PRIMARY KEY (id)
);

CREATE TABLE dbo.play_sessions (
    id BIGINT IDENTITY(1,1) NOT NULL,
    game_id BIGINT NOT NULL,
    played_on DATE NOT NULL,
    minutes INT NOT NULL,
    CONSTRAINT PK_play_sessions PRIMARY KEY (id),
    CONSTRAINT FK_play_sessions_games FOREIGN KEY (game_id)
        REFERENCES dbo.games (id)
);