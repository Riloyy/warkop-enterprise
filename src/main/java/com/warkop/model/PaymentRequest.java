package com.warkop.model;

public class PaymentRequest {
    private String metodePembayaran;
    private Double uangBayar;

    public PaymentRequest() {
    }

    public PaymentRequest(String metodePembayaran, Double uangBayar) {
        this.metodePembayaran = metodePembayaran;
        this.uangBayar = uangBayar;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public Double getUangBayar() {
        return uangBayar;
    }

    public void setUangBayar(Double uangBayar) {
        this.uangBayar = uangBayar;
    }
}
