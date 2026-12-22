package designpattern.abstractfactory.paypal;

import designpattern.abstractfactory.Invoice;

public class PayPalInvoice implements Invoice {

  @Override
  public void generateInvoice() {
    System.out.println("PayPal Invoice");
  }
}
