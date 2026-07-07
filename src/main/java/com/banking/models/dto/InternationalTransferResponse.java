package com.banking.models.dto;

import com.banking.models.constant.KycStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InternationalTransferResponse {
    private String transactionId;
    private String status; // SUCCESS
    private BigDecimal amount;
    private String currency;
    private BigDecimal amountInUsd; // Số tiền đã quy đổi ra USD để đối chiếu ngưỡng KYC
    private KycStatus kycStatus;
}
