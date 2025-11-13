package org.learner.authservice.Controller;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.learner.authservice.Model.RegisterRequest;
import org.learner.authservice.Service.AuthService;
import org.learner.authservice.dto.LoginRequestDTO;
import org.learner.authservice.dto.LoginResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;


@RestController
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService=authService;
    }

    @Operation(summary = "Generate tokens on user login")
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO loginRequestDTO) {

        Optional<String> tokenOptional=authService.authenticate(loginRequestDTO);
        if(tokenOptional.isEmpty()){
            return  ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String token=tokenOptional.get();
        return  ResponseEntity.ok(new LoginResponseDTO(token));
    }

    @Operation(summary = "Validate Tokens")
    @GetMapping("/validates")
    public ResponseEntity<Void> validateToken(@RequestHeader("Authorization") String authHeader){
        if(authHeader==null||!authHeader.startsWith("Bearer ")){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return authService.validateToken(authHeader.substring(7))
                ? ResponseEntity.ok().build()
                :ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @Operation(summary = "Register new user")
    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        String message = authService.register(request);
        return ResponseEntity.ok(message);
    }

}
