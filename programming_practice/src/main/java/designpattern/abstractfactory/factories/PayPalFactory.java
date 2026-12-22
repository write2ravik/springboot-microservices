package designpattern.abstractfactory.factories;

import designpattern.abstractfactory.Invoice;
import designpattern.abstractfactory.Payment;
import designpattern.abstractfactory.Refund;
import designpattern.abstractfactory.paypal.PayPalInvoice;
import designpattern.abstractfactory.paypal.PayPalPayment;
import designpattern.abstractfactory.paypal.PayPalRefund;

public class PayPalFactory implements PaymentProviderFactory {

  @Override
  public Payment createPayment() {
    return new PayPalPayment();
  }

  @Override
  public Refund createRefund() {
    return new PayPalRefund();
  }

  @Override
  public Invoice createInvoice() {
    return new PayPalInvoice();
  }
}
