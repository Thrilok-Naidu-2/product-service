package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.response.MessageResponse;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.exception.ServerException;
import com.marksandspencer.product.exception.ValidationException;
import com.mongodb.MongoException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(value = { IllegalArgumentException.class, IllegalStateException.class })
	protected ResponseEntity<Object> handleConflict(RuntimeException ex, WebRequest request) {
		String bodyOfResponse = "This should be application specific";
		return handleExceptionInternal(ex, bodyOfResponse,
				new HttpHeaders(), HttpStatus.CONFLICT, request);
	}

	@ExceptionHandler(value = { ValidationException.class })
	protected ResponseEntity<MessageResponse> handleSchemaValidationExceptions(ValidationException ex) {
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(value = { MongoException.class })
	protected ResponseEntity<MessageResponse> handleDatabaseExceptions(MongoException ex) {
		return new ResponseEntity<>(new MessageResponse(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase()), HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@ExceptionHandler(ServerException.class)
	public ResponseEntity<MessageResponse> serverExceptionHandler(final ServerException ex) {
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@ExceptionHandler(NoProductFoundException.class)
	public ResponseEntity<MessageResponse> noProductFoundExceptionHandler(final NoProductFoundException ex) {
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.NOT_FOUND);
	}

}