package org.example;

import org.example.module1.HashMapCustomer;

import java.util.HashMap;
import java.util.Map;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        HashMapCustomer<String, String> map = new HashMapCustomer<>(4);
        System.out.println(map.put("A", "A1"));
        System.out.println(map.put("B", "B1"));
        System.out.println(map.put("C", "C1"));
        System.out.println(map.size());
        System.out.println(map.put("A", "C1"));
        System.out.println(map.get("A2"));
        System.out.println(map.get("B"));
        System.out.println(map.remove("g"));
        System.out.println(map.remove("C"));
        System.out.println(map.containsKey("C"));
        System.out.println(map.containsKey("B"));
        System.out.println(map.put("B2", "B1"));
        System.out.println(map.put("C2", "C1"));
        System.out.println(map.put("B3", "B1"));
        System.out.println(map.put("C3", "C1"));
        System.out.println(map.size());
        System.out.println(map.put("C20", "C1"));
        System.out.println(map.put("B30", "B1"));
        System.out.println(map.put("C30", "C1"));

    }
}