package net.engineeringdigest.journalApp.service;

import net.engineeringdigest.journalApp.entity.JournalEntry;
import net.engineeringdigest.journalApp.entity.User;
import net.engineeringdigest.journalApp.exceptions.UserNotFoundException;
import net.engineeringdigest.journalApp.repository.UserRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User createUser(User user) {
        user.setDateCreated(LocalDateTime.now());
        return userRepository.save(user);
    }

    public List<User> getAllUserEntry() {
        return userRepository.findAll();
    }

    public Optional<User> findById(ObjectId id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByUserName(String username) {
        return userRepository.findByUserName(username);
    }

    public void deleteById (ObjectId id) {
        userRepository.deleteById(id);
    }

    public User updateById(ObjectId id, User newUser) {
        User oldUser = userRepository.findById(id).orElse(null);

        if (oldUser != null) {
            oldUser.setUserName(!newUser.getUserName().isEmpty() ? newUser.getUserName() : oldUser.getUserName());
            oldUser.setPassword(!newUser.getPassword().isEmpty() ? newUser.getPassword() : oldUser.getPassword());
            userRepository.save(oldUser);
        }
        return oldUser;
    }

    public void saveEntry(String userName, JournalEntry journalEntry) throws UserNotFoundException {
        User user = userRepository
                .findByUserName(userName)
                .orElseThrow(UserNotFoundException::new);

        if(user.getJournalEntries() == null) {
            List<JournalEntry> entries = new ArrayList<>();
            entries.add(journalEntry);
            user.setJournalEntries(entries);
        } else {
            user.getJournalEntries().add(journalEntry);
        }

        userRepository.save(user);
    }

}
