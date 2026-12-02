CREATE INDEX IX_play_sessions_game_date
    ON dbo.play_sessions (game_id, played_on DESC, id DESC);