package com.school.equipmentlending.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.equipmentlending.dto.BorrowRequestDto;
import com.school.equipmentlending.exception.GlobalExceptionHandler;
import com.school.equipmentlending.model.BorrowRequest;
import com.school.equipmentlending.model.Equipment;
import com.school.equipmentlending.model.RequestStatus;
import com.school.equipmentlending.model.Role;
import com.school.equipmentlending.model.User;
import com.school.equipmentlending.service.BorrowRequestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BorrowRequestControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks private BorrowRequestController borrowRequestController;
    @Mock private BorrowRequestService borrowRequestService;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(borrowRequestController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createBorrowRequest_returnsRequest() throws Exception {
        User u = new User("u","u@e","p","U","Ser", Role.STUDENT);
        Equipment e = new Equipment("Cam","Media","Good",10,"desc");
        BorrowRequest br = new BorrowRequest(u, e, 2, "proj");
        br.setStatus(RequestStatus.PENDING);
        when(borrowRequestService.createBorrowRequest(any(BorrowRequestDto.class))).thenReturn(br);

        BorrowRequestDto dto = new BorrowRequestDto(1L, 2, "proj");
        mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void approve_setsApproved() throws Exception {
        User u = new User("u","u@e","p","U","Ser", Role.STUDENT);
        Equipment e = new Equipment("Cam","Media","Good",10,"desc");
        BorrowRequest br = new BorrowRequest(u, e, 2, "proj");
        br.setStatus(RequestStatus.APPROVED);
        br.setBorrowDate(LocalDateTime.now());
        when(borrowRequestService.approveRequest(100L, "ok")).thenReturn(br);

        mockMvc.perform(put("/api/requests/100/approve")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("ok"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }
}
