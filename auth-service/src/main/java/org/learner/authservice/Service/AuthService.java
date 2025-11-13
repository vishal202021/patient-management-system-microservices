package org.learner.authservice.Service;

import io.jsonwebtoken.JwtException;
import jakarta.validation.Valid;
import org.learner.authservice.Model.RegisterRequest;
import org.learner.authservice.Model.User;
import org.learner.authservice.dto.LoginRequestDTO;
import org.learner.authservice.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {


    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    @Autowired
    public AuthService(UserService userService, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public Optional<String> authenticate(LoginRequestDTO loginRequestDTO) {
        Optional<String> token=userService.findByEmail(loginRequestDTO.getEmail())
                .filter(user->passwordEncoder.matches(loginRequestDTO.getPassword(),user.getPassword()))
                .map(user->jwtUtil.generateToken(user.getEmail(),user.getRole(),user.getId()));

        return token;

    }

    public boolean validateToken(String token) {
        try{
            jwtUtil.validateTokens(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }


    public String register(@Valid RegisterRequest request) {
        if(userService.findByEmail(request.getEmail()).isPresent()){
            throw new RuntimeException("Email already exists");
        }
        User user=new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole().toUpperCase());

        userService.saveUser(user);

        return "User Register Successfully";
    }
}
