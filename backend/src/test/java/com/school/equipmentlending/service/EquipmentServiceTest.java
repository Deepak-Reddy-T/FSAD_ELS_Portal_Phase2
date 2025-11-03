package com.school.equipmentlending.service;

import com.school.equipmentlending.model.Equipment;
import com.school.equipmentlending.repository.EquipmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipmentServiceTest {

    @Mock
    private EquipmentRepository equipmentRepository;

    @InjectMocks
    private EquipmentService equipmentService;

    @BeforeEach
    void setUp() {
        // No global stubbing to avoid UnnecessaryStubbingException
    }

    private Equipment existingEquipment(int totalQty, int availableQty) {
        Equipment e = new Equipment("Old Name", "Old Cat", "Good", totalQty, "Old desc");
        e.setAvailableQuantity(availableQty);
        return e;
    }

    private Equipment details(int totalQty) {
        return new Equipment("New Name", "New Cat", "Excellent", totalQty, "New desc");
    }

    @Test
    void updateEquipment_increaseQuantity_adjustsAvailableUp() {
        Long id = 1L;
        Equipment existing = existingEquipment(10, 5); // 5 available out of 10
        when(equipmentRepository.findById(id)).thenReturn(Optional.of(existing));
        when(equipmentRepository.save(any(Equipment.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipment input = details(13); // +3

        Equipment updated = equipmentService.updateEquipment(id, input);

        assertEquals(13, updated.getQuantity());
        assertEquals(8, updated.getAvailableQuantity()); // 5 + 3
        assertEquals("New Name", updated.getName());
        assertEquals("New Cat", updated.getCategory());
        assertEquals("Excellent", updated.getCondition());
        assertEquals("New desc", updated.getDescription());
    }

    @Test
    void updateEquipment_decreaseQuantity_adjustsAvailableDown() {
        Long id = 1L;
        Equipment existing = existingEquipment(10, 5); // 5 available out of 10
        when(equipmentRepository.findById(id)).thenReturn(Optional.of(existing));
        when(equipmentRepository.save(any(Equipment.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipment input = details(7); // -3

        Equipment updated = equipmentService.updateEquipment(id, input);

        assertEquals(7, updated.getQuantity());
        assertEquals(2, updated.getAvailableQuantity()); // 5 - 3
    }

    @Test
    void updateEquipment_notFound_throws() {
        when(equipmentRepository.findById(99L)).thenReturn(Optional.empty());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> equipmentService.updateEquipment(99L, details(10)));
        assertTrue(ex.getMessage().toLowerCase().contains("not found"));
    }

    @Test
    void deleteEquipment_found_deletes() {
        Long id = 1L;
        Equipment existing = existingEquipment(10, 5);
        when(equipmentRepository.findById(id)).thenReturn(Optional.of(existing));

        equipmentService.deleteEquipment(id);

        verify(equipmentRepository, times(1)).delete(existing);
    }

    @Test
    void deleteEquipment_notFound_throws() {
        when(equipmentRepository.findById(42L)).thenReturn(Optional.empty());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> equipmentService.deleteEquipment(42L));
        assertTrue(ex.getMessage().toLowerCase().contains("not found"));
    }

    @Test
    void updateAvailableQuantity_withinBounds_succeeds() {
        Long id = 1L;
        Equipment existing = existingEquipment(10, 5);
        when(equipmentRepository.findById(id)).thenReturn(Optional.of(existing));

        equipmentService.updateAvailableQuantity(id, +3); // 5 -> 8

        ArgumentCaptor<Equipment> captor = ArgumentCaptor.forClass(Equipment.class);
        verify(equipmentRepository).save(captor.capture());
        Equipment saved = captor.getValue();
        assertEquals(8, saved.getAvailableQuantity());
        assertEquals(10, saved.getQuantity());
    }

    @Test
    void updateAvailableQuantity_negativeBeyondZero_throws() {
        Long id = 1L;
        Equipment existing = existingEquipment(10, 2);
        when(equipmentRepository.findById(id)).thenReturn(Optional.of(existing));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> equipmentService.updateAvailableQuantity(id, -3));
        assertTrue(ex.getMessage().toLowerCase().contains("invalid"));
        verify(equipmentRepository, never()).save(any());
    }

    @Test
    void updateAvailableQuantity_exceedTotal_throws() {
        Long id = 1L;
        Equipment existing = existingEquipment(10, 9);
        when(equipmentRepository.findById(id)).thenReturn(Optional.of(existing));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> equipmentService.updateAvailableQuantity(id, +5));
        assertTrue(ex.getMessage().toLowerCase().contains("invalid"));
        verify(equipmentRepository, never()).save(any());
    }
}
