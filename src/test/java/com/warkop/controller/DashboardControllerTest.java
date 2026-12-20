package com.warkop.controller;

import com.warkop.dto.DashboardSummaryResponse;
import com.warkop.exception.GlobalExceptionHandler;
import com.warkop.service.DashboardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {

    @Mock
    private DashboardService dashboardService;

    @InjectMocks
    private DashboardController dashboardController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(dashboardController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getSummaryShouldReturnAggregatedMetrics() throws Exception {
        DashboardSummaryResponse summary = new DashboardSummaryResponse(
                8, 5, 5, 0, 4, 5, 5, 6, new BigDecimal("136000.00"),
                new BigDecimal("64000.00"), new BigDecimal("72000.00"),
                new BigDecimal("136000.00"), new BigDecimal("130000.00"), 4, 47, 53,
                List.of(), List.of()
        );
        when(dashboardService.getSummary()).thenReturn(summary);

        mockMvc.perform(get("/api/v1/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status.responseCode").value(200))
                .andExpect(jsonPath("$.data.totalOmzet").value(136000.0))
                .andExpect(jsonPath("$.data.totalBelumLunas").value(130000.0))
                .andExpect(jsonPath("$.data.countBelumLunas").value(4));
    }
}
