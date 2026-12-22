package designpattern.abstractfactory.stripe;

import designpattern.abstractfactory.Payment;

public class StripePayment implements Payment {

  @Override
  public void pay(double amount) {
    System.out.println("Stripe payment amount : " + amount);
  }
}
