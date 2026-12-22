package functionalinterface;

import java.util.Optional;

public class TestLambdas {

  public static void main(String[] args) {
    Cat cat = new Cat();
    //cat.print();
    printThing(cat);

    Printable p1 = () -> System.out.println("p1");
    printThing(p1);

    Printable p2 = () -> System.out.println("p2");
    printThing(p2);
  }

  public static void printThing(Printable thing) {
    thing.print();
  }

  public static Optional<Cat> getCat() {
    Cat cat = new Cat();
    return Optional.of(cat);
  }

  public record TestRecord(String name, int age) implements Printable{
    @Override
    public void print() {

    }
  }
}
