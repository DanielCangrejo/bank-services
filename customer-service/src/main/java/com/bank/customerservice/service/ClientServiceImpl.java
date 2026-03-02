package com.bank.customerservice.service;

import com.bank.customerservice.dto.ClientRequest;
import com.bank.customerservice.dto.ClientResponse;
import com.bank.customerservice.entity.Client;
import com.bank.customerservice.exception.ResourceNotFoundException;
import com.bank.customerservice.mapper.ClientMapper;
import com.bank.customerservice.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Override
    public List<ClientResponse> findAll() {
        return clientRepository.findAll().stream()
                .map(clientMapper::toResponse)
                .toList();
    }

    @Override
    public ClientResponse findById(Long id) {
        return clientMapper.toResponse(getOrThrow(id));
    }

    @Override
    public ClientResponse save(ClientRequest request) {
        return clientMapper.toResponse(clientRepository.save(clientMapper.toEntity(request)));
    }

    @Override
    public ClientResponse update(Long id, ClientRequest request) {
        Client existing = getOrThrow(id);
        existing.setName(request.name());
        existing.setAddress(request.address());
        existing.setPhone(request.phone());
        existing.setPassword(request.password());
        if (request.status() != null) {
            existing.setStatus(request.status());
        }
        return clientMapper.toResponse(clientRepository.save(existing));
    }

    @Override
    public void delete(Long id) {
        clientRepository.delete(getOrThrow(id));
    }

    private Client getOrThrow(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));
    }
}
