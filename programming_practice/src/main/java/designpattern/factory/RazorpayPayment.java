package designpattern.factory;

public class RazorpayPayment implements Payment {

  @Override
  public void pay(Double amount) {
    System.out.println("RazorpayPayment amount " + amount);
  }
}
