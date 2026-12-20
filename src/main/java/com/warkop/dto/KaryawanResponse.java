package com.warkop.dto;

import com.warkop.entity.Karyawan;

import java.math.BigDecimal;

public record KaryawanResponse(
        Long id,
        String nama,
        String jabatan,
        String noHp,
        BigDecimal gaji
) {
    public static KaryawanResponse from(Karyawan k) {
        if (k == null) return null;
        return new KaryawanResponse(k.getId(), k.getNama(), k.getJabatan(), k.getNoHp(), k.getGaji());
    }
}
