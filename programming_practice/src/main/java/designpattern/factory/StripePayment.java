package designpattern.factory;

public class StripePayment implements Payment {

  @Override
  public void pay(Double amount) {
    System.out.println("Stripe payment with amount " + amount);
  }
}
