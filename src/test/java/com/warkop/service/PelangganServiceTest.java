package com.warkop.service;

import com.warkop.entity.Pelanggan;
import com.warkop.repository.PelangganRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PelangganServiceTest {

    @Mock
    private PelangganRepository pelangganRepository;

    @InjectMocks
    private PelangganService pelangganService;

    @Test
    void saveShouldDefaultToMemberAndRequireValidPhone() throws ServiceException {
        Pelanggan member = new Pelanggan();
        member.setNama("Budi Santoso");
        member.setNoHp("081234567890");

        pelangganService.savePelanggan(member);

        assertEquals(PelangganService.TIPE_MEMBER, member.getTipePelanggan());
        assertNotNull(member.getTanggalDaftar());
        verify(pelangganRepository).save(member);
    }

    @Test
    void saveMemberShouldRejectPlaceholderPhone() {
        Pelanggan member = new Pelanggan();
        member.setNama("Budi Santoso");
        member.setNoHp("-");
        member.setTipePelanggan(PelangganService.TIPE_MEMBER);

        ServiceException ex = assertThrows(ServiceException.class, () -> pelangganService.savePelanggan(member));
        assertEquals("No HP pelanggan member tidak boleh kosong", ex.getMessage());
    }

    @Test
    void saveNonMemberShouldAllowPlaceholderContact() throws ServiceException {
        Pelanggan tamu = new Pelanggan();
        tamu.setNama("Pemesan Langsung");
        tamu.setTipePelanggan(PelangganService.TIPE_NON_MEMBER);

        pelangganService.savePelanggan(tamu);

        assertEquals(PelangganService.TIPE_NON_MEMBER, tamu.getTipePelanggan());
        assertEquals("-", tamu.getNoHp());
        assertEquals("-", tamu.getAlamat());
        verify(pelangganRepository).save(tamu);
    }

    @Test
    void getAllShouldInferLegacyTypeWhenNull() {
        Pelanggan legacyMember = new Pelanggan();
        legacyMember.setId(1L);
        legacyMember.setNama("Budi");
        legacyMember.setNoHp("081234567890");

        Pelanggan legacyNonMember = new Pelanggan();
        legacyNonMember.setId(2L);
        legacyNonMember.setNama("Tamu");
        legacyNonMember.setNoHp("-");

        when(pelangganRepository.findAll()).thenReturn(List.of(legacyMember, legacyNonMember));

        List<Pelanggan> result = pelangganService.getAllPelanggan();
        assertEquals(PelangganService.TIPE_MEMBER, result.get(0).getTipePelanggan());
        assertEquals(PelangganService.TIPE_NON_MEMBER, result.get(1).getTipePelanggan());
    }

    @Test
    void promoteNonMemberToMemberShouldValidatePhone() throws ServiceException {
        Pelanggan existing = new Pelanggan();
        existing.setId(2L);
        existing.setNama("Tamu");
        existing.setNoHp("-");
        existing.setTipePelanggan(PelangganService.TIPE_NON_MEMBER);

        when(pelangganRepository.findById(2L)).thenReturn(Optional.of(existing));

        Pelanggan promoted = new Pelanggan();
        promoted.setNama("Tamu");
        promoted.setNoHp("081299998888");
        promoted.setAlamat("Jl. Melati No. 5");
        promoted.setTipePelanggan(PelangganService.TIPE_MEMBER);

        pelangganService.updatePelanggan(2L, promoted);

        assertEquals(PelangganService.TIPE_MEMBER, promoted.getTipePelanggan());
        verify(pelangganRepository).save(promoted);
    }
}
