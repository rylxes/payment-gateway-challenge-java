package com.checkout.payment.gateway.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.checkout.payment.gateway.model.PostPaymentRequest;
import java.time.YearMonth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PaymentRequestValidatorTest {

  private PaymentRequestValidator validator;

  @BeforeEach
  void setUp() {
    validator = new PaymentRequestValidator();
  }

  private PostPaymentRequest validRequest() {
    PostPaymentRequest request = new PostPaymentRequest();
    request.setCardNumber("2222405343248877");
    request.setExpiryMonth(YearMonth.now().plusMonths(1).getMonthValue());
    request.setExpiryYear(YearMonth.now().plusMonths(1).getYear());
    request.setCurrency("GBP");
    request.setAmount(100);
    request.setCvv("123");
    return request;
  }

  @Test
  void validRequestPasses() {
    assertTrue(validator.isValid(validRequest()));
  }

  // Card number tests

  @Test
  void nullCardNumberIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setCardNumber(null);
    assertFalse(validator.isValid(request));
  }

  @Test
  void emptyCardNumberIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setCardNumber("");
    assertFalse(validator.isValid(request));
  }

  @Test
  void cardNumberWithLettersIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setCardNumber("2222ABCD43248877");
    assertFalse(validator.isValid(request));
  }

  @Test
  void cardNumberTooShortIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setCardNumber("1234567890123"); // 13 chars
    assertFalse(validator.isValid(request));
  }

  @Test
  void cardNumberTooLongIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setCardNumber("12345678901234567890"); // 20 chars
    assertFalse(validator.isValid(request));
  }

  @Test
  void cardNumberWith14CharsIsValid() {
    PostPaymentRequest request = validRequest();
    request.setCardNumber("12345678901234"); // 14 chars
    assertTrue(validator.isValid(request));
  }

  @Test
  void cardNumberWith19CharsIsValid() {
    PostPaymentRequest request = validRequest();
    request.setCardNumber("1234567890123456789"); // 19 chars
    assertTrue(validator.isValid(request));
  }

  // Expiry month tests

  @Test
  void expiryMonthZeroIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setExpiryMonth(0);
    assertFalse(validator.isValid(request));
  }

  @Test
  void expiryMonth13IsRejected() {
    PostPaymentRequest request = validRequest();
    request.setExpiryMonth(13);
    assertFalse(validator.isValid(request));
  }

  @Test
  void expiryMonthNegativeIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setExpiryMonth(-1);
    assertFalse(validator.isValid(request));
  }

  // Expiry date tests

  @Test
  void expiryDateInPastIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setExpiryMonth(1);
    request.setExpiryYear(2020);
    assertFalse(validator.isValid(request));
  }

  @Test
  void expiryDateCurrentMonthIsRejected() {
    PostPaymentRequest request = validRequest();
    YearMonth now = YearMonth.now();
    request.setExpiryMonth(now.getMonthValue());
    request.setExpiryYear(now.getYear());
    assertFalse(validator.isValid(request));
  }

  @Test
  void expiryDateNextMonthIsValid() {
    PostPaymentRequest request = validRequest();
    YearMonth nextMonth = YearMonth.now().plusMonths(1);
    request.setExpiryMonth(nextMonth.getMonthValue());
    request.setExpiryYear(nextMonth.getYear());
    assertTrue(validator.isValid(request));
  }

  // Currency tests

  @Test
  void nullCurrencyIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setCurrency(null);
    assertFalse(validator.isValid(request));
  }

  @Test
  void currencyTooShortIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setCurrency("US");
    assertFalse(validator.isValid(request));
  }

  @Test
  void currencyTooLongIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setCurrency("USDX");
    assertFalse(validator.isValid(request));
  }

  @Test
  void unsupportedCurrencyIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setCurrency("JPY");
    assertFalse(validator.isValid(request));
  }

  @Test
  void usdCurrencyIsValid() {
    PostPaymentRequest request = validRequest();
    request.setCurrency("USD");
    assertTrue(validator.isValid(request));
  }

  @Test
  void eurCurrencyIsValid() {
    PostPaymentRequest request = validRequest();
    request.setCurrency("EUR");
    assertTrue(validator.isValid(request));
  }

  @Test
  void gbpCurrencyIsValid() {
    PostPaymentRequest request = validRequest();
    request.setCurrency("GBP");
    assertTrue(validator.isValid(request));
  }

  // Amount tests

  @Test
  void amountZeroIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setAmount(0);
    assertFalse(validator.isValid(request));
  }

  @Test
  void amountNegativeIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setAmount(-1);
    assertFalse(validator.isValid(request));
  }

  @Test
  void amountOneIsValid() {
    PostPaymentRequest request = validRequest();
    request.setAmount(1);
    assertTrue(validator.isValid(request));
  }

  // CVV tests

  @Test
  void nullCvvIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setCvv(null);
    assertFalse(validator.isValid(request));
  }

  @Test
  void cvvTooShortIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setCvv("12");
    assertFalse(validator.isValid(request));
  }

  @Test
  void cvvTooLongIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setCvv("12345");
    assertFalse(validator.isValid(request));
  }

  @Test
  void cvvWithLettersIsRejected() {
    PostPaymentRequest request = validRequest();
    request.setCvv("12A");
    assertFalse(validator.isValid(request));
  }

  @Test
  void cvv3DigitsIsValid() {
    PostPaymentRequest request = validRequest();
    request.setCvv("123");
    assertTrue(validator.isValid(request));
  }

  @Test
  void cvv4DigitsIsValid() {
    PostPaymentRequest request = validRequest();
    request.setCvv("1234");
    assertTrue(validator.isValid(request));
  }

  @Test
  void cvvWithLeadingZeroIsValid() {
    PostPaymentRequest request = validRequest();
    request.setCvv("012");
    assertTrue(validator.isValid(request));
  }
}
