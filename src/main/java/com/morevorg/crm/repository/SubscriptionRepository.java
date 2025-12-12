package com.morevorg.crm.repository;

import com.morevorg.crm.domain.Subscription;
import com.morevorg.crm.domain.SubscriptionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByTypeAndTargetId(SubscriptionType type, Long targetId);

    List<Subscription> findByUserUsername(String username);

    Optional<Subscription> findByUserUsernameAndTypeAndTargetId(
            String username,
            SubscriptionType type,
            Long targetId
    );

    void deleteByTypeAndTargetId(SubscriptionType type, Long targetId);

    void deleteByTargetId(Long targetId);
}
