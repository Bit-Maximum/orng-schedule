package plugin.orng.schedule.service;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.*;
import java.util.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import org.mockito.*;
import org.mockito.junit.jupiter.*;

import plugin.orng.errors.OrngException;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.repository.*;

@ExtendWith(MockitoExtension.class)
class AbsenceServiceTest {

    @Mock
    private AbsenceRepository absenceRepository;

    @Mock
    private AbsenceTypeRepository absenceTypeRepository;

    @Mock
    private AbsenceMapper absenceMapper;

    @Mock
    private ShiftRepository shiftRepository;

    @InjectMocks
    private AbsenceService absenceService;

    @Test
    void create_shouldThrowBadRequest_whenStartOnAfterEndOn() {
        AbsencesCreateModel model = new AbsencesCreateModel(
            10L,
            1L,
            LocalDate.of(2026, 1, 11),
            LocalDate.of(2026, 1, 10)
        );

        assertThrows(OrngException.class, () -> absenceService.create(model));

        verifyNoInteractions(
            absenceRepository,
            absenceTypeRepository,
            shiftRepository,
            absenceMapper);
    }

    @Test
    void create_shouldThrowBadRequest_whenAbsenceTypeNotFound() {
        AbsencesCreateModel model = new AbsencesCreateModel(
            10L,
            99L,
            LocalDate.of(2026, 1, 10),
            LocalDate.of(2026, 1, 12)
        );

        when(absenceTypeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(OrngException.class, () -> absenceService.create(model));

        verify(absenceTypeRepository).findById(99L);
        verifyNoInteractions(shiftRepository, absenceRepository, absenceMapper);
    }

    @Test
    void create_shouldThrowConflict_whenShiftsExistInRange() {
        AbsencesCreateModel model = new AbsencesCreateModel(
            10L,
            1L,
            LocalDate.of(2026, 1, 10),
            LocalDate.of(2026, 1, 12)
        );

        AbsenceTypeEntity type = mock(AbsenceTypeEntity.class);
        when(absenceTypeRepository.findById(1L)).thenReturn(Optional.of(type));

        ShiftEntity shift = new ShiftEntity();
        shift.setEmployeeId(10L);
        shift.setScheduledOn(LocalDate.of(2026, 1, 11));
        shift.setStartAt(LocalTime.of(9, 0));
        shift.setEndAt(LocalTime.of(18, 0));

        when(shiftRepository.findEmployeeShiftsInRange(10L, model.getStartOn(), model.getEndOn()))
            .thenReturn(List.of(shift));

        assertThrows(OrngException.class, () -> absenceService.create(model));

        verify(shiftRepository).findEmployeeShiftsInRange(
            10L,
            model.getStartOn(),
            model.getEndOn());
        verifyNoInteractions(absenceRepository, absenceMapper);
    }

    @Test
    void create_shouldThrowConflict_whenExistingAbsencesExistInRange() {
        AbsencesCreateModel model = new AbsencesCreateModel(
            10L,
            1L,
            LocalDate.of(2026, 1, 10),
            LocalDate.of(2026, 1, 12)
        );

        AbsenceTypeEntity type = mock(AbsenceTypeEntity.class);
        when(absenceTypeRepository.findById(1L)).thenReturn(Optional.of(type));

        when(shiftRepository.findEmployeeShiftsInRange(10L, model.getStartOn(), model.getEndOn()))
            .thenReturn(List.of());

        AbsenceEntity existing = new AbsenceEntity();
        existing.setId(100L);
        existing.setEmployeeId(10L);
        existing.setAbsentOn(LocalDate.of(2026, 1, 10));

        when(absenceRepository.findEmployeeAbsencesInRange(
            10L,
            model.getStartOn(),
            model.getEndOn()))
            .thenReturn(List.of(existing));

        assertThrows(OrngException.class, () -> absenceService.create(model));

        verify(absenceRepository).findEmployeeAbsencesInRange(
            10L,
            model.getStartOn(),
            model.getEndOn());
        verifyNoInteractions(absenceMapper);
        verify(absenceRepository, never()).saveAll(anyList());
    }

    @Test
    void create_shouldSaveAbsenceForEachDay_whenNoConflicts() {
        AbsencesCreateModel model = new AbsencesCreateModel(
            10L,
            1L,
            LocalDate.of(2026, 1, 10),
            LocalDate.of(2026, 1, 12)
        );

        AbsenceTypeEntity type = mock(AbsenceTypeEntity.class);
        when(absenceTypeRepository.findById(1L)).thenReturn(Optional.of(type));

        when(shiftRepository.findEmployeeShiftsInRange(10L, model.getStartOn(), model.getEndOn()))
            .thenReturn(List.of());

        when(absenceRepository.findEmployeeAbsencesInRange(
            10L,
            model.getStartOn(),
            model.getEndOn()))
            .thenReturn(List.of());

        AbsenceEntity a10 = absenceEntity(10L, LocalDate.of(2026, 1, 10));
        AbsenceEntity a11 = absenceEntity(10L, LocalDate.of(2026, 1, 11));
        AbsenceEntity a12 = absenceEntity(10L, LocalDate.of(2026, 1, 12));

        when(absenceMapper.toEntity(eq(model), eq(LocalDate.of(2026, 1, 10)))).thenReturn(a10);
        when(absenceMapper.toEntity(eq(model), eq(LocalDate.of(2026, 1, 11)))).thenReturn(a11);
        when(absenceMapper.toEntity(eq(model), eq(LocalDate.of(2026, 1, 12)))).thenReturn(a12);

        when(absenceRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        List<AbsenceEntity> result = absenceService.create(model);

        assertEquals(3, result.size());
        assertEquals(LocalDate.of(2026, 1, 10), result.get(0).getAbsentOn());
        assertEquals(LocalDate.of(2026, 1, 11), result.get(1).getAbsentOn());
        assertEquals(LocalDate.of(2026, 1, 12), result.get(2).getAbsentOn());

        assertSame(type, result.get(0).getAbsenceType());
        assertSame(type, result.get(1).getAbsenceType());
        assertSame(type, result.get(2).getAbsenceType());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<AbsenceEntity>> captor = ArgumentCaptor.forClass(List.class);

        verify(absenceRepository).saveAll(captor.capture());
        assertEquals(3, captor.getValue().size());
    }

    @Test
    void delete_shouldThrowNotFound_whenAnyAbsenceMissing() {
        List<Long> ids = List.of(1L, 2L);

        AbsenceEntity found = new AbsenceEntity();
        found.setId(1L);
        found.setDeleted(false);

        when(absenceRepository.findAllById(ids)).thenReturn(List.of(found));

        assertThrows(OrngException.class, () -> absenceService.delete(ids));

        verify(absenceRepository).findAllById(ids);
        verify(absenceRepository, never()).saveAll(anyList());
    }

    @Test
    void delete_shouldThrowGone_whenAnyAlreadyDeleted() {
        List<Long> ids = List.of(1L, 2L);

        AbsenceEntity a1 = new AbsenceEntity();
        a1.setId(1L);
        a1.setDeleted(false);

        AbsenceEntity a2 = new AbsenceEntity();
        a2.setId(2L);
        a2.setDeleted(true);

        when(absenceRepository.findAllById(ids)).thenReturn(List.of(a1, a2));

        assertThrows(OrngException.class, () -> absenceService.delete(ids));

        verify(absenceRepository).findAllById(ids);
        verify(absenceRepository, never()).saveAll(anyList());
        assertFalse(a1.isDeleted(), "Не должен успеть пометить удалённым, т.к. бросаем gone");
    }

    @Test
    void delete_shouldSoftDeleteAll_whenOk() {
        List<Long> ids = List.of(1L, 2L);

        AbsenceEntity a1 = new AbsenceEntity();
        a1.setId(1L);
        a1.setDeleted(false);

        AbsenceEntity a2 = new AbsenceEntity();
        a2.setId(2L);
        a2.setDeleted(false);

        when(absenceRepository.findAllById(ids)).thenReturn(List.of(a1, a2));
        when(absenceRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        absenceService.delete(ids);

        assertTrue(a1.isDeleted());
        assertTrue(a2.isDeleted());

        verify(absenceRepository).saveAll(argThat(iterable -> {
            List<AbsenceEntity> list = new ArrayList<>();
            iterable.forEach(list::add);

            return list.size() == 2
                   && list.stream().allMatch(AbsenceEntity::isDeleted);
        }));
    }

    private static AbsenceEntity absenceEntity(Long employeeId, LocalDate day) {
        AbsenceEntity a = new AbsenceEntity();
        a.setEmployeeId(employeeId);
        a.setAbsentOn(day);
        a.setDeleted(false);
        return a;
    }

}
