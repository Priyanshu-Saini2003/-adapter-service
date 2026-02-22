package com.in2it.cats.adapter.v2.util;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DropDownTest {

    @Test
    void dropDownlist_shouldCreateDropdownListUsingIterator() {
        DropDown dropDown = new DropDown();

        List<String> inputList = Arrays.asList("Apple", "Banana", "Cherry");

        DropDownIterator<Integer, String, String> iterator =
                item -> new DropDownDTO<>(item.length(), item);

        List<DropDownDTO<Integer, String>> result =
                dropDown.dropDownlist(inputList, iterator);

        assertNotNull(result);
        assertEquals(3, result.size());

        assertEquals(5, result.get(0).getId());
        assertEquals("Apple", result.get(0).getValue());

        assertEquals(6, result.get(1).getId());
        assertEquals("Banana", result.get(1).getValue());

        assertEquals(6, result.get(2).getId());
        assertEquals("Cherry", result.get(2).getValue());
    }
}
