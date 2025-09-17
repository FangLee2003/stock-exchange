package com.tcmarket.api.enums;

public enum TransactionRequestEnum {

    PENDING("PENDING","User nap tien"),
    APPROVE("APPROVE","Admin duyet nap tien thanh cong"),
    REJECT("REJECT","Admin tu choi"),
    REVERT("REVERT","Khach hang khieu nai giao dich");
    private String status;
    private String description;

    TransactionRequestEnum(String status, String description) {
        this.status = status;
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
