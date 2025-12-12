package com.morevorg.crm.repository;

import com.morevorg.crm.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findTop50ByUserUsernameOrderByCreatedAtDesc(String username);

    long countByUserUsernameAndReadIsFalse(String username);
}
