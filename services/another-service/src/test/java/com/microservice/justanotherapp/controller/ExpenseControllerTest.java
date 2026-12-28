package com.microservice.justanotherapp.controller;

import com.microservice.job.api.dto.ExpenseRequestDto;
import com.microservice.job.common.exception.ResourceNotFoundException;
import com.microservice.justanotherapp.service.ExpenseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ExpenseController.class)
class ExpenseControllerTest {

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

    private ResultActions createExpense(long userId) throws Exception {
        return mockMvc.perform(post("/api/expenses/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"userId":%d,"categoryId":1,"amount":1,"expenseDate":"2026-12-28"}
                        """.formatted(userId)));
    }
}
