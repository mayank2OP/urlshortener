package com.mayank.urlshortener.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.mayank.urlshortener.dto.ErrorResponse;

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
    public ResponseEntity<ErrorResponse>
    handleValidationErrors(
            MethodArgumentNotValidException ex) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .reduce((a, b) -> a + "\n" + b)
                .orElse("Validation failed");

        ErrorResponse response =
                new ErrorResponse(
                        LocalDateTime.now(),
                        HttpStatus.BAD_REQUEST.value(),
                        message
                );

        return new ResponseEntity<>(
                response,
                HttpStatus.BAD_REQUEST
        );
    }
}