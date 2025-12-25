package net.engineeringdigest.journalApp.service;

import net.engineeringdigest.journalApp.entity.JournalEntry;
import net.engineeringdigest.journalApp.entity.User;
import net.engineeringdigest.journalApp.exceptions.UserNotFoundException;
import net.engineeringdigest.journalApp.repository.JournalEntryRepository;
import net.engineeringdigest.journalApp.repository.UserRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.xml.ws.http.HTTPException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class JournalEntryService {

    @Autowired
    private JournalEntryRepository journalEntryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    public JournalEntry createJournalEntry(JournalEntry journalEntry, String userName) throws UserNotFoundException {
        journalEntry.setDate(LocalDateTime.now());
        JournalEntry entry = journalEntryRepository.save(journalEntry);
        userService.saveEntry(userName,entry);
        return entry;
    }

    public List<JournalEntry> getAllJournalEntry() {
        return journalEntryRepository.findAll();
    }

    public Optional<JournalEntry> findById(ObjectId id) {
        return journalEntryRepository.findById(id);
    }

//    @Transactional
    public void deleteById (ObjectId journalId, String userName) throws UserNotFoundException {
        User user = userRepository.findByUserName(userName).orElseThrow((UserNotFoundException::new));
        user.getJournalEntries().removeIf(x ->  x != null && x.getId().equals(journalId));
        userRepository.save(user);
        journalEntryRepository.deleteById(journalId);
    }
    
    public JournalEntry updateById(ObjectId id, JournalEntry newEntry) {
        JournalEntry oldEntry = journalEntryRepository.findById(id).orElse(null);

        if (oldEntry != null) {
            oldEntry.setTitle(newEntry.getTitle() != null && !newEntry.getTitle().equals("") ? newEntry.getTitle() : oldEntry.getTitle());
            oldEntry.setContent(newEntry.getContent() != null && !newEntry.getContent().equals("") ? newEntry.getContent() : oldEntry.getContent());
            journalEntryRepository.save(oldEntry);
        }

        return oldEntry;
    }

    public List<JournalEntry> getJournalEntryOfUser(String userName) {
        Optional<User> user = userRepository.findByUserName(userName);

        if(user.isPresent()){
            return user.get().getJournalEntries();
        }

        return  new ArrayList<>();
    }

}
