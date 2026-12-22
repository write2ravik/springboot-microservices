package designpattern.abstractfactory.factories;

import designpattern.abstractfactory.Invoice;
import designpattern.abstractfactory.Payment;
import designpattern.abstractfactory.Refund;
import designpattern.abstractfactory.stripe.StripeInvoice;
import designpattern.abstractfactory.stripe.StripePayment;
import designpattern.abstractfactory.stripe.StripeRefund;

public class StripeFactory implements PaymentProviderFactory {

  @Override
  public Payment createPayment() {
    return new StripePayment();
  }

  @Override
  public Refund createRefund() {
    return new StripeRefund();
  }

  @Override
  public Invoice createInvoice() {
    return new StripeInvoice();
  }
}
