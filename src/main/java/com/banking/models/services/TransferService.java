package com.banking.models.services;

import com.banking.exceptions.BusinessException;
import com.banking.models.constant.KycStatus;
import com.banking.models.dto.InternationalTransferRequest;
import com.banking.models.dto.InternationalTransferResponse;
import com.banking.models.entities.Customer;
import com.banking.models.repositories.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final CustomerRepository customerRepository;

    // Tỷ giá quy đổi tạm thời dùng để đối chiếu ngưỡng KYC: 1 USD = 25.000 VND
    private static final BigDecimal USD_TO_VND_RATE = new BigDecimal("25000");

    // Ngưỡng bắt buộc phải xác minh KYC (VERIFIED) khi chuyển khoản quốc tế: > $1000
    private static final BigDecimal KYC_REQUIRED_THRESHOLD_USD = new BigDecimal("1000");

    /**
     * Khởi tạo lệnh chuyển tiền quốc tế cho khách hàng đang đăng nhập (xác định bằng email).
     *
     * Logic bắt buộc (theo yêu cầu Compliance):
     * - Quy đổi số tiền giao dịch về USD để đối chiếu.
     * - Nếu số tiền quy đổi > $1000 VÀ trạng thái KYC của khách hàng KHÔNG phải VERIFIED
     *   (tức là UNVERIFIED hoặc PENDING) => từ chối giao dịch, trả về lỗi 403 Forbidden.
     * - Nếu số tiền <= $1000 => luôn cho phép giao dịch, bất kể trạng thái KYC.
     */
    public InternationalTransferResponse initiateInternationalTransfer(InternationalTransferRequest request,
            String customerEmail) {

        Customer customer = customerRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND.value(),
                        "Không tìm thấy khách hàng với email: " + customerEmail));

        BigDecimal amountInUsd = convertToUsd(request.getAmount(), request.getCurrency());

        boolean isOverThreshold = amountInUsd.compareTo(KYC_REQUIRED_THRESHOLD_USD) > 0;
        boolean isKycVerified = customer.getKycStatus() == KycStatus.VERIFIED;

        if (isOverThreshold && !isKycVerified) {
            // Chặn giao dịch: khách hàng UNVERIFIED hoặc PENDING cố tình chuyển trên $1000
            throw new BusinessException(HttpStatus.FORBIDDEN.value(),
                    "Giao dịch bị từ chối do tài khoản chưa hoàn tất xác minh danh tính eKYC");
        }

        // Giao dịch hợp lệ (<= $1000, hoặc > $1000 nhưng đã VERIFIED) -> cho qua bình thường
        return InternationalTransferResponse.builder()
                .transactionId(UUID.randomUUID().toString())
                .status("SUCCESS")
                .amount(request.getAmount())
                .currency(request.getCurrency().toUpperCase())
                .amountInUsd(amountInUsd)
                .kycStatus(customer.getKycStatus())
                .build();
    }

    private BigDecimal convertToUsd(BigDecimal amount, String currency) {
        if (currency == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.value(), "Đơn vị tiền tệ không được để trống");
        }

        switch (currency.toUpperCase()) {
            case "USD":
                return amount.setScale(2, RoundingMode.HALF_UP);
            case "VND":
                return amount.divide(USD_TO_VND_RATE, 2, RoundingMode.HALF_UP);
            default:
                throw new BusinessException(HttpStatus.BAD_REQUEST.value(),
                        "Đơn vị tiền tệ không được hỗ trợ: " + currency);
        }
    }
}
