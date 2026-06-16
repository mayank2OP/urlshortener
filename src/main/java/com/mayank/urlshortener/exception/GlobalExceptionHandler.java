package com.mayank.urlshortener.exception;

import com.mayank.urlshortener.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;
import com.mayank.urlshortener.exception.EmailAlreadyExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import com.mayank.urlshortener.exception.InvalidCredentialsException;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(UrlNotFoundException.class)
	public ResponseEntity<ErrorResponse>
	
	handleUrlNotFound(
	        UrlNotFoundException ex) {

	    ErrorResponse response =
	            new ErrorResponse(
	                    LocalDateTime.now(),
	                    HttpStatus.NOT_FOUND.value(),
	                    ex.getMessage());

	    return new ResponseEntity<>(
	            response,
	            HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(
	        InvalidCredentialsException.class)
	public ResponseEntity<ErrorResponse>
	handleInvalidCredentials(
	        InvalidCredentialsException ex) {

	    ErrorResponse response =
	            new ErrorResponse(
	                    LocalDateTime.now(),
	                    HttpStatus.UNAUTHORIZED.value(),
	                    ex.getMessage());

	    return new ResponseEntity<>(
	            response,
	            HttpStatus.UNAUTHORIZED);
	}
	@ExceptionHandler(EmailAlreadyExistsException.class)
	public ResponseEntity<ErrorResponse>
	handleEmailAlreadyExists(
	        EmailAlreadyExistsException ex) {

	    ErrorResponse response =
	            new ErrorResponse(
	                    LocalDateTime.now(),
	                    HttpStatus.BAD_REQUEST.value(),
	                    ex.getMessage());

	    return new ResponseEntity<>(
	            response,
	            HttpStatus.BAD_REQUEST);
	}

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse>
    handleUserNotFound(UserNotFoundException ex) {

        ErrorResponse response =
                new ErrorResponse(
                        LocalDateTime.now(),
                        HttpStatus.NOT_FOUND.value(),
                        ex.getMessage());

        return new ResponseEntity<>(
                response,
                HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>>
    handleValidationErrors(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(
                                error.getField(),
                                error.getDefaultMessage()));

        return new ResponseEntity<>(
                errors,
                HttpStatus.BAD_REQUEST);
    }
}