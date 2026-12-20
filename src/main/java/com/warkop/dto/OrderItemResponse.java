package com.warkop.dto;

import com.warkop.entity.PesananDineInDetail;
import com.warkop.entity.PesananTakeawayDetail;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        MenuResponse menu,
        String namaMenu,
        BigDecimal hargaSatuan,
        Integer jumlah,
        BigDecimal subtotal
) {
    public static OrderItemResponse from(PesananDineInDetail d) {
        if (d == null) return null;
        return new OrderItemResponse(
                d.getId(),
                MenuResponse.from(d.getMenu()),
                d.getNamaMenu(),
                d.getHargaSatuan(),
                d.getJumlah(),
                d.getSubtotal()
        );
    }

    public static OrderItemResponse from(PesananTakeawayDetail d) {
        if (d == null) return null;
        return new OrderItemResponse(
                d.getId(),
                MenuResponse.from(d.getMenu()),
                d.getNamaMenu(),
                d.getHargaSatuan(),
                d.getJumlah(),
                d.getSubtotal()
        );
    }
}
