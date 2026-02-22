package com.in2it.cats.adapter.v2.util;

import java.util.ArrayList;
import java.util.List;

public class DropDown {

   public <K, V,E> List<DropDownDTO<K,V>> dropDownlist(List<E> list,DropDownIterator<K, V, E> dropDownIterator)
    {
        List<DropDownDTO<K,V>> dropDownlist = new ArrayList<>();
        list.forEach(object-> {
            DropDownDTO<K,V> dropDownObject =  dropDownIterator.iterator(object);
            dropDownlist.add(dropDownObject);
        });
        return dropDownlist;
    }
}
