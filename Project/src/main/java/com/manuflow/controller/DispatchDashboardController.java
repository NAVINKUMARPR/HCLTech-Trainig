package com.manuflow.controller;

import com.manuflow.dto.DashboardDtos.CreateDispatchRequest;
import com.manuflow.dto.DashboardDtos.DispatchResponse;
import com.manuflow.dto.DashboardDtos.OeeDashboardResponse;
import com.manuflow.model.AuditLog;
import com.manuflow.service.DashboardService;
import com.manuflow.service.DispatchService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class DispatchDashboardController {

    private final DispatchService dispatchService;
    private final DashboardService dashboardService;

    public DispatchDashboardController(DispatchService dispatchService, DashboardService dashboardService) {
        this.dispatchService = dispatchService;
        this.dashboardService = dashboardService;
    }

    @PostMapping("/dispatches")
    public ResponseEntity<DispatchResponse> createDispatch(@Valid @RequestBody CreateDispatchRequest request) {
        DispatchResponse created = dispatchService.createDispatch(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.dispatchId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/orders/{customerOrderId}/dispatches")
    public List<DispatchResponse> listDispatches(@PathVariable Long customerOrderId) {
        return dispatchService.listByCustomerOrder(customerOrderId);
    }

    @GetMapping("/dashboard/oee")
    public OeeDashboardResponse getOeeDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate end = to != null ? to : LocalDate.now();
        LocalDate start = from != null ? from : end.minusDays(30);
        return dashboardService.getOeeDashboard(start, end);
    }

    @GetMapping(value = "/dashboard/oee/export", produces = "text/csv")
    public ResponseEntity<String> exportOeeCsv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate end = to != null ? to : LocalDate.now();
        LocalDate start = from != null ? from : end.minusDays(30);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(dashboardService.exportOeeCsv(start, end));
    }

    @GetMapping("/audit-logs")
    public List<AuditLog> listAuditLogs() {
        return dashboardService.listAuditLogs();
    }
}
