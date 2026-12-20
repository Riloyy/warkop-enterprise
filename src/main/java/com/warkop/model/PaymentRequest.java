package com.warkop.model;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class PaymentRequest {
    @Size(max = 20, message = "Metode pembayaran maksimal 20 karakter")
    private String metodePembayaran;

    @PositiveOrZero(message = "Uang bayar tidak boleh negatif")
    private BigDecimal uangBayar;

    public PaymentRequest() {
    }

    public PaymentRequest(String metodePembayaran, BigDecimal uangBayar) {
        this.metodePembayaran = metodePembayaran;
        this.uangBayar = uangBayar;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public BigDecimal getUangBayar() {
        return uangBayar;
    }

    public void setUangBayar(BigDecimal uangBayar) {
        this.uangBayar = uangBayar;
    }
}
