package designpattern.abstractfactory.stripe;

import designpattern.abstractfactory.Invoice;

public class StripeInvoice implements Invoice {

  @Override
  public void generateInvoice() {
    System.out.println("Stripe Invoice");
  }
}
