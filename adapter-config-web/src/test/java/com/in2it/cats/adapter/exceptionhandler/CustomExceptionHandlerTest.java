package com.in2it.cats.adapter.exceptionhandler;

import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;

import java.io.IOException;
import java.util.Locale;

import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

import static org.junit.jupiter.api.Assertions.*;



import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

class CustomExceptionHandlerTest {

    private CustomExceptionHandler handler;
    private MessageSource messageSource;
    private Locale locale = Locale.ENGLISH;

    @BeforeEach
    void setup() {
        messageSource = mock(MessageSource.class);
        handler = new CustomExceptionHandler(messageSource);
    }

    /*-----------------------------------------------
     * ELASTIC CUSTOM EXCEPTION
     *-----------------------------------------------*/
    @Test
    void handleElasticCustomException_withIndexNotFound() {
        ElasticCustomException e = mock(ElasticCustomException.class);
        when(e.getErrorMsg()).thenReturn("key");
        when(e.getErrorCode()).thenReturn("500");
        when(e.getArgs()).thenReturn(new Object[]{});
        when(e.getCause()).thenReturn(new org.elasticsearch.index.IndexNotFoundException("index"));

        when(messageSource.getMessage(anyString(), any(), any(Locale.class))).thenReturn("msg");

        ResponseEntity<ResponseDTO> response = handler.handleElasticCustomException(e, locale);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("msg", response.getBody().getErrorInfo().getErrorMsg());
    }

    @Test
    void handleElasticCustomException_withIOException() {
        ElasticCustomException e = mock(ElasticCustomException.class);
        when(e.getErrorMsg()).thenReturn("key");
        when(e.getErrorCode()).thenReturn("500");
        when(e.getArgs()).thenReturn(new Object[]{});
        when(e.getCause()).thenReturn(new IOException());

        when(messageSource.getMessage(anyString(), any(), any(Locale.class))).thenReturn("msg");

        ResponseEntity<ResponseDTO> response = handler.handleElasticCustomException(e, locale);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void handleElasticCustomException_withNullCause() {
        ElasticCustomException e = mock(ElasticCustomException.class);
        when(e.getErrorMsg()).thenReturn("key");
        when(e.getErrorCode()).thenReturn("500");
        when(e.getArgs()).thenReturn(new Object[]{});
        when(e.getCause()).thenReturn(null);

        when(messageSource.getMessage(anyString(), any(), any(Locale.class))).thenReturn("msg");

        ResponseEntity<ResponseDTO> response = handler.handleElasticCustomException(e, locale);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    /*-----------------------------------------------
     * CATS CUSTOM EXCEPTION
     *-----------------------------------------------*/
    @Test
    void handleCatsCustomException_withConstraintViolationException() {
        CatsCustomException e = mock(CatsCustomException.class);
        ConstraintViolationException cause = mock(ConstraintViolationException.class);
        when(e.getErrorMsg()).thenReturn("key");
        when(e.getErrorCode()).thenReturn("500");
        when(e.getArgs()).thenReturn(new Object[]{});
        when(e.getCause()).thenReturn(cause);

        when(messageSource.getMessage(anyString(), any(), any(Locale.class))).thenReturn("msg");

        ResponseEntity<ResponseDTO> response = handler.handleCatsCustomException(e, locale);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void handleCatsCustomException_withDataIntegrityViolationException() {
        CatsCustomException e = mock(CatsCustomException.class);
        DataIntegrityViolationException cause = mock(DataIntegrityViolationException.class);
        when(e.getErrorMsg()).thenReturn("key");
        when(e.getErrorCode()).thenReturn("500");
        when(e.getArgs()).thenReturn(new Object[]{});
        when(e.getCause()).thenReturn(cause);

        when(messageSource.getMessage(anyString(), any(), any(Locale.class))).thenReturn("msg");

        ResponseEntity<ResponseDTO> response = handler.handleCatsCustomException(e, locale);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void handleCatsCustomException_withIOException() {
        CatsCustomException e = mock(CatsCustomException.class);
        IOException cause = new IOException();
        when(e.getErrorMsg()).thenReturn("key");
        when(e.getErrorCode()).thenReturn("500");
        when(e.getArgs()).thenReturn(new Object[]{});
        when(e.getCause()).thenReturn(cause);

        when(messageSource.getMessage(anyString(), any(), any(Locale.class))).thenReturn("msg");

        ResponseEntity<ResponseDTO> response = handler.handleCatsCustomException(e, locale);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    /*-----------------------------------------------
     * GENERAL EXCEPTION
     *-----------------------------------------------*/
    @Test
    void handleGeneralException_withKnownException() {
        HttpRequestMethodNotSupportedException e = mock(HttpRequestMethodNotSupportedException.class);
        when(e.getMessage()).thenReturn("msg");
        when(messageSource.getMessage(anyString(), any(), any(Locale.class))).thenReturn("translated");

        ResponseEntity<ResponseDTO> response = handler.handleGeneralException(e, locale);

        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, response.getStatusCode());
        assertEquals("translated", response.getBody().getErrorInfo().getErrorMsg());
    }

    @Test
    void handleGeneralException_withUnknownException() {
        Exception e = new Exception("test");
        when(messageSource.getMessage(anyString(), any(), any(Locale.class))).thenReturn("translated");

        ResponseEntity<ResponseDTO> response = handler.handleGeneralException(e, locale);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    /*-----------------------------------------------
     * VALIDATION EXCEPTION
     *-----------------------------------------------*/
    @Test
    void handleValidationExceptions_shouldReturnFirstFieldError() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("obj", "field", "errorMsg");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(java.util.List.of(fieldError));
        when(messageSource.getMessage(eq("validation.error"), any(), any(Locale.class))).thenReturn("desc");

        ResponseEntity<ResponseDTO> response = handler.handleValidationExceptions(ex, locale);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("errorMsg", response.getBody().getErrorInfo().getErrorMsg());
        assertEquals("desc", response.getBody().getErrorInfo().getErrorDescription());
    }
}
