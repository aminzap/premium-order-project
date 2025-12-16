package com.saga.common.dto;

import com.saga.common.enums.SagaFinalStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusUpdateDTO {
    private UUID orderId;
    private SagaFinalStatus status;
}