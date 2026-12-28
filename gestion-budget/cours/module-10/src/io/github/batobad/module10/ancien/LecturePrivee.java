package io.github.batobad.module10.ancien;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class LecturePrivee {

    public static void main(String[] args) throws Exception {
        List<String> depenses = new ArrayList<>(20);
        Field champ = ArrayList.class.getDeclaredField("elementData");
        champ.setAccessible(true);
        Object[] cases = (Object[]) champ.get(depenses);
        System.out.println("Places réservées : " + cases.length);
    }
}
