package com.azure.upload.springbeanscope.basics;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class Test {
  public static void main(String[] args) {

    int[] arr = {5, 7, 12, 2, 3};
    int target = 9;
    var map = new HashMap<Integer, Integer>();

    for (int i = 0; i < arr.length; i++) {
      int complement = target - arr[i];

      if (map.containsKey(complement)) {
        System.out.println("Indexes : " + map.get(complement) + ", " + i);
        return;
      }
      map.put(arr[i], i);
    }
    System.out.println("No pair found");
  }

  public double calculatePrice(String type, double amount) {
    if (type.equals("REGULAR")) {
      return amount;
    }
    if (type.equals("VIP")) {
      return amount * 0.9;
    }
    if (type.equals("PREMIUM")) {
      return amount * 0.8;
    }
    return amount;
  }

  public double calculatePriceUsingSwitch(String type, double amount) {
    switch (type.toUpperCase()) {
      case "VIP":
        return amount * 0.9;
      case "PREMIUM":
        return amount * 0.8;
      default:
        return amount;
    }
  }
}

