package designpattern.decorator;

public class TestCoffeeDecorator {

  public static void main(String[] args) {
    Coffee coffee = new SimpleCoffee();
    System.out.println("=====================Simple Coffee========================");
    System.out.println(coffee.getDescription());
    System.out.println(coffee.getPrice());

    coffee = new MilkDecorator(coffee);
    System.out.println("=====================Milk Decorator========================");
    System.out.println(coffee.getDescription());
    System.out.println(coffee.getPrice());

    coffee = new SugarDecorator(coffee);
    System.out.println("=====================Sugar Decorator========================");
    System.out.println(coffee.getDescription());
    System.out.println(coffee.getPrice());
  }
}
