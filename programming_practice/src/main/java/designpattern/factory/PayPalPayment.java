package designpattern.factory;

public class PayPalPayment implements Payment {

  @Override
  public void pay(Double amount) {
    System.out.println("Payment of PayPal : " + amount);
  }
}
