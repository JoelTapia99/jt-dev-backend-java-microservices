package com.ms.customer.service.feature.customer.api.controller;

import com.ms.customer.service.feature.customer.api.mapper.CustomerApiMapper;
import com.ms.customer.service.feature.customer.application.dto.CustomerResult;
import com.ms.customer.service.feature.customer.application.dto.CreateCustomerCommand;
import com.ms.customer.service.feature.customer.application.service.CustomerService;
import com.ms.customer.service.feature.customer.domain.enums.Gender;
import com.ms.customer.service.shared.api.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CustomerControllerTest {

    private MockMvc mockMvc;
    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = mock(CustomerService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new CustomerController(
                        customerService, new CustomerApiMapper()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldCreateCustomerAndReturn201WithoutPasswordFields() throws Exception {
        UUID customerId = UUID.randomUUID();
        CustomerResult result = new CustomerResult(
                customerId, "Jose Lema", Gender.MALE, 30,
                "1712345678", "Otavalo", "098254785", true);
        when(customerService.create(any(CreateCustomerCommand.class))).thenReturn(result);

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Jose Lema",
                                  "gender":"MALE",
                                  "age":30,
                                  "identification":"1712345678",
                                  "address":"Otavalo",
                                  "phone":"098254785",
                                  "password":"secret",
                                  "active":true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/clientes/" + customerId))
                .andExpect(jsonPath("$.customerId").value(customerId.toString()))
                .andExpect(jsonPath("$.name").value("Jose Lema"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        verify(customerService).create(any(CreateCustomerCommand.class));
    }

    @Test
    void shouldReturn400ForMissingRequiredFields() throws Exception {
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(customerService);
    }

    @Test
    void shouldReturn400ForInvalidUUID() throws Exception {
        mockMvc.perform(get("/clientes/not-a-uuid"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(customerService);
    }
}
