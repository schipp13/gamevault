package com.example.gamevault.statistics;

import com.example.gamevault.library.LibrarySummaryReader;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    private final LibrarySummaryReader reader;
    public StatisticsController(LibrarySummaryReader reader) { this.reader = reader; }

    @GetMapping
    public LibrarySummaryReader.Summary get() { return reader.summary(); }
}
