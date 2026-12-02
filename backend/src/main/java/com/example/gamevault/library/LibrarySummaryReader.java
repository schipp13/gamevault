package com.example.gamevault.library;

public interface LibrarySummaryReader {
    Summary summary();
    record Summary(long totalGames, long totalMinutes, long favorites, long playing, long completed, long backlog) {}
}
