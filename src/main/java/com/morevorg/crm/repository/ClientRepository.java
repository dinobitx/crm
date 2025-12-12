package com.morevorg.crm.repository;

import com.morevorg.crm.domain.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client, Long> {

    List<Client> findByCompanyNameContainingIgnoreCaseOrIndustryContainingIgnoreCase(String companyName,
                                                                                     String industry);
}
