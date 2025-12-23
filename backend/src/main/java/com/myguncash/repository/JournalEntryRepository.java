package com.myguncash.repository;

import com.myguncash.entity.JournalEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long> {
    List<JournalEntry> findByEntryDateBetween(LocalDate startDate, LocalDate endDate);
    JournalEntry findByEntryNumber(String entryNumber);
}

