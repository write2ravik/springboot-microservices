package designpattern.factory;

public class PaymentClient {

  public static void main(String[] args) {
    PaymentFactory paymentFactory = new PaymentFactory();

    Payment stePayment = paymentFactory.createPayment("stripe");
    stePayment.pay(100.00);

    Payment paypalPayment = paymentFactory.createPayment("paypal");
    paypalPayment.pay(178.00);
  }
}
