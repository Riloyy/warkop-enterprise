package com.warkop.frontend;

import com.warkop.frontend.model.Karyawan;
import com.warkop.frontend.model.Menu;
import com.warkop.frontend.model.Pelanggan;
import com.warkop.frontend.model.PesananDineIn;
import com.warkop.frontend.model.PesananTakeaway;
import com.warkop.frontend.process.KaryawanProcess;
import com.warkop.frontend.process.MenuProcess;
import com.warkop.frontend.process.PelangganProcess;
import com.warkop.frontend.process.PesananDineInProcess;
import com.warkop.frontend.process.PesananTakeawayProcess;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FrontendViewRenderTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MenuProcess menuProcess;

    @MockBean
    private PelangganProcess pelangganProcess;

    @MockBean
    private KaryawanProcess karyawanProcess;

    @MockBean
    private PesananDineInProcess pesananDineInProcess;

    @MockBean
    private PesananTakeawayProcess pesananTakeawayProcess;

    private Menu menu;
    private Pelanggan pelanggan;
    private Karyawan karyawan;
    private PesananDineIn dineIn;
    private PesananTakeaway takeaway;

    @BeforeEach
    void setUp() throws Exception {
        menu = new Menu();
        menu.setId(1L);
        menu.setNama("Kopi Hitam");
        menu.setKategori("Kopi");
        menu.setHarga(6000.0);
        menu.setStok(50);

        pelanggan = new Pelanggan();
        pelanggan.setId(1L);
        pelanggan.setNama("Budi Santoso");
        pelanggan.setNoHp("081234567890");
        pelanggan.setAlamat("Jakarta");
        pelanggan.setTanggalDaftar(LocalDate.of(2026, 12, 18));

        karyawan = new Karyawan();
        karyawan.setId(1L);
        karyawan.setNama("Andi Pratama");
        karyawan.setJabatan("Barista");
        karyawan.setNoHp("081345678901");
        karyawan.setGaji(3200000.0);

        dineIn = new PesananDineIn();
        dineIn.setId(1L);
        dineIn.setNomorPesanan("DI-18122026-1001");
        dineIn.setTanggalPesanan(LocalDate.of(2026, 12, 18));
        dineIn.setPelanggan(pelanggan);
        dineIn.setKaryawan(karyawan);
        dineIn.setMenu(menu);
        dineIn.setNomorMeja("Meja 01");
        dineIn.setJumlah(2);
        dineIn.setTotalHarga(12000.0);
        dineIn.setCatatan("Gula sedikit");

        takeaway = new PesananTakeaway();
        takeaway.setId(1L);
        takeaway.setNomorPesanan("TA-18122026-2001");
        takeaway.setTanggalPesanan(LocalDate.of(2026, 12, 18));
        takeaway.setPelanggan(pelanggan);
        takeaway.setKaryawan(karyawan);
        takeaway.setMenu(menu);
        takeaway.setMetodeAmbil("GoFood");
        takeaway.setJumlah(3);
        takeaway.setTotalHarga(18000.0);
        takeaway.setCatatan("Bungkus pisah");

        when(menuProcess.getAllMenu()).thenReturn(List.of(menu));
        when(menuProcess.getMenuById(1L)).thenReturn(menu);
        when(pelangganProcess.getAllPelanggan()).thenReturn(List.of(pelanggan));
        when(pelangganProcess.getPelangganById(1L)).thenReturn(pelanggan);
        when(karyawanProcess.getAllKaryawan()).thenReturn(List.of(karyawan));
        when(karyawanProcess.getKaryawanById(1L)).thenReturn(karyawan);
        when(pesananDineInProcess.getAllPesananDineIn()).thenReturn(List.of(dineIn));
        when(pesananDineInProcess.getPesananDineInById(1L)).thenReturn(dineIn);
        when(pesananTakeawayProcess.getAllPesananTakeaway()).thenReturn(List.of(takeaway));
        when(pesananTakeawayProcess.getPesananTakeawayById(1L)).thenReturn(takeaway);
    }

    @Test
    void allPagesShouldRenderSuccessfully() throws Exception {
        String[] urls = {
                "/",
                "/menu/", "/menu/add", "/menu/detail?id=1", "/menu/update?id=1",
                "/pelanggan/", "/pelanggan/add", "/pelanggan/detail?id=1", "/pelanggan/update?id=1",
                "/karyawan/", "/karyawan/add", "/karyawan/detail?id=1", "/karyawan/update?id=1",
                "/pesanan-dine-in/", "/pesanan-dine-in/add", "/pesanan-dine-in/detail?id=1", "/pesanan-dine-in/update?id=1", "/pesanan-dine-in/struk?id=1",
                "/pesanan-takeaway/", "/pesanan-takeaway/add", "/pesanan-takeaway/detail?id=1", "/pesanan-takeaway/update?id=1", "/pesanan-takeaway/struk?id=1"
        };

        for (String url : urls) {
            mockMvc.perform(get(url)).andExpect(status().isOk());
        }
    }

    @Test
    void bayarEndpointsShouldCallProcessAndRedirect() throws Exception {
        mockMvc.perform(post("/pesanan-dine-in/bayar")
                        .param("id", "1")
                        .param("redirectTo", "/pesanan-dine-in/struk?id=1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/pesanan-dine-in/struk?id=1"));
        verify(pesananDineInProcess).bayarPesananDineIn(1L);

        mockMvc.perform(post("/pesanan-takeaway/bayar")
                        .param("id", "1")
                        .param("redirectTo", "/pesanan-takeaway/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/pesanan-takeaway/"));
        verify(pesananTakeawayProcess).bayarPesananTakeaway(1L);
    }
}
