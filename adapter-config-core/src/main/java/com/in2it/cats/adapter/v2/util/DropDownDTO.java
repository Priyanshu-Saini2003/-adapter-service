package com.in2it.cats.adapter.v2.util;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class DropDownDTO<K,V> {
    K id;
    V value;
}
