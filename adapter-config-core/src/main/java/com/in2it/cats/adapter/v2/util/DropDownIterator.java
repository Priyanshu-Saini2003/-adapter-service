package com.in2it.cats.adapter.v2.util;
@FunctionalInterface
public interface DropDownIterator<K, V, E> {
    DropDownDTO<K,V> iterator(E object);
}
