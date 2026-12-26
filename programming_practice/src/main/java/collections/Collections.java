package collections;

import java.util.Hashtable;

public class Collections {

  public static void main(String[] args) {
    var table = new Hashtable<>();
    table.put("1", "a");
    table.put("2", "b");
    //table.put("3", null);

    System.out.println(table);
  }
}
