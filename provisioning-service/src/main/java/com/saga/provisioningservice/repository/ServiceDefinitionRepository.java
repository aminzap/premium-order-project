package com.saga.provisioningservice.repository;

import com.saga.provisioningservice.entity.ServiceDefinition;
import com.saga.provisioningservice.enums.ServiceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceDefinitionRepository extends JpaRepository<ServiceDefinition, ServiceType> {
}