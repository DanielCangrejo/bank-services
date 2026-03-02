package com.bank.customerservice.mapper;

import com.bank.customerservice.dto.ClientRequest;
import com.bank.customerservice.dto.ClientResponse;
import com.bank.customerservice.entity.Client;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ClientMapperTest {

    private ClientMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ClientMapper();
    }

    @Test
    void toEntity_mapsAllFieldsCorrectly() {
        ClientRequest request = new ClientRequest("Juan Rodriguez", "Calle 56 A Bis Sur #22-87", "3145203458", "colombia123", true);

        Client result = mapper.toEntity(request);

        assertThat(result.getName()).isEqualTo("Juan Rodriguez");
        assertThat(result.getAddress()).isEqualTo("Calle 56 A Bis Sur #22-87");
        assertThat(result.getPhone()).isEqualTo("3145203458");
        assertThat(result.getPassword()).isEqualTo("colombia123");
        assertThat(result.getStatus()).isTrue();
    }

    @Test
    void toEntity_whenStatusIsNull_defaultsToTrue() {
        ClientRequest request = new ClientRequest("Diego Perez", null, null, "bogota2024", null);

        Client result = mapper.toEntity(request);

        assertThat(result.getStatus()).isTrue();
    }

    @Test
    void toEntity_whenStatusIsFalse_mapsCorrectly() {
        ClientRequest request = new ClientRequest("Diego Perez", null, null, "bogota2024", false);

        Client result = mapper.toEntity(request);

        assertThat(result.getStatus()).isFalse();
    }


    @Test
    void toResponse_mapsAllFieldsCorrectly() {
        LocalDateTime now = LocalDateTime.now();
        Client client = new Client(1L, "Juan Rodriguez", "Calle 56 A Bis Sur #22-87", "3145203458", "colombia123", true, now);

        ClientResponse result = mapper.toResponse(client);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Juan Rodriguez");
        assertThat(result.address()).isEqualTo("Calle 56 A Bis Sur #22-87");
        assertThat(result.phone()).isEqualTo("3145203458");
        assertThat(result.status()).isTrue();
        assertThat(result.createdAt()).isEqualTo(now);
    }
}
