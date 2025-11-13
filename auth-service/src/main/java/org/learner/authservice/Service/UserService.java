package org.learner.authservice.Service;

import org.learner.authservice.Model.User;
import org.learner.authservice.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> findByEmail(String email) {

        return userRepository.findByEmail(email);

    }

    public void saveUser(User user) {
        userRepository.save(user);
    }
}
