package com.banking.models.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Yêu cầu khởi tạo lệnh chuyển tiền quốc tế (Cross-border Transfer).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InternationalTransferRequest {

    @NotBlank(message = "Số tài khoản nguồn không được để trống")
    private String fromAccountNumber;

    @NotBlank(message = "Số tài khoản/IBAN người thụ hưởng không được để trống")
    private String beneficiaryAccountNumber;

    @NotNull(message = "Số tiền không được để trống")
    @DecimalMin(value = "0.01", message = "Số tiền phải lớn hơn 0")
    private BigDecimal amount;

    @NotBlank(message = "Đơn vị tiền tệ không được để trống")
    private String currency; // Ví dụ: USD, VND
}
