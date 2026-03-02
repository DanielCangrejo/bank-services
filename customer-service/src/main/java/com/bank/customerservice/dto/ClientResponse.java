package com.bank.customerservice.dto;

import java.time.LocalDateTime;

public record ClientResponse(

        Long id,
        String name,
        String address,
        String phone,
        Boolean status,
        LocalDateTime createdAt
) {
}
