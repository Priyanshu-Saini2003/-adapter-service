package com.in2it.cats.adapter.util;

import java.util.Arrays;

public class TestUtils {
    public static void setField(Object target, String fieldName, Object value) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> T invokePrivateMethod(Object target, String methodName, Object... args) {
        try {
            var method = Arrays.stream(target.getClass().getDeclaredMethods())
                    .filter(m -> m.getName().equals(methodName))
                    .findFirst()
                    .orElseThrow();
            method.setAccessible(true);
            return (T) method.invoke(target, args);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

