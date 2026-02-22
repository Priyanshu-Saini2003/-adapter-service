package com.in2it.cats.adapter.exception;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = CustomErrorResponseTest.class)
public class CustomErrorResponseTest {

    @Test
    void testConstructorAndGetters() {
        String expectedErrorCode = "404";
        String expectedErrorMsg = "Not Found";
        String expectedErrorDescription = "The requested resource was not found on the server.";

        CustomErrorResponse errorResponse = new CustomErrorResponse(expectedErrorCode, expectedErrorMsg, expectedErrorDescription);

        assertEquals(expectedErrorCode, errorResponse.getErrorCode(), "Error code should match.");
        assertEquals(expectedErrorMsg, errorResponse.getErrorMsg(), "Error message should match.");
        assertEquals(expectedErrorDescription, errorResponse.getErrorDescription(), "Error description should match.");
    }

    @Test
    void testToString() {
        String errorCode = "500";
        String errorMsg = "Internal Server Error";
        CustomErrorResponse errorResponse = new CustomErrorResponse(errorCode, errorMsg, "Something went wrong.");

        String result = errorResponse.toString();

        assertEquals("{errorCode=500, errorMsg=Internal Server Error}", result, "ToString method should return the correct string format.");
    }

    @Test
    void testEmptyFields() {
        CustomErrorResponse errorResponse = new CustomErrorResponse("", "", "");

        assertEquals("", errorResponse.getErrorCode(), "Error code should be empty.");
        assertEquals("", errorResponse.getErrorMsg(), "Error message should be empty.");
        assertEquals("", errorResponse.getErrorDescription(), "Error description should be empty.");
    }

    @Test
    void testNullFields() {
        CustomErrorResponse errorResponse = new CustomErrorResponse(null, null, null);

        assertNull(errorResponse.getErrorCode(), "Error code should be null.");
        assertNull(errorResponse.getErrorMsg(), "Error message should be null.");
        assertNull(errorResponse.getErrorDescription(), "Error description should be null.");
    }
}
