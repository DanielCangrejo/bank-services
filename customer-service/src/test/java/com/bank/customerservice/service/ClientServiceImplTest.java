package com.bank.customerservice.service;

import com.bank.customerservice.dto.ClientRequest;
import com.bank.customerservice.dto.ClientResponse;
import com.bank.customerservice.entity.Client;
import com.bank.customerservice.exception.ResourceNotFoundException;
import com.bank.customerservice.mapper.ClientMapper;
import com.bank.customerservice.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private ClientMapper clientMapper;

    @InjectMocks
    private ClientServiceImpl clientService;

    // ── helpers ───────────────────────────────────────────────────────────────

    private Client client(Long id, String name) {
        return new Client(id, name, "Addr", "555", "pass", true, LocalDateTime.now());
    }

    private ClientResponse response(Long id, String name) {
        return new ClientResponse(id, name, "Addr", "555", true, LocalDateTime.now());
    }

    // ── findAll ───────────────────────────────────────────────────────────────

    @Test
    void findAll_returnsAllMappedClients() {
        Client c1 = client(1L, "Alice");
        Client c2 = client(2L, "Bob");
        ClientResponse r1 = response(1L, "Alice");
        ClientResponse r2 = response(2L, "Bob");

        when(clientRepository.findAll()).thenReturn(List.of(c1, c2));
        when(clientMapper.toResponse(c1)).thenReturn(r1);
        when(clientMapper.toResponse(c2)).thenReturn(r2);

        List<ClientResponse> result = clientService.findAll();

        assertThat(result).hasSize(2).containsExactly(r1, r2);
        verify(clientRepository).findAll();
    }

    @Test
    void findAll_emptyRepository_returnsEmptyList() {
        when(clientRepository.findAll()).thenReturn(List.of());

        assertThat(clientService.findAll()).isEmpty();
    }

    // ── findById ──────────────────────────────────────────────────────────────

    @Test
    void findById_existingId_returnsClient() {
        Client c = client(1L, "Alice");
        ClientResponse r = response(1L, "Alice");

        when(clientRepository.findById(1L)).thenReturn(Optional.of(c));
        when(clientMapper.toResponse(c)).thenReturn(r);

        ClientResponse result = clientService.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Alice");
    }

    @Test
    void findById_nonExistingId_throwsResourceNotFoundException() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ── save ──────────────────────────────────────────────────────────────────

    @Test
    void save_validRequest_persistsAndReturnsResponse() {
        ClientRequest request = new ClientRequest("Alice", "Addr", "555", "pass", true);
        Client entity = client(null, "Alice");
        Client saved = client(1L, "Alice");
        ClientResponse r = response(1L, "Alice");

        when(clientMapper.toEntity(request)).thenReturn(entity);
        when(clientRepository.save(entity)).thenReturn(saved);
        when(clientMapper.toResponse(saved)).thenReturn(r);

        ClientResponse result = clientService.save(request);

        assertThat(result.id()).isEqualTo(1L);
        verify(clientRepository).save(entity);
    }

    // ── update ────────────────────────────────────────────────────────────────

    @Test
    void update_existingId_updatesAllFields() {
        Client existing = client(1L, "Old Name");
        ClientRequest request = new ClientRequest("New Name", "New Addr", "999", "newpass", false);
        Client saved = client(1L, "New Name");
        ClientResponse r = response(1L, "New Name");

        when(clientRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(clientRepository.save(existing)).thenReturn(saved);
        when(clientMapper.toResponse(saved)).thenReturn(r);

        ClientResponse result = clientService.update(1L, request);

        assertThat(result.name()).isEqualTo("New Name");
        assertThat(existing.getName()).isEqualTo("New Name");
        assertThat(existing.getAddress()).isEqualTo("New Addr");
        assertThat(existing.getPhone()).isEqualTo("999");
        assertThat(existing.getPassword()).isEqualTo("newpass");
        assertThat(existing.getStatus()).isFalse();
        verify(clientRepository).save(existing);
    }

    @Test
    void update_nullStatus_keepsExistingStatus() {
        Client existing = client(1L, "Alice");
        existing.setStatus(true);
        ClientRequest request = new ClientRequest("Alice", "Addr", "555", "pass", null);

        when(clientRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(clientRepository.save(existing)).thenReturn(existing);
        when(clientMapper.toResponse(existing)).thenReturn(response(1L, "Alice"));

        clientService.update(1L, request);

        assertThat(existing.getStatus()).isTrue();
    }

    @Test
    void update_nonExistingId_throwsResourceNotFoundException() {
        ClientRequest request = new ClientRequest("Name", "Addr", "555", "pass", true);
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.update(99L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
        verify(clientRepository, never()).save(any());
    }

    // ── delete ────────────────────────────────────────────────────────────────

    @Test
    void delete_existingId_deletesClient() {
        Client c = client(1L, "Alice");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(c));

        clientService.delete(1L);

        verify(clientRepository).delete(c);
    }

    @Test
    void delete_nonExistingId_throwsResourceNotFoundException() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
        verify(clientRepository, never()).delete(any());
    }
}
