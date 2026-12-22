package designpattern.abstractfactory.paypal;

import designpattern.abstractfactory.Payment;

public class PayPalPayment implements Payment {

  @Override
  public void pay(double amount) {
    System.out.println("PayPal payment amount : " + amount);
  }
}
