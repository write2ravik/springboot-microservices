package designpattern.abstractfactory.stripe;

import designpattern.abstractfactory.Refund;

public class StripeRefund implements Refund {

  @Override
  public void refund(double amount) {
    System.out.println("Stripe Refund amount: " + amount);
  }
}
