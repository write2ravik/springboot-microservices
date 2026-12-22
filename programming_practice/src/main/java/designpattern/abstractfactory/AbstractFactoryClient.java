package designpattern.abstractfactory;

import designpattern.abstractfactory.factories.PayPalFactory;
import designpattern.abstractfactory.factories.PaymentProviderFactory;
import designpattern.abstractfactory.factories.StripeFactory;

public class AbstractFactoryClient {

  public static void main(String[] args) {
    PaymentProviderFactory stripeFactory = new StripeFactory();

    Payment payment = stripeFactory.createPayment();
    Refund refund = stripeFactory.createRefund();
    Invoice invoice = stripeFactory.createInvoice();

    payment.pay(231.45);
    refund.refund(21.34);
    invoice.generateInvoice();

    PaymentProviderFactory paypalFactory = new PayPalFactory();

    Payment payment1 = paypalFactory.createPayment();
    Refund refund1 = paypalFactory.createRefund();
    Invoice invoice1 = paypalFactory.createInvoice();

    payment1.pay(231.45);
    refund1.refund(21.34);
    invoice1.generateInvoice();
  }
}
