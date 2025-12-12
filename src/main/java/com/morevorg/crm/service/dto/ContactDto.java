package com.morevorg.crm.service.dto;

import lombok.Data;

@Data
public class ContactDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private Long clientId;
    private String clientCompanyName;
}
