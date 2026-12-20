package com.warkop.frontend;

import com.warkop.frontend.model.DashboardSummary;
import com.warkop.frontend.model.Karyawan;
import com.warkop.frontend.model.Menu;
import com.warkop.frontend.model.Pelanggan;
import com.warkop.frontend.model.Pembayaran;
import com.warkop.frontend.model.PembayaranSummary;
import com.warkop.frontend.model.PesananDineIn;
import com.warkop.frontend.model.PesananDineInDetail;
import com.warkop.frontend.model.PesananTakeaway;
import com.warkop.frontend.model.PesananTakeawayDetail;
import com.warkop.frontend.process.DashboardProcess;
import com.warkop.frontend.process.KaryawanProcess;
import com.warkop.frontend.process.MenuProcess;
import com.warkop.frontend.process.PelangganProcess;
import com.warkop.frontend.process.PembayaranProcess;
import com.warkop.frontend.process.PesananDineInProcess;
import com.warkop.frontend.process.PesananTakeawayProcess;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FrontendViewRenderTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DashboardProcess dashboardProcess;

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

    @MockBean
    private PembayaranProcess pembayaranProcess;

    private Menu menu;
    private Pelanggan pelangganMember;
    private Pelanggan pelangganNonMember;
    private Karyawan karyawan;
    private PesananDineIn dineIn;
    private PesananTakeaway takeaway;
    private Pembayaran pembayaran;
    private DashboardSummary dashboardSummary;
    private PembayaranSummary pembayaranSummary;

    @BeforeEach
    void setUp() throws Exception {
        menu = new Menu();
        menu.setId(1L);
        menu.setNama("Kopi Hitam");
        menu.setKategori("Kopi");
        menu.setHarga(new BigDecimal("6000.00"));
        menu.setStok(50);

        pelangganMember = new Pelanggan();
        pelangganMember.setId(1L);
        pelangganMember.setNama("Budi Santoso");
        pelangganMember.setNoHp("081234567890");
        pelangganMember.setAlamat("Jakarta");
        pelangganMember.setTanggalDaftar(LocalDate.of(2026, 12, 18));
        pelangganMember.setTipePelanggan(Pelanggan.TIPE_MEMBER);

        pelangganNonMember = new Pelanggan();
        pelangganNonMember.setId(2L);
        pelangganNonMember.setNama("Agus Pemesan");
        pelangganNonMember.setNoHp("-");
        pelangganNonMember.setAlamat("-");
        pelangganNonMember.setTanggalDaftar(LocalDate.of(2026, 12, 19));
        pelangganNonMember.setTipePelanggan(Pelanggan.TIPE_NON_MEMBER);

        karyawan = new Karyawan();
        karyawan.setId(1L);
        karyawan.setNama("Andi Pratama");
        karyawan.setJabatan("Barista");
        karyawan.setNoHp("081345678901");
        karyawan.setGaji(new BigDecimal("3200000.00"));

        dineIn = new PesananDineIn();
        dineIn.setId(1L);
        dineIn.setNomorPesanan("DI-18122026-1001");
        dineIn.setTanggalPesanan(LocalDate.of(2026, 12, 18));
        dineIn.setPelanggan(pelangganMember);
        dineIn.setKaryawan(karyawan);
        dineIn.setMenu(menu);
        dineIn.setNomorMeja("Meja 01");
        dineIn.setJumlah(2);
        dineIn.setTotalHarga(new BigDecimal("12000.00"));
        dineIn.setCatatan("Gula sedikit");
        dineIn.setDetails(List.of(new PesananDineInDetail(menu, 2, new BigDecimal("12000.00"))));

        takeaway = new PesananTakeaway();
        takeaway.setId(1L);
        takeaway.setNomorPesanan("TA-18122026-2001");
        takeaway.setTanggalPesanan(LocalDate.of(2026, 12, 18));
        takeaway.setPelanggan(pelangganNonMember);
        takeaway.setKaryawan(karyawan);
        takeaway.setMenu(menu);
        takeaway.setMetodeAmbil("GoFood");
        takeaway.setJumlah(3);
        takeaway.setTotalHarga(new BigDecimal("18000.00"));
        takeaway.setCatatan("Bungkus pisah");
        takeaway.setDetails(List.of(new PesananTakeawayDetail(menu, 3, new BigDecimal("18000.00"))));

        pembayaran = new Pembayaran();
        pembayaran.setId(1L);
        pembayaran.setKodePembayaran("PAY-19122026-3001");
        pembayaran.setJenisPesanan("DINE_IN");
        pembayaran.setPesananId(1L);
        pembayaran.setNomorPesanan("DI-18122026-1001");
        pembayaran.setNamaPelanggan("Budi Santoso");
        pembayaran.setNamaKasir("Andi Pratama");
        pembayaran.setMetodePembayaran("TUNAI");
        pembayaran.setTotalTagihan(new BigDecimal("12000.00"));
        pembayaran.setUangBayar(new BigDecimal("20000.00"));
        pembayaran.setKembalian(new BigDecimal("8000.00"));
        pembayaran.setStatus("BERHASIL");
        pembayaran.setWaktuBayar(LocalDateTime.of(2026, 12, 19, 15, 0));

        dashboardSummary = new DashboardSummary();
        dashboardSummary.setTotalMenu(1);
        dashboardSummary.setTotalPelanggan(2);
        dashboardSummary.setTotalPelangganMember(1);
        dashboardSummary.setTotalPelangganNonMember(1);
        dashboardSummary.setTotalKaryawan(1);
        dashboardSummary.setTotalDineIn(1);
        dashboardSummary.setTotalTakeaway(1);
        dashboardSummary.setTotalPembayaran(1);
        dashboardSummary.setTotalTerbayar(new BigDecimal("12000.00"));
        dashboardSummary.setOmzetDineIn(new BigDecimal("12000.00"));
        dashboardSummary.setOmzetTakeaway(BigDecimal.ZERO);
        dashboardSummary.setTotalOmzet(new BigDecimal("12000.00"));
        dashboardSummary.setTotalBelumLunas(new BigDecimal("18000.00"));
        dashboardSummary.setCountBelumLunas(1);
        dashboardSummary.setDineInPct(100);
        dashboardSummary.setTakeawayPct(0);
        dashboardSummary.setRecentDineIn(List.of(dineIn));
        dashboardSummary.setRecentTakeaway(List.of(takeaway));

        pembayaranSummary = new PembayaranSummary();
        pembayaranSummary.setTotalCount(1);
        pembayaranSummary.setCountTunai(1);
        pembayaranSummary.setTotalSemua(new BigDecimal("12000.00"));
        pembayaranSummary.setTotalTunai(new BigDecimal("12000.00"));

        when(dashboardProcess.getSummary()).thenReturn(dashboardSummary);
        when(menuProcess.getAllMenu()).thenReturn(List.of(menu));
        when(menuProcess.getMenuById(1L)).thenReturn(menu);
        when(pelangganProcess.getAllPelanggan()).thenReturn(List.of(pelangganMember, pelangganNonMember));
        when(pelangganProcess.findByNama("Budi Santoso")).thenReturn(List.of(pelangganMember));
        when(pelangganProcess.getPelangganById(1L)).thenReturn(pelangganMember);
        when(pelangganProcess.getPelangganById(2L)).thenReturn(pelangganNonMember);
        when(karyawanProcess.getAllKaryawan()).thenReturn(List.of(karyawan));
        when(karyawanProcess.getKaryawanById(1L)).thenReturn(karyawan);
        when(pesananDineInProcess.getAllPesananDineIn()).thenReturn(List.of(dineIn));
        when(pesananDineInProcess.getPesananDineInById(1L)).thenReturn(dineIn);
        when(pesananTakeawayProcess.getAllPesananTakeaway()).thenReturn(List.of(takeaway));
        when(pesananTakeawayProcess.getPesananTakeawayById(1L)).thenReturn(takeaway);
        when(pembayaranProcess.getPembayaranByMetode(any())).thenReturn(List.of(pembayaran));
        when(pembayaranProcess.getSummary()).thenReturn(pembayaranSummary);
        when(pembayaranProcess.getPembayaranById(1L)).thenReturn(pembayaran);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void allPagesShouldRenderSuccessfully() throws Exception {
        String[] urls = {
                "/",
                "/menu/", "/menu/add", "/menu/detail?id=1", "/menu/update?id=1",
                "/pelanggan/", "/pelanggan/?tab=non-member", "/pelanggan/add",
                "/pelanggan/detail?id=1", "/pelanggan/detail?id=2",
                "/pelanggan/update?id=1", "/pelanggan/update?id=2&promote=true",
                "/karyawan/", "/karyawan/add", "/karyawan/detail?id=1", "/karyawan/update?id=1",
                "/pesanan-dine-in/", "/pesanan-dine-in/add", "/pesanan-dine-in/detail?id=1", "/pesanan-dine-in/update?id=1", "/pesanan-dine-in/struk?id=1",
                "/pesanan-takeaway/", "/pesanan-takeaway/add", "/pesanan-takeaway/detail?id=1", "/pesanan-takeaway/update?id=1", "/pesanan-takeaway/struk?id=1",
                "/pembayaran/", "/pembayaran/?metode=TUNAI", "/pembayaran/detail?id=1"
        };

        for (String url : urls) {
            mockMvc.perform(get(url)).andExpect(status().isOk());
        }
    }

    @Test
    @WithMockUser(username = "kasir", roles = {"KASIR"})
    void addDineInShouldSaveAllCartItemsWithLunasAndCreateNonMember() throws Exception {
        Pelanggan created = new Pelanggan();
        created.setId(9L);
        created.setNama("Riko Baru");
        created.setNoHp("-");
        created.setTipePelanggan(Pelanggan.TIPE_NON_MEMBER);

        when(pelangganProcess.findByNama("Riko Baru")).thenReturn(List.of());
        when(pelangganProcess.createPelanggan(any(Pelanggan.class))).thenReturn(created);

        mockMvc.perform(post("/pesanan-dine-in/add")
                        .with(csrf())
                        .param("pelangganNama", "Riko Baru")
                        .param("karyawan.id", "1")
                        .param("nomorMeja", "Meja 09")
                        .param("cartItems", "[{\"menuId\":1,\"jumlah\":2},{\"menuId\":2,\"jumlah\":3}]"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/pesanan-dine-in/"));

        ArgumentCaptor<Pelanggan> pelangganCaptor = ArgumentCaptor.forClass(Pelanggan.class);
        verify(pelangganProcess).createPelanggan(pelangganCaptor.capture());
        assertEquals(Pelanggan.TIPE_NON_MEMBER, pelangganCaptor.getValue().getTipePelanggan());

        ArgumentCaptor<PesananDineIn> orderCaptor = ArgumentCaptor.forClass(PesananDineIn.class);
        verify(pesananDineInProcess).savePesananDineIn(orderCaptor.capture());
        PesananDineIn saved = orderCaptor.getValue();
        assertEquals(9L, saved.getPelanggan().getId());
        assertEquals("LUNAS", saved.getStatusPembayaran());
        assertEquals(2, saved.getDetails().size());
        assertEquals(5, saved.getJumlah());
        assertEquals(2, saved.getDetails().get(0).getJumlah());
        assertEquals(3, saved.getDetails().get(1).getJumlah());
    }

    @Test
    @WithMockUser(username = "kasir", roles = {"KASIR"})
    void addPelangganShouldAlwaysSaveAsMember() throws Exception {
        mockMvc.perform(post("/pelanggan/add")
                        .with(csrf())
                        .param("nama", "Member Baru")
                        .param("noHp", "081200001111")
                        .param("alamat", "Jl. Merdeka 1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/pelanggan/"));

        ArgumentCaptor<Pelanggan> captor = ArgumentCaptor.forClass(Pelanggan.class);
        verify(pelangganProcess).savePelanggan(captor.capture());
        assertEquals(Pelanggan.TIPE_MEMBER, captor.getValue().getTipePelanggan());
    }

    @Test
    @WithMockUser(username = "kasir", roles = {"KASIR"})
    void bayarEndpointsShouldCallProcessAndRedirect() throws Exception {
        mockMvc.perform(post("/pesanan-dine-in/bayar")
                        .with(csrf())
                        .param("id", "1")
                        .param("redirectTo", "/pesanan-dine-in/struk?id=1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/pesanan-dine-in/struk?id=1"));
        verify(pesananDineInProcess).bayarPesananDineIn(1L);

        mockMvc.perform(post("/pesanan-takeaway/bayar")
                        .with(csrf())
                        .param("id", "1")
                        .param("metodePembayaran", "TUNAI")
                        .param("uangBayar", "20000")
                        .param("redirectTo", "/pesanan-takeaway/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/pesanan-takeaway/"));
        verify(pesananTakeawayProcess).bayarPesananTakeaway(1L, "TUNAI", new BigDecimal("20000"));
    }

    @Test
    @WithMockUser(username = "kasir", roles = {"KASIR"})
    void addDineInWithBayarNantiShouldSaveBelumLunas() throws Exception {
        mockMvc.perform(post("/pesanan-dine-in/add")
                        .with(csrf())
                        .param("pelangganNama", "Budi Santoso")
                        .param("karyawan.id", "1")
                        .param("nomorMeja", "Meja 10")
                        .param("metodePembayaran", "BAYAR_NANTI")
                        .param("cartItems", "[{\"menuId\":1,\"jumlah\":2}]"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/pesanan-dine-in/"));

        ArgumentCaptor<PesananDineIn> captor = ArgumentCaptor.forClass(PesananDineIn.class);
        verify(pesananDineInProcess).savePesananDineIn(captor.capture());
        assertEquals("BELUM_LUNAS", captor.getValue().getStatusPembayaran());
    }

    @Test
    @WithMockUser(username = "kasir", roles = {"KASIR"})
    void showEditFormShouldRedirectWhenOrderAlreadyLunas() throws Exception {
        dineIn.setStatusPembayaran("LUNAS");
        takeaway.setStatusPembayaran("LUNAS");

        mockMvc.perform(get("/pesanan-dine-in/update").param("id", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/pesanan-dine-in/"));

        mockMvc.perform(get("/pesanan-takeaway/update").param("id", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/pesanan-takeaway/"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void dashboardShouldRenderAggregatedSummaryFromBackend() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Content-Security-Policy"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(model().attribute("omzetDineIn", new BigDecimal("12000.00")))
                .andExpect(model().attribute("omzetTakeaway", BigDecimal.ZERO))
                .andExpect(model().attribute("totalOmzet", new BigDecimal("12000.00")))
                .andExpect(model().attribute("totalBelumLunas", new BigDecimal("18000.00")))
                .andExpect(model().attribute("countBelumLunas", 1L));
        verify(dashboardProcess).getSummary();
    }

    @Test
    void unauthenticatedUserShouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Content-Security-Policy"));
    }

    @Test
    @WithMockUser(username = "kasir", roles = {"KASIR"})
    void postWithoutCsrfTokenShouldBeForbidden() throws Exception {
        mockMvc.perform(post("/pelanggan/add")
                        .param("nama", "Tanpa CSRF"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "kasir", roles = {"KASIR"})
    void kasirShouldBeForbiddenFromAdminOnlyRoutes() throws Exception {
        mockMvc.perform(get("/karyawan/"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/menu/add"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/arc/data/code-graph.json"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "dapur", roles = {"DAPUR"})
    void dapurShouldBeForbiddenFromPembayaranAndOrderMutation() throws Exception {
        mockMvc.perform(get("/pembayaran/"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/pesanan-dine-in/add"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/pesanan-dine-in/"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void internalArcEndpointShouldBeDeniedEvenForAdmin() throws Exception {
        mockMvc.perform(get("/arc/data/code-graph.json"))
                .andExpect(status().isForbidden());
    }
}
