package com.bank.customerservice.service;

import com.bank.customerservice.dto.ClientRequest;
import com.bank.customerservice.dto.ClientResponse;

import java.util.List;

public interface ClientService {

    List<ClientResponse> findAll();

    ClientResponse findById(Long id);

    ClientResponse save(ClientRequest request);

    ClientResponse update(Long id, ClientRequest request);

    void delete(Long id);
}
