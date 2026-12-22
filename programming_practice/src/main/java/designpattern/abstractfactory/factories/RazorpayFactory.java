package designpattern.abstractfactory.factories;

import designpattern.abstractfactory.Invoice;
import designpattern.abstractfactory.Payment;
import designpattern.abstractfactory.Refund;
import designpattern.abstractfactory.rajorpay.RazorpayInvoice;
import designpattern.abstractfactory.rajorpay.RazorpayPayment;
import designpattern.abstractfactory.rajorpay.RazorpayRefund;

public class RazorpayFactory implements PaymentProviderFactory {

  @Override
  public Payment createPayment() {
    return new RazorpayPayment();
  }

  @Override
  public Refund createRefund() {
    return new RazorpayRefund();
  }

  @Override
  public Invoice createInvoice() {
    return new RazorpayInvoice();
  }
}
