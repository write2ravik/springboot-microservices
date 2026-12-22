package designpattern.decorator;

public class MilkDecorator extends CoffeeDecorator {

  private final Coffee coffee;

  public MilkDecorator(Coffee coffee) {
    super(coffee);
    this.coffee = coffee;
  }

  @Override
  public String getDescription() {
    return coffee.getDescription() + " - with Milk";
  }

  @Override
  public int getPrice() {
    return coffee.getPrice() + 10;
  }
}
