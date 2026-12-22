package designpattern.decorator;

public class SugarDecorator extends CoffeeDecorator {

  private Coffee coffee;

  public SugarDecorator(Coffee coffee) {
    super(coffee);
    this.coffee = coffee;
  }

  @Override
  public String getDescription() {
    return coffee.getDescription() + ", Sugar";
  }

  @Override
  public int getPrice() {
    return coffee.getPrice() + 7;
  }
}
