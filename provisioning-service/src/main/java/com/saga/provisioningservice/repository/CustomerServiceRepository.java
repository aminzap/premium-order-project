package com.saga.provisioningservice.repository;

import com.saga.provisioningservice.entity.CustomerService;
import com.saga.provisioningservice.enums.ServiceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerServiceRepository extends JpaRepository<CustomerService, UUID> {

    Optional<CustomerService> findByCustomerAndServiceTypeAndActive(UUID customer, ServiceType serviceType, boolean active);

    Optional<CustomerService> findByCustomerAndServiceType(UUID customer, ServiceType serviceType);
}
