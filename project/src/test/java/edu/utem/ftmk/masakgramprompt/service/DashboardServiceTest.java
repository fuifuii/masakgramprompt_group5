package edu.utem.ftmk.masakgramprompt.service;

import edu.utem.ftmk.masakgramprompt.dto.DashboardSummary;
import edu.utem.ftmk.masakgramprompt.dto.PaginatedResponse;
import edu.utem.ftmk.masakgramprompt.dto.HallucinationReport;
import edu.utem.ftmk.masakgramprompt.dto.PerformanceMatrixRow;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DashboardServiceTest {

    @Autowired
    private DashboardService dashboardService;

    @Test
    void testGetSummary() {
        DashboardSummary summary = dashboardService.getSummary();
        assertNotNull(summary);
        assertTrue(summary.getTotalExperiments() >= 0);
        assertTrue(summary.getTotalReels() >= 0);
        assertTrue(summary.getTranscriptsTotal() >= 0);
        assertTrue(summary.getTranscriptsProcessed() >= 0);
    }

    @Test
    void testGetPerformanceMatrix() {
        List<PerformanceMatrixRow> matrix = dashboardService.getPerformanceMatrix();
        assertNotNull(matrix);
    }

    @Test
    void testGetHallucinationReport() {
        HallucinationReport report = dashboardService.getHallucinationReport();
        assertNotNull(report);
        assertNotNull(report.getByModel());
        assertNotNull(report.getByReel());
        assertNotNull(report.getByCombination());
    }

    @Test
    void testGetExperimentListPaged() {
        PaginatedResponse<?> paged = dashboardService.getExperimentListPaged(0, 10);
        assertNotNull(paged);
        assertTrue(paged.getSize() <= 10);
        assertTrue(paged.getTotalPages() >= 0);
    }
}