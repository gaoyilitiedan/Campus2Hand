package com.campus2hand.common.constant;

import lombok.Getter;

@Getter
public enum OrderStatus {
    PENDING("pending", "待确认", 0),
    CONFIRMED("confirmed", "已确认", 1),
    COMPLETED("completed", "已完成", 2),
    CANCELLED("cancelled", "已取消", 3);

    private final String code;
    private final String description;
    private final int sequence;

    OrderStatus(String code, String description, int sequence) {
        this.code = code;
        this.description = description;
        this.sequence = sequence;
    }

    public static OrderStatus fromCode(String code) {
        for (OrderStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown order status: " + code);
    }

    public boolean canCancel() {
        return this == PENDING;
    }

    public boolean canConfirm() {
        return this == PENDING;
    }

    public boolean canComplete() {
        return this == CONFIRMED;
    }

    public boolean isTerminal() {
        return this == COMPLETED || this == CANCELLED;
    }
}