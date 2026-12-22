package com.azure.upload.springbeanscope.pojo;

import java.util.ArrayList;
import java.util.ListIterator;

public class SampleTest {

  public static void main(String[] args) {
    ArrayList<String> list = new ArrayList<>();
    list.add("Apple");
    list.add("Banana");
    list.add("Orange");
    list.add("Grape");
    list.add("Pineapple");
    list.add("Watermelon");

    ListIterator<String> listIterator = list.listIterator();
    while (listIterator.hasNext()) {
      System.out.println("Forward: " + listIterator.next());
    }
    while (listIterator.hasPrevious()) {
      System.out.println("Backward: " + listIterator.previous());
    }
  }

}
