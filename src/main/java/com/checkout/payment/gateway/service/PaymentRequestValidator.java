package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.model.PostPaymentRequest;
import java.time.YearMonth;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class PaymentRequestValidator {

  private static final Set<String> ALLOWED_CURRENCIES = Set.of("USD", "GBP", "EUR");

  public boolean isValid(PostPaymentRequest request) {
    return isValidCardNumber(request.getCardNumber())
        && isValidExpiryMonth(request.getExpiryMonth())
        && isValidExpiryDate(request.getExpiryMonth(), request.getExpiryYear())
        && isValidCurrency(request.getCurrency())
        && isValidAmount(request.getAmount())
        && isValidCvv(request.getCvv());
  }

  private boolean isValidCardNumber(String cardNumber) {
    if (cardNumber == null || cardNumber.isBlank()) {
      return false;
    }
    if (!cardNumber.matches("\\d+")) {
      return false;
    }
    return cardNumber.length() >= 14 && cardNumber.length() <= 19;
  }

  private boolean isValidExpiryMonth(int month) {
    return month >= 1 && month <= 12;
  }

  private boolean isValidExpiryDate(int month, int year) {
    if (month < 1 || month > 12) {
      return false;
    }
    YearMonth expiry = YearMonth.of(year, month);
    return expiry.isAfter(YearMonth.now());
  }

  private boolean isValidCurrency(String currency) {
    if (currency == null || currency.length() != 3) {
      return false;
    }
    return ALLOWED_CURRENCIES.contains(currency);
  }

  private boolean isValidAmount(int amount) {
    return amount > 0;
  }

  private boolean isValidCvv(String cvv) {
    if (cvv == null || cvv.isBlank()) {
      return false;
    }
    if (!cvv.matches("\\d+")) {
      return false;
    }
    return cvv.length() >= 3 && cvv.length() <= 4;
  }
}
