package designpattern.abstractfactory.rajorpay;

import designpattern.abstractfactory.Invoice;

public class RazorpayInvoice implements Invoice {

  @Override
  public void generateInvoice() {
    System.out.println("Razorpay Invoice");
  }
}
