package com.microservice.justanotherapp.controller;

import com.microservice.job.api.dto.ExpenseRequestDto;
import com.microservice.job.api.dto.ExpenseResponseDto;
import com.microservice.job.common.exception.ResourceNotFoundException;
import com.microservice.justanotherapp.config.CorsConfig;
import com.microservice.justanotherapp.service.ExpenseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ExpenseController.class)
@Import(CorsConfig.class)
class ExpenseControllerTest {

    private static final String UI_ORIGIN = "http://localhost:4200";
    private static final String UPDATE_PATH = "/api/expenses/update/6";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExpenseService expenseService;

    @Test
    void rejectsZeroUserIdBeforeCallingService() throws Exception {
        createExpense(0)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("userId must be greater than 0"));

        verifyNoInteractions(expenseService);
    }

    @Test
    void returnsNotFoundForMissingUser() throws Exception {
        when(expenseService.create(any(ExpenseRequestDto.class)))
                .thenThrow(new ResourceNotFoundException("User", "id", 99));

        createExpense(99)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found with id: 99"));
    }

    @Test
    void allowsPatchPreflightFromFrontend() throws Exception {
        mockMvc.perform(options(UPDATE_PATH)
                        .header(HttpHeaders.ORIGIN, UI_ORIGIN)
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "PATCH")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, UI_ORIGIN));
    }

    @Test
    void updatesExpenseFromFrontend() throws Exception {
        when(expenseService.updateExpense(eq(6L), any(ExpenseRequestDto.class)))
                .thenReturn(ExpenseResponseDto.builder().id(6L).build());

        mockMvc.perform(patch(UPDATE_PATH)
                        .header(HttpHeaders.ORIGIN, UI_ORIGIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId":1,"categoryId":1,"amount":4,"expenseDate":"2026-12-28"}
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, UI_ORIGIN))
                .andExpect(jsonPath("$.id").value(6));
    }

    @Test
    void returnsMethodNotAllowedForPutUpdate() throws Exception {
        mockMvc.perform(put(UPDATE_PATH))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string(HttpHeaders.ALLOW, "PATCH"));
    }

    private ResultActions createExpense(long userId) throws Exception {
        return mockMvc.perform(post("/api/expenses/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"userId":%d,"categoryId":1,"amount":1,"expenseDate":"2026-12-28"}
                        """.formatted(userId)));
    }
}
