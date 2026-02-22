package com.in2it.cats.adapter.exception;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
@SpringBootTest
@ContextConfiguration(classes = CatsResponseNotFoundExceptionTest.class)
public class CatsResponseNotFoundExceptionTest {

    @Test
    void testConstructorWithCauseErrorCodeAndErrorMsg() {
        Throwable cause = new Throwable("Root cause of error");
        String errorCode = "404";
        String errorMsg = "Response not found";

        CatsResponseNotFoundException exception = new CatsResponseNotFoundException(cause, errorCode, errorMsg);

        assertEquals(cause, exception.getCause(), "The cause should be the same as the input");
        assertEquals(errorCode, exception.getErrorCode(), "The error code should match the input");
        assertEquals(errorMsg, exception.getErrorMsg(), "The error message should match the input");
    }

    @Test
    void testConstructorWithCauseErrorCodeErrorMsgAndArgs() {
        Throwable cause = new Throwable("Root cause of error");
        String errorCode = "404";
        String errorMsg = "Response not found with ID {0}";
        Object[] args = new Object[]{"12345"};

        CatsResponseNotFoundException exception = new CatsResponseNotFoundException(cause, errorCode, errorMsg, args);

        assertEquals(cause, exception.getCause(), "The cause should be the same as the input");
        assertEquals(errorCode, exception.getErrorCode(), "The error code should match the input");
        assertEquals(errorMsg, exception.getErrorMsg(), "The error message should match the input");
        assertArrayEquals(args, exception.getArgs(), "The args should match the input");
    }
}
