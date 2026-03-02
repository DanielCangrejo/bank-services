package com.bank.customerservice.mapper;

import com.bank.customerservice.dto.ClientRequest;
import com.bank.customerservice.dto.ClientResponse;
import com.bank.customerservice.entity.Client;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public Client toEntity(ClientRequest request) {
        Client client = new Client();
        client.setName(request.name());
        client.setAddress(request.address());
        client.setPhone(request.phone());
        client.setPassword(request.password());
        client.setStatus(request.status() != null ? request.status() : true);
        return client;
    }

    public ClientResponse toResponse(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getName(),
                client.getAddress(),
                client.getPhone(),
                client.getStatus(),
                client.getCreatedAt()
        );
    }
}
