package com.bank.customerservice.controller;

import com.bank.customerservice.dto.ClientRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClientControllerIT {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    //Get Tests

    @Test
    void findAll_returns200WithList() throws Exception {
        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void findById_existingId_returns200WithClient() throws Exception {
        mockMvc.perform(get("/api/clients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Jose Lema"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void findById_nonExistingId_returns404() throws Exception {
        mockMvc.perform(get("/api/clients/9999"))
                .andExpect(status().isNotFound());
    }

    //Put Test
    @Test
    void create_validRequest_returns201WithBody() throws Exception {
        ClientRequest request = new ClientRequest("Cliente Test", "Direccion Test", "3142007682", "1234", true);

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Cliente Test"))
                .andExpect(jsonPath("$.address").value("Direccion Test"))
                .andExpect(jsonPath("$.status").value(true));
    }

    @Test
    void create_blankName_returns400() throws Exception {
        ClientRequest request = new ClientRequest("", "Dir", "333", "cont", true);

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_blankPassword_returns400() throws Exception {
        ClientRequest request = new ClientRequest("Nombre", "Dir", "333", "", true);

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_missingBody_returns400() throws Exception {
        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }


    @Test
    void update_existingId_returns200WithUpdatedData() throws Exception {
        ClientRequest request = new ClientRequest("Nombre actualizado", "Direc actualizada", "3123456789", "nuevopass", true);

        mockMvc.perform(put("/api/clients/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Nombre actualizado"))
                .andExpect(jsonPath("$.address").value("Direc actualizada"));
    }

    @Test
    void update_nonExistingId_returns404() throws Exception {
        ClientRequest request = new ClientRequest("Nombre", "Direc", "123", "pass", true);

        mockMvc.perform(put("/api/clients/9999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_blankName_returns400() throws Exception {
        ClientRequest request = new ClientRequest("", "Addr", "555", "pass", true);

        mockMvc.perform(put("/api/clients/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    //Delete test

    @Test
    void delete_existingId_returns204() throws Exception {
        //Cliente test
        ClientRequest request = new ClientRequest("Cliente para Delete", "Dir", "123", "pass", true);

        String response = mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(delete("/api/clients/" + id))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_nonExistingId_returns404() throws Exception {
        mockMvc.perform(delete("/api/clients/9999"))
                .andExpect(status().isNotFound());
    }
}
