package com.in2it.cats.adapter.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
@SpringBootTest
@ContextConfiguration(classes = LocatDateAndTimeUtilsTest.class)
public class LocatDateAndTimeUtilsTest {

    @Test
    void testLocatDateAndTime_1() {
        LocalDateTime localDateTime = LocalDateTime.of(2025, Month.JANUARY, 29, 10, 15);
        String result = LocatDateAndTimeUtils.localDateAndTime_1(localDateTime);
        assertEquals("29-Jan-2025 10:15", result);
    }

    @Test
    void testLocatDateAndTime_2() {
        LocalDateTime localDateTime = LocalDateTime.of(2025, Month.JANUARY, 29, 10, 15, 30);
        String result = LocatDateAndTimeUtils.localDateAndTime_2(localDateTime);
        assertEquals("2025-Jan-29 10:15:30", result);
    }

    @Test
    void testLocatDateAndTime_3() {
        LocalDateTime localDateTime = LocalDateTime.of(2025, Month.JANUARY, 29, 10, 15);
        String result = LocatDateAndTimeUtils.localDateAndTime_3(localDateTime);
        assertEquals("Jan-29-2025", result);
    }

    @Test
    void testLocatDateAndTime_4() {
        LocalDateTime localDateTime = LocalDateTime.of(2025, Month.JANUARY, 29, 10, 15);
        String result = LocatDateAndTimeUtils.localDateAndTime_4(localDateTime);
        assertEquals("29-Jan-2025", result);
    }

    @Test
    void testLocatDateAndTime_5() {
        String timestamp = "2025-01-29T10:15:30.123Z";
        String result = LocatDateAndTimeUtils.localDateAndTime_5(timestamp);
        assertEquals("Jan 29 2025 10:15:30.123", result);
    }

    @Test
    void testLocatDateAndTime_5WithoutZ() {
        String timestamp = "2025-01-29T10:15:30.123";
        String result = LocatDateAndTimeUtils.localDateAndTime_5(timestamp);
        assertEquals("Jan 29 2025 10:15:30.123", result);
    }

    @Test
    void testLocatDateAndTime_6() {
        long timestamp = System.currentTimeMillis();
        Instant instant = Instant.ofEpochMilli(timestamp);
        String formated = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.systemDefault()).format(instant);
        String result = LocatDateAndTimeUtils.localDateAndTime_6(timestamp);
        assertEquals(formated, result);
    }
}

