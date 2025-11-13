package org.learner.doctorservice.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    public static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,String>> handelValidationException(MethodArgumentNotValidException ex) {
        Map<String,String> map = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach((error)->map.put(error.getField(),error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(map);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String,String>> handleResourceNotFoundException(ResourceNotFoundException ex){
        logger.warn("Resource not found exception {}",ex.getMessage());
        Map<String,String> map = new HashMap<>();
        map.put("message","Resource not found exception");
        return ResponseEntity.badRequest().body(map);
    }

    @ExceptionHandler(DoctorNotFoundException.class)
    public ResponseEntity<Map<String,String>> handleDoctorNotFoundException(DoctorNotFoundException ex){
        logger.warn("Doctor not found exception {}",ex.getMessage());
        Map<String,String> map = new HashMap<>();
        map.put("message","Doctor not found exception");
        return ResponseEntity.badRequest().body(map);
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<Map<String,String>> handleEmailAlreadyExistsException(EmailAlreadyExistsException ex){
        logger.warn("Email already exists exception {}",ex.getMessage());
        Map<String,String> map = new HashMap<>();
        map.put("message","Email already exists exception");
        return ResponseEntity.badRequest().body(map);
    }

}
