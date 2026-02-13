package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.model.BankPaymentRequest;
import com.checkout.payment.gateway.model.BankPaymentResponse;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Component
public class BankClient {

  private static final Logger LOG = LoggerFactory.getLogger(BankClient.class);

  private final RestTemplate restTemplate;
  private final String bankUrl;

  public BankClient(RestTemplate restTemplate,
      @Value("${bank.simulator.url}") String bankUrl) {
    this.restTemplate = restTemplate;
    this.bankUrl = bankUrl;
  }

  public BankPaymentResponse authorize(PostPaymentRequest request) {
    BankPaymentRequest bankRequest = new BankPaymentRequest(
        request.getCardNumber(),
        request.getExpiryDate(),
        request.getCurrency(),
        request.getAmount(),
        request.getCvv()
    );

    try {
      ResponseEntity<BankPaymentResponse> response = restTemplate.postForEntity(
          bankUrl, bankRequest, BankPaymentResponse.class);
      return response.getBody();
    } catch (HttpStatusCodeException e) {
      LOG.error("Bank returned error status {}: {}", e.getStatusCode(), e.getMessage());
      return new BankPaymentResponse(false, null);
    }
  }
}
