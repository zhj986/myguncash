package com.myguncash.service;

import com.myguncash.entity.JournalEntry;
import com.myguncash.entity.JournalEntryLine;
import com.myguncash.repository.JournalEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JournalEntryService {
    private final JournalEntryRepository journalEntryRepository;

    public List<JournalEntry> getAllJournalEntries() {
        return journalEntryRepository.findAll();
    }

    public List<JournalEntry> getJournalEntriesByDateRange(LocalDate startDate, LocalDate endDate) {
        return journalEntryRepository.findByEntryDateBetween(startDate, endDate);
    }

    public JournalEntry getJournalEntryById(Long id) {
        return journalEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Journal entry not found"));
    }

    @Transactional
    public JournalEntry createJournalEntry(JournalEntry journalEntry) {
        // 验证借贷平衡
        validateBalance(journalEntry);
        
        // 设置分录行中的journalEntry引用
        if (journalEntry.getLines() != null) {
            for (JournalEntryLine line : journalEntry.getLines()) {
                line.setJournalEntry(journalEntry);
            }
        }
        
        return journalEntryRepository.save(journalEntry);
    }

    @Transactional
    public JournalEntry updateJournalEntry(Long id, JournalEntry journalEntry) {
        JournalEntry existing = getJournalEntryById(id);
        
        if (existing.getStatus() == JournalEntry.EntryStatus.POSTED) {
            throw new RuntimeException("Cannot update posted journal entry");
        }
        
        validateBalance(journalEntry);
        
        existing.setEntryNumber(journalEntry.getEntryNumber());
        existing.setEntryDate(journalEntry.getEntryDate());
        existing.setDescription(journalEntry.getDescription());
        existing.setLines(journalEntry.getLines());
        
        // 更新分录行中的journalEntry引用
        if (existing.getLines() != null) {
            for (JournalEntryLine line : existing.getLines()) {
                line.setJournalEntry(existing);
            }
        }
        
        return journalEntryRepository.save(existing);
    }

    @Transactional
    public JournalEntry postJournalEntry(Long id) {
        JournalEntry entry = getJournalEntryById(id);
        validateBalance(entry);
        entry.setStatus(JournalEntry.EntryStatus.POSTED);
        return journalEntryRepository.save(entry);
    }

    @Transactional
    public void deleteJournalEntry(Long id) {
        JournalEntry entry = getJournalEntryById(id);
        if (entry.getStatus() == JournalEntry.EntryStatus.POSTED) {
            throw new RuntimeException("Cannot delete posted journal entry");
        }
        journalEntryRepository.deleteById(id);
    }

    private void validateBalance(JournalEntry journalEntry) {
        if (journalEntry.getLines() == null || journalEntry.getLines().isEmpty()) {
            throw new RuntimeException("Journal entry must have at least one line");
        }

        BigDecimal totalDebit = journalEntry.getLines().stream()
                .map(JournalEntryLine::getDebitAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCredit = journalEntry.getLines().stream()
                .map(JournalEntryLine::getCreditAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new RuntimeException("Debit and credit amounts must be equal");
        }
    }
}

