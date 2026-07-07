package com.banking.models.constant;

/**
 * Trạng thái xác minh danh tính khách hàng (KYC - Know Your Customer).
 *
 * UNVERIFIED: Khách hàng chưa xác minh danh tính.
 * PENDING:    Hồ sơ định danh đang chờ xét duyệt.
 * VERIFIED:   Khách hàng đã được xác minh danh tính (eKYC) thành công.
 */
public enum KycStatus {
    UNVERIFIED, PENDING, VERIFIED
}
