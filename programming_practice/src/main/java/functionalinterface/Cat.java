package functionalinterface;

public class Cat implements Printable {

  private String name;
  private int age;

  public Cat() {}

  @Override
  public void print() {
    System.out.println("Meow");
  }
}
