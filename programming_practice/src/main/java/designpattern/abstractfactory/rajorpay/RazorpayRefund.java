package designpattern.abstractfactory.rajorpay;

import designpattern.abstractfactory.Refund;

public class RazorpayRefund implements Refund {

  @Override
  public void refund(double amount) {
    System.out.println("Razorpay Refund amount: " + amount);
  }
}
