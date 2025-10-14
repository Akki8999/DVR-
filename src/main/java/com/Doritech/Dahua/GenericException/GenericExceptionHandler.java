package com.Doritech.Dahua.GenericException;

import com.Doritech.Dahua.Dto.ApiMessage;
import com.Doritech.Dahua.Dto.ResponseDTO;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.*;

@RestControllerAdvice
public class GenericExceptionHandler extends ResponseEntityExceptionHandler {


    @ExceptionHandler(GenericException.class)
    public ResponseEntity<Object> handleGenericException(GenericException genericException, WebRequest request) {

        System.err.println(genericException.getMessage()    );
        ResponseDTO<Object> dto = new ResponseDTO<>(null,
                List.of(new ApiMessage(genericException.getMessage())), false);

        return new ResponseEntity<>(dto, HttpStatus.INTERNAL_SERVER_ERROR);
    }






    @Override
    @Nullable
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .toList();
        ResponseDTO<Object> dto = new ResponseDTO<Object>(null, List.of(new ApiMessage("Err")), false);
        return new ResponseEntity<Object>(dto, status);
    }



}