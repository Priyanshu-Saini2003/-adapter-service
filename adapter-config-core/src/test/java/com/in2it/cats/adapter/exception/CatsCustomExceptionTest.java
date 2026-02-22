package com.in2it.cats.adapter.exception;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;


@SpringBootTest
@ContextConfiguration(classes = CatsCustomExceptionTest.class)
public class CatsCustomExceptionTest {

    @Test
    void testCatsCustomExceptionWithCause() {
        Throwable cause = new Exception("Cause exception");
        String errorCode = "ERR001";
        String errorMsg = "An error occurred";
        
        CatsCustomException exception = new CatsCustomException(cause, errorCode, errorMsg);
        
        assertNotNull(exception);
        assertEquals(errorCode, exception.getErrorCode());
        assertEquals(errorMsg, exception.getErrorMsg());
        assertEquals(cause, exception.getCause());
        assertNull(exception.getArgs());
    }

    @Test
    void testCatsCustomExceptionWithCauseAndArgs() {
        Throwable cause = new Exception("Cause exception");
        String errorCode = "ERR002";
        String errorMsg = "Another error occurred";
        Object[] args = new Object[] { "arg1", 123 };

        CatsCustomException exception = new CatsCustomException(cause, errorCode, errorMsg, args);
        
        assertNotNull(exception);
        assertEquals(errorCode, exception.getErrorCode());
        assertEquals(errorMsg, exception.getErrorMsg());
        assertEquals(cause, exception.getCause());
        assertArrayEquals(args, exception.getArgs());
    }

    @Test
    void testGetErrorCode() {
        String errorCode = "ERR003";
        String errorMsg = "Sample error message";
        Throwable cause = new Exception("Test cause");

        CatsCustomException exception = new CatsCustomException(cause, errorCode, errorMsg);

        assertEquals(errorCode, exception.getErrorCode());
    }

    @Test
    void testGetErrorMsg() {
        String errorCode = "ERR004";
        String errorMsg = "Another error message";
        Throwable cause = new Exception("Test cause");

        CatsCustomException exception = new CatsCustomException(cause, errorCode, errorMsg);

        assertEquals(errorMsg, exception.getErrorMsg());
    }

    @Test
    void testGetArgs() {
        String errorCode = "ERR005";
        String errorMsg = "Argument test";
        Throwable cause = new Exception("Test cause");
        Object[] args = new Object[] { "parameter1", 999 };

        CatsCustomException exception = new CatsCustomException(cause, errorCode, errorMsg, args);

        assertArrayEquals(args, exception.getArgs());
    }

    @Test
    void testExceptionWithoutArgs() {
        String errorCode = "ERR006";
        String errorMsg = "Error without arguments";
        Throwable cause = new Exception("Test cause");

        CatsCustomException exception = new CatsCustomException(cause, errorCode, errorMsg);

        assertNull(exception.getArgs(), "Args should be null when not provided");
    }
}
