package com.warkop.service;

import com.warkop.entity.Pelanggan;
import com.warkop.entity.enums.TipePelanggan;
import com.warkop.repository.PelangganRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PelangganServiceTest {

    @Mock
    private PelangganRepository pelangganRepository;

    private PelangganService pelangganService;
    private Clock fixedClock;

    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(Instant.parse("2026-12-20T05:00:00Z"), ZoneId.of("Asia/Jakarta"));
        pelangganService = new PelangganService(pelangganRepository, fixedClock);
    }

    @Test
    void saveShouldDefaultToMemberAndUseInjectedClockDate() throws ServiceException {
        Pelanggan member = new Pelanggan();
        member.setNama("Budi Santoso");
        member.setNoHp("081234567890");
        when(pelangganRepository.save(any(Pelanggan.class))).thenAnswer(inv -> inv.getArgument(0));

        Pelanggan saved = pelangganService.savePelanggan(member);

        assertEquals(TipePelanggan.MEMBER, saved.getTipePelanggan());
        assertEquals(LocalDate.of(2026, 12, 20), saved.getTanggalDaftar());
        verify(pelangganRepository).save(member);
    }

    @Test
    void saveMemberShouldRejectPlaceholderPhone() {
        Pelanggan member = new Pelanggan();
        member.setNama("Budi Santoso");
        member.setNoHp("-");
        member.setTipePelanggan(TipePelanggan.MEMBER);

        ServiceException ex = assertThrows(ServiceException.class, () -> pelangganService.savePelanggan(member));
        assertEquals("No HP pelanggan member tidak boleh kosong", ex.getMessage());
    }

    @Test
    void saveNonMemberShouldAllowPlaceholderContact() throws ServiceException {
        Pelanggan tamu = new Pelanggan();
        tamu.setNama("Pemesan Langsung");
        tamu.setTipePelanggan(TipePelanggan.NON_MEMBER);
        when(pelangganRepository.save(any(Pelanggan.class))).thenAnswer(inv -> inv.getArgument(0));

        Pelanggan saved = pelangganService.savePelanggan(tamu);

        assertEquals(TipePelanggan.NON_MEMBER, saved.getTipePelanggan());
        assertEquals("-", saved.getNoHp());
        assertEquals("-", saved.getAlamat());
        verify(pelangganRepository).save(tamu);
    }

    @Test
    void getAllShouldInferLegacyTypeWhenNull() {
        Pelanggan legacyMember = new Pelanggan();
        legacyMember.setId(1L);
        legacyMember.setNama("Budi");
        legacyMember.setNoHp("081234567890");
        legacyMember.setTipePelanggan(null);

        Pelanggan legacyNonMember = new Pelanggan();
        legacyNonMember.setId(2L);
        legacyNonMember.setNama("Tamu");
        legacyNonMember.setNoHp("-");
        legacyNonMember.setTipePelanggan(null);

        when(pelangganRepository.findAll()).thenReturn(List.of(legacyMember, legacyNonMember));

        List<Pelanggan> result = pelangganService.getAllPelanggan();
        assertEquals(TipePelanggan.MEMBER, result.get(0).getTipePelanggan());
        assertEquals(TipePelanggan.NON_MEMBER, result.get(1).getTipePelanggan());
    }

    @Test
    void promoteNonMemberToMemberShouldValidatePhone() throws ServiceException {
        Pelanggan existing = new Pelanggan();
        existing.setId(2L);
        existing.setNama("Tamu");
        existing.setNoHp("-");
        existing.setTipePelanggan(TipePelanggan.NON_MEMBER);

        when(pelangganRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(pelangganRepository.save(any(Pelanggan.class))).thenAnswer(inv -> inv.getArgument(0));

        Pelanggan promoted = new Pelanggan();
        promoted.setNama("Tamu");
        promoted.setNoHp("081299998888");
        promoted.setAlamat("Jl. Melati No. 5");
        promoted.setTipePelanggan(TipePelanggan.MEMBER);

        Pelanggan updated = pelangganService.updatePelanggan(2L, promoted);

        assertEquals(TipePelanggan.MEMBER, updated.getTipePelanggan());
        assertEquals("081299998888", updated.getNoHp());
        verify(pelangganRepository).save(existing);
    }
}
