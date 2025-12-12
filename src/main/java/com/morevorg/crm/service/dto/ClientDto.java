package com.morevorg.crm.service.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class ClientDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String companyName;
    private String industry;
    private String address;
}
