package designpattern.abstractfactory.paypal;

import designpattern.abstractfactory.Refund;

public class PayPalRefund implements Refund {

  @Override
  public void refund(double amount) {
    System.out.println("PayPal Refund amount: " + amount);
  }
}
