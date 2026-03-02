package com.bank.accountservice.client;

import com.bank.accountservice.exception.ExternalServiceException;
import com.bank.accountservice.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
public class CustomerServiceClient {

    private final RestTemplate restTemplate;

    @Value("${customer.service.url}")
    private String customerServiceUrl;

    @Async("clientExecutor")
    public CompletableFuture<Void> validateClientExists(Integer clientId) {
        try {
            restTemplate.getForEntity(customerServiceUrl + "/api/clients/" + clientId, Void.class);
            return CompletableFuture.completedFuture(null);

        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Cliente no encontrado con id: " + clientId);

        } catch (Exception e) {
            throw new ExternalServiceException("Error al comunicarse con el servicio de clientes");
        }
    }
}
