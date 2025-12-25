package net.engineeringdigest.journalApp.controller;

import net.engineeringdigest.journalApp.entity.JournalEntry;
import net.engineeringdigest.journalApp.service.JournalEntryService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;


@RestController
@RequestMapping("/entry")
public class JournalEntryController {

    @Autowired
    private JournalEntryService journalEntryService;

    @GetMapping("/all")
    public List<JournalEntry> getAll() {
        return journalEntryService.getAllJournalEntry();
    }

    @PostMapping("/{userName}")
    public ResponseEntity<?> createJournal(@RequestBody JournalEntry entry, @PathVariable String userName) {
        return new ResponseEntity<>(journalEntryService.createJournalEntry(entry, userName),HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JournalEntry> getJournalEntryById(@PathVariable ObjectId id) {
        Optional<JournalEntry> entry = journalEntryService.findById(id);
        return entry
                .map(respEntry -> new ResponseEntity<>(respEntry, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(null, HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{userName}/{id}")
    public ResponseEntity<?> deleteJournalEntryById(@PathVariable ObjectId id, @PathVariable String userName) {
       journalEntryService.deleteById(id,userName);
       return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/{id}")
    public ResponseEntity<JournalEntry> updateEntry(@PathVariable ObjectId id, @RequestBody JournalEntry entry){
       JournalEntry updatedEntry = journalEntryService.updateById(id,entry);
       return new ResponseEntity<>(updatedEntry,HttpStatus.OK);
    }

    @GetMapping("/{userName}")
    public ResponseEntity<List<JournalEntry>> getAllUerEntryOfUser(@PathVariable String userName) {
        List<JournalEntry> journalEntries= journalEntryService.getJournalEntryOfUser(userName);
        return new ResponseEntity<List<JournalEntry>>(journalEntries,HttpStatus.OK);
    }
}
