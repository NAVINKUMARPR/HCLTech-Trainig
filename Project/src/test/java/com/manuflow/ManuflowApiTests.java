package com.manuflow;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ManuflowApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void simpleLoginAndRegisterWorkflow() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"admin123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.user.role").value("ADMIN"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"wrong"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void productCrudWith201LocationAnd204Delete() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productCode":"PROD-999","productName":"Test Bracket","unitOfMeasure":"UNITS","active":true}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/products/")))
                .andExpect(jsonPath("$.productCode").value("PROD-999"));

        mockMvc.perform(put("/api/v1/products/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productCode":"PROD-999","productName":"Updated Bracket","unitOfMeasure":"PCS","active":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productName").value("Updated Bracket"));

        mockMvc.perform(delete("/api/v1/products/3"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/products/3"))
                .andExpect(status().isNotFound());
    }

    @Test
    void fullOrderToDispatchAndOeeWorkflow() throws Exception {
        // 1. Create Customer Order
        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerReference":"CUST-100",
                                  "productId":1,
                                  "orderedQuantity":100,
                                  "orderDate":"2026-12-10",
                                  "dueDate":"2026-12-25"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));

        // 2. Create Production Order
        mockMvc.perform(post("/api/v1/production-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerOrderId":1,
                                  "plannedQuantity":100,
                                  "priority":1,
                                  "plannedStart":"2026-12-12",
                                  "plannedEnd":"2026-12-20"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.plannedQuantity").value(100));

        // 3. Schedule using @Qualifier("priorityScheduler")
        mockMvc.perform(post("/api/v1/production-orders/schedule").param("policy", "PRIORITY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].policyUsed").value("PRIORITY"));

        // 4. Machine Allocation + Overlap Conflict Check (409)
        mockMvc.perform(post("/api/v1/allocations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productionOrderId":1,
                                  "machineId":1,
                                  "shiftId":1,
                                  "plannedStart":"2026-12-12T06:00:00",
                                  "plannedEnd":"2026-12-12T14:00:00"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/allocations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productionOrderId":1,
                                  "machineId":1,
                                  "shiftId":1,
                                  "plannedStart":"2026-12-12T10:00:00",
                                  "plannedEnd":"2026-12-12T16:00:00"
                                }
                                """))
                .andExpect(status().isConflict());

        // 5. Record Production Entry + Over-plan rejection (409)
        mockMvc.perform(post("/api/v1/shifts/1/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productionOrderId":1,
                                  "machineId":1,
                                  "productionDate":"2026-12-12",
                                  "producedQuantity":80
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/shifts/1/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productionOrderId":1,
                                  "machineId":1,
                                  "productionDate":"2026-12-12",
                                  "producedQuantity":30
                                }
                                """))
                .andExpect(status().isConflict());

        // 6. Material Consumption
        mockMvc.perform(post("/api/v1/material-consumptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productionEntryId":1,
                                  "materialId":1,
                                  "consumedQuantity":25.50
                                }
                                """))
                .andExpect(status().isCreated());

        // 7. Quality Inspection (invalid reconciliation -> 400, valid -> 201)
        mockMvc.perform(post("/api/v1/inspections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productionEntryId":1,
                                  "inspectedQuantity":80,
                                  "acceptedQuantity":70,
                                  "rejectedQuantity":5
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/inspections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productionEntryId":1,
                                  "inspectedQuantity":80,
                                  "acceptedQuantity":76,
                                  "rejectedQuantity":4,
                                  "rejectionReason":"Burr"
                                }
                                """))
                .andExpect(status().isCreated());

        // 8. Dispatch (over-accepted -> 409, valid -> 201)
        mockMvc.perform(post("/api/v1/dispatches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerOrderId":1,"dispatchedQuantity":80}
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/dispatches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerOrderId":1,"dispatchedQuantity":76,"carrierReference":"VAN-12"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.deliveryNoteNumber").exists());

        // 9. Dashboard OEE, CSV Export, Settings, and Actuator
        mockMvc.perform(get("/api/v1/dashboard/oee")
                        .param("from", "2026-12-01")
                        .param("to", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalOrders").value(1));

        mockMvc.perform(get("/api/v1/dashboard/oee/export")
                        .param("from", "2026-12-01")
                        .param("to", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("text/csv")));

        mockMvc.perform(get("/api/v1/settings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.environmentName").value("Test"));

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }
}
