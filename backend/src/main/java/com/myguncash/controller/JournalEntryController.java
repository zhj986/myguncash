package com.myguncash.controller;

import com.myguncash.entity.JournalEntry;
import com.myguncash.service.JournalEntryService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/journal-entries")
@RequiredArgsConstructor
public class JournalEntryController {
    private final JournalEntryService journalEntryService;

    @GetMapping
    public ResponseEntity<List<JournalEntry>> getAllJournalEntries() {
        return ResponseEntity.ok(journalEntryService.getAllJournalEntries());
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<JournalEntry>> getJournalEntriesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(journalEntryService.getJournalEntriesByDateRange(startDate, endDate));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JournalEntry> getJournalEntryById(@PathVariable Long id) {
        return ResponseEntity.ok(journalEntryService.getJournalEntryById(id));
    }

    @PostMapping
    public ResponseEntity<JournalEntry> createJournalEntry(@RequestBody JournalEntry journalEntry) {
        return ResponseEntity.ok(journalEntryService.createJournalEntry(journalEntry));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JournalEntry> updateJournalEntry(@PathVariable Long id, @RequestBody JournalEntry journalEntry) {
        return ResponseEntity.ok(journalEntryService.updateJournalEntry(id, journalEntry));
    }

    @PostMapping("/{id}/post")
    public ResponseEntity<JournalEntry> postJournalEntry(@PathVariable Long id) {
        return ResponseEntity.ok(journalEntryService.postJournalEntry(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJournalEntry(@PathVariable Long id) {
        journalEntryService.deleteJournalEntry(id);
        return ResponseEntity.ok().build();
    }
}

