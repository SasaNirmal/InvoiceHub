package com.example.InvoiceHub.dto;


import com.example.InvoiceHub.entity.Client;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ClientResponse {
    private Long id;
    private String name;
    private String companyName;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    private String fullAddress;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ClientResponse from(Client client) {
        ClientResponse response = new ClientResponse();
        response.setId(client.getId());
        response.setName(client.getName());
        response.setCompanyName(client.getCompanyName());
        response.setEmail(client.getEmail());
        response.setPhone(client.getPhone());
        response.setAddress(client.getAddress());
        response.setCity(client.getCity());
        response.setState(client.getState());
        response.setZipCode(client.getZipCode());
        response.setCountry(client.getCountry());
        response.setFullAddress(client.getFullAddress());
        response.setCreatedAt(client.getCreatedAt());
        response.setUpdatedAt(client.getUpdatedAt());
        return response;
    }
}
