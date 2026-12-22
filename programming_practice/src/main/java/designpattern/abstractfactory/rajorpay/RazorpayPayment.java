package designpattern.abstractfactory.rajorpay;

import designpattern.abstractfactory.Payment;

public class RazorpayPayment implements Payment {

  @Override
  public void pay(double amount) {
    System.out.println("Razorpay payment amount : " + amount);
  }
}
