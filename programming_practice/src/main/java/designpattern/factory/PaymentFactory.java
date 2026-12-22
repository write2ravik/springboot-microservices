package designpattern.factory;

public class PaymentFactory {

  public Payment createPayment(String provider) {
    switch (provider.toLowerCase()) {
      case "stripe":
        return new StripePayment();
      case "paypal":
        return new PayPalPayment();
      case "razorpay":
        return new RazorpayPayment();
      default:
        throw new IllegalArgumentException("Unknown provider: " + provider);
    }
  }
}
