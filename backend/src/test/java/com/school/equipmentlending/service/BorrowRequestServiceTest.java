package com.school.equipmentlending.service;

import com.school.equipmentlending.dto.BorrowRequestDto;
import com.school.equipmentlending.model.BorrowRequest;
import com.school.equipmentlending.model.Equipment;
import com.school.equipmentlending.model.RequestStatus;
import com.school.equipmentlending.model.Role;
import com.school.equipmentlending.model.User;
import com.school.equipmentlending.repository.BorrowRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowRequestServiceTest {

    @Mock
    private BorrowRequestRepository borrowRequestRepository;

    @Mock
    private EquipmentService equipmentService;

    @Mock
    private UserService userService;

    @InjectMocks
    private BorrowRequestService borrowRequestService;

    private User studentUser;
    private Equipment camera;

    @BeforeEach
    void setup() {
        studentUser = new User("stud1", "s1@example.com", "pass", "Stu", "Dent", Role.STUDENT);
        camera = new Equipment("Camera", "Media", "Good", 10, "DSLR");
        camera.setAvailableQuantity(8);
    }

    @Test
    void createBorrowRequest_success() {
        when(userService.getCurrentUser()).thenReturn(studentUser);
        when(equipmentService.getEquipmentById(1L)).thenReturn(Optional.of(camera));
        when(borrowRequestRepository.save(any(BorrowRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        BorrowRequestDto dto = new BorrowRequestDto(1L, 3, "Project");
        BorrowRequest saved = borrowRequestService.createBorrowRequest(dto);

        assertEquals(3, saved.getQuantity());
        assertEquals(RequestStatus.PENDING, saved.getStatus());
        assertEquals("Project", saved.getPurpose());
        assertNotNull(saved.getRequestDate());
    }

    @Test
    void createBorrowRequest_insufficient_throws() {
        when(userService.getCurrentUser()).thenReturn(studentUser);
        when(equipmentService.getEquipmentById(1L)).thenReturn(Optional.of(camera));

        BorrowRequestDto dto = new BorrowRequestDto(1L, 20, "Project");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> borrowRequestService.createBorrowRequest(dto));
        assertTrue(ex.getMessage().toLowerCase().contains("insufficient"));
    }

    @Test
    void approveRequest_happyPath_updatesStatusAndQuantity() {
        BorrowRequest req = new BorrowRequest(studentUser, camera, 2, "Proj");
        req.setStatus(RequestStatus.PENDING);

        when(borrowRequestRepository.findById(100L)).thenReturn(Optional.of(req));
        when(borrowRequestRepository.save(any(BorrowRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        BorrowRequest updated = borrowRequestService.approveRequest(100L, "ok");

        assertEquals(RequestStatus.APPROVED, updated.getStatus());
        assertNotNull(updated.getBorrowDate());
        assertEquals("ok", updated.getAdminNotes());

        verify(equipmentService).updateAvailableQuantity(camera.getId(), -2);
        verify(borrowRequestRepository).save(req);
    }

    @Test
    void markAsReturned_happyPath_updatesStatusAndQuantity() {
        BorrowRequest req = new BorrowRequest(studentUser, camera, 2, "Proj");
        req.setStatus(RequestStatus.BORROWED);
        req.setBorrowDate(LocalDateTime.now().minusDays(1));

        when(borrowRequestRepository.findById(200L)).thenReturn(Optional.of(req));
        when(borrowRequestRepository.save(any(BorrowRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        BorrowRequest updated = borrowRequestService.markAsReturned(200L);

        assertEquals(RequestStatus.RETURNED, updated.getStatus());
        assertNotNull(updated.getReturnDate());
        verify(equipmentService).updateAvailableQuantity(camera.getId(), 2);
        verify(borrowRequestRepository).save(req);
    }
}
