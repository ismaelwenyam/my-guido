package it.turin.myguido.exception;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import it.turin.myguido.payload.response.ApiResponseCustom;
import it.turin.myguido.payload.response.ResponseEntityHandler;

@ControllerAdvice
public class ApiExceptionValidationHandler {

	@ExceptionHandler({ ConstraintViolationException.class })
	public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException ex) {
		
		ApiFieldError apiFieldError = new ApiFieldError(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST, ex.getLocalizedMessage());
		//e.getLocalizedMessage-> Serve a stampare un messaggio nella lingua del paese.
		return new ResponseEntity<Object>(apiFieldError, apiFieldError.getStatus());
	}
	
	@ExceptionHandler({Exception.class })
	public ResponseEntity<Object> handleGenericException (Exception ex) {
		ApiFieldError apiFieldError = new ApiFieldError(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST, ex.getLocalizedMessage());
		//e.getLocalizedMessage-> Serve a stampare un messaggio nella lingua del paese.
		return new ResponseEntity<Object>(apiFieldError, apiFieldError.getStatus());
	}
	
	//MissingServletRequestParameterException
	@ExceptionHandler({MissingServletRequestParameterException.class})
	public ResponseEntity<Object> handleMissingServletRequestParameterException(MissingServletRequestParameterException ms){
		ApiFieldError apiFieldError = new ApiFieldError(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST, ms.getLocalizedMessage());
		return new ResponseEntity<Object>(apiFieldError, apiFieldError.getStatus());
	}
	
	@ExceptionHandler({MethodArgumentNotValidException.class})
	public ResponseEntity<Object> handleNotValidException(MethodArgumentNotValidException manve){
		BindingResult bindingResults = manve.getBindingResult();
		List<String> errors = bindingResults.getFieldErrors().stream().map(e ->{
			return e.getField()+" "+e.getDefaultMessage();
		}).collect(Collectors.toList());
		ApiFieldError apiFieldError = new ApiFieldError(HttpStatus.BAD_REQUEST.value(),HttpStatus.BAD_REQUEST,errors.toString());
		return new ResponseEntity<Object>(apiFieldError,apiFieldError.getStatus());
	}
	
	@ExceptionHandler({SQLException.class})
	public ResponseEntity<Object> handleConstraintViolation(String ex){
		ApiFieldError apiFieldError = new ApiFieldError(HttpStatus.BAD_REQUEST.value(),HttpStatus.BAD_REQUEST , ex);
				return new ResponseEntity<Object>(apiFieldError,apiFieldError.getStatus());
	}
	
	@ExceptionHandler({SQLIntegrityConstraintViolationException.class})
	public ResponseEntity<ApiResponseCustom> handleSQLIntegrityConstraintViolationException(SQLIntegrityConstraintViolationException ex, HttpServletRequest request) {
		
		ResponseEntityHandler response;
		String msg = "SQL Error: "+ex.getErrorCode()+" - SQLState : "+ex.getSQLState()+" - "+ex.getMessage();
		response = new ResponseEntityHandler(msg, request, HttpStatus.BAD_REQUEST);
		return response.getResponseEntity();
		
	}

}
