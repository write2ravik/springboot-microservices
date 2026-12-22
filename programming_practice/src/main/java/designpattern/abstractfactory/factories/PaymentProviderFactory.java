package designpattern.abstractfactory.factories;

import designpattern.abstractfactory.Invoice;
import designpattern.abstractfactory.Payment;
import designpattern.abstractfactory.Refund;

public interface PaymentProviderFactory {

  Payment createPayment();

  Refund createRefund();

  Invoice createInvoice();
}
