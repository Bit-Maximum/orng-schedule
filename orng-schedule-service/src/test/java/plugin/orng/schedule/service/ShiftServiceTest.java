package plugin.orng.schedule.service;

import java.time.*;
import java.util.*;

import org.mockito.*;
import org.mockito.junit.jupiter.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.*;

import plugin.orng.errors.*;
import plugin.orng.notification.*;
import plugin.orng.office.dto.*;
import plugin.orng.schedule.client.*;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.repository.*;

@ExtendWith(MockitoExtension.class)
class ShiftServiceTest {

    @Mock
    private ShiftRepository shiftRepository;

    @Mock
    private AbsenceRepository absenceRepository;

    @Mock
    private ShiftMapper shiftMapper;

    @Mock
    private ScheduleExternalDataService scheduleExternalDataService;

    @Mock
    private NotificationProducer notificationProducer;

    @InjectMocks
    private ShiftService shiftService;

    private static ShiftEntity shiftEntity(
        Long employeeId,
        Long officeId,
        LocalDate day,
        LocalTime startAt,
        LocalTime endAt
    ) {
        ShiftEntity e = new ShiftEntity();
        e.setEmployeeId(employeeId);
        e.setOfficeId(officeId);
        e.setScheduledOn(day);
        e.setStartAt(startAt);
        e.setEndAt(endAt);
        e.setDeleted(false);
        return e;
    }

    private static ShiftEntity shift(Long employeeId, String name) {
        ShiftEntity s = mock(ShiftEntity.class, name);
        when(s.getEmployeeId()).thenReturn(employeeId);
        return s;
    }

    @Test
    void create_shouldThrowBadRequest_whenStartAtNotBeforeEndAt() {
        ShiftsCreateModel model = new ShiftsCreateModel(
            10L,
            20L,
            LocalDate.of(2026, 1, 10),
            LocalDate.of(2026, 1, 10),
            LocalTime.of(10, 0),
            LocalTime.of(10, 0)
        );

        assertThrows(OrngException.class, () -> shiftService.create(model));

        verifyNoInteractions(
            absenceRepository,
            shiftRepository,
            shiftMapper,
            scheduleExternalDataService,
            notificationProducer
        );
    }

    @Test
    void create_shouldThrowBadRequest_whenStartOnAfterEndOn() {
        ShiftsCreateModel model = new ShiftsCreateModel(
            10L,
            20L,
            LocalDate.of(2026, 1, 11),
            LocalDate.of(2026, 1, 10),
            LocalTime.of(9, 0),
            LocalTime.of(18, 0)
        );

        assertThrows(OrngException.class, () -> shiftService.create(model));

        verifyNoInteractions(
            absenceRepository,
            shiftRepository,
            shiftMapper,
            scheduleExternalDataService,
            notificationProducer
        );
    }

    @Test
    void create_shouldThrowBadRequest_whenOfficeDoesNotWorkOnDay() {
        ShiftsCreateModel model = new ShiftsCreateModel(
            10L,
            20L,
            LocalDate.of(2026, 1, 10),
            LocalDate.of(2026, 1, 10),
            LocalTime.of(9, 0),
            LocalTime.of(18, 0)
        );

        when(scheduleExternalDataService.fetchWorkingHoursOrThrow(20L)).thenReturn(List.of(
            new WorkingHoursDto(1, LocalTime.of(9, 0), LocalTime.of(18, 0))
        ));

        assertThrows(OrngException.class, () -> shiftService.create(model));

        verify(scheduleExternalDataService).fetchWorkingHoursOrThrow(20L);
        verifyNoInteractions(absenceRepository, shiftRepository, shiftMapper, notificationProducer);
    }

    @Test
    void create_shouldThrowBadRequest_whenShiftOutsideOfficeHours() {
        ShiftsCreateModel model = new ShiftsCreateModel(
            10L,
            20L,
            LocalDate.of(2026, 1, 10),
            LocalDate.of(2026, 1, 10),
            LocalTime.of(9, 0),
            LocalTime.of(18, 0)
        );

        when(scheduleExternalDataService.fetchWorkingHoursOrThrow(20L)).thenReturn(List.of(
            new WorkingHoursDto(6, LocalTime.of(9, 0), LocalTime.of(17, 0))
        ));

        assertThrows(OrngException.class, () -> shiftService.create(model));

        verify(scheduleExternalDataService).fetchWorkingHoursOrThrow(20L);
        verifyNoInteractions(absenceRepository, shiftRepository, shiftMapper, notificationProducer);
    }

    @Test
    void create_shouldThrowConflict_whenAbsencesExistInRange() {
        ShiftsCreateModel model = new ShiftsCreateModel(
            10L,
            20L,
            LocalDate.of(2026, 1, 10),
            LocalDate.of(2026, 1, 12),
            LocalTime.of(9, 0),
            LocalTime.of(18, 0)
        );

        stubOfficeHoursAllowingShift(model.getOfficeId(), model.getStartOn(), model.getEndOn());

        AbsenceEntity a = new AbsenceEntity();
        a.setEmployeeId(10L);
        a.setAbsentOn(LocalDate.of(2026, 1, 11));

        when(absenceRepository.findEmployeeAbsencesInRange(
            10L,
            model.getStartOn(),
            model.getEndOn()
        )).thenReturn(List.of(a));

        assertThrows(OrngException.class, () -> shiftService.create(model));

        verify(absenceRepository).findEmployeeAbsencesInRange(
            10L,
            model.getStartOn(),
            model.getEndOn()
        );
        verifyNoInteractions(shiftRepository, shiftMapper, notificationProducer);
    }

    @Test
    void create_shouldThrowConflict_whenSameOfficeShiftExistsInAnyDay() {
        ShiftsCreateModel model = new ShiftsCreateModel(
            10L,
            20L,
            LocalDate.of(2026, 1, 10),
            LocalDate.of(2026, 1, 12),
            LocalTime.of(9, 0),
            LocalTime.of(18, 0)
        );

        stubOfficeHoursAllowingShift(model.getOfficeId(), model.getStartOn(), model.getEndOn());

        when(absenceRepository.findEmployeeAbsencesInRange(
            10L,
            model.getStartOn(),
            model.getEndOn()
        )).thenReturn(List.of());

        when(shiftRepository.findEmployeeOfficeShiftDaysInRange(
            10L,
            20L,
            model.getStartOn(),
            model.getEndOn()
        )).thenReturn(List.of(LocalDate.of(2026, 1, 11)));

        when(shiftRepository.findEmployeeOverlappingShiftDaysInRange(
            eq(10L),
            eq(model.getStartOn()),
            eq(model.getEndOn()),
            eq(model.getStartAt()),
            eq(model.getEndAt())
        )).thenReturn(List.of());

        assertThrows(OrngException.class, () -> shiftService.create(model));

        verify(shiftRepository).findEmployeeOfficeShiftDaysInRange(
            10L,
            20L,
            model.getStartOn(),
            model.getEndOn()
        );
        verify(shiftRepository).findEmployeeOverlappingShiftDaysInRange(
            10L, model.getStartOn(), model.getEndOn(), model.getStartAt(), model.getEndAt()
        );
        verify(shiftRepository, never()).saveAll(anyList());
        verifyNoInteractions(shiftMapper, notificationProducer);
        verify(shiftRepository, never()).saveAll(any());
    }

    @Test
    void create_shouldThrowConflict_whenTimeOverlapsWithOtherOfficeShifts() {
        ShiftsCreateModel model = new ShiftsCreateModel(
            10L,
            20L,
            LocalDate.of(2026, 1, 10),
            LocalDate.of(2026, 1, 12),
            LocalTime.of(9, 0),
            LocalTime.of(18, 0)
        );

        stubOfficeHoursAllowingShift(model.getOfficeId(), model.getStartOn(), model.getEndOn());

        when(absenceRepository.findEmployeeAbsencesInRange(
            10L,
            model.getStartOn(),
            model.getEndOn()
        )).thenReturn(List.of());

        when(shiftRepository.findEmployeeOfficeShiftDaysInRange(
            10L,
            20L,
            model.getStartOn(),
            model.getEndOn()
        )).thenReturn(List.of());

        when(shiftRepository.findEmployeeOverlappingShiftDaysInRange(
            eq(10L),
            eq(model.getStartOn()),
            eq(model.getEndOn()),
            eq(model.getStartAt()),
            eq(model.getEndAt())
        )).thenReturn(List.of(LocalDate.of(2026, 1, 10), LocalDate.of(2026, 1, 12)));

        assertThrows(OrngException.class, () -> shiftService.create(model));

        verify(shiftRepository, never()).saveAll(anyList());
        verifyNoInteractions(shiftMapper, notificationProducer);
        verify(shiftRepository, never()).saveAll(any());
    }

    @Test
    void create_shouldSaveShiftForEachDay_whenNoConflicts_andReturnSortedResult() {
        ShiftsCreateModel model = new ShiftsCreateModel(
            10L,
            20L,
            LocalDate.of(2026, 1, 10),
            LocalDate.of(2026, 1, 12),
            LocalTime.of(9, 0),
            LocalTime.of(18, 0)
        );

        stubOfficeHoursAllowingShift(model.getOfficeId(), model.getStartOn(), model.getEndOn());

        when(absenceRepository.findEmployeeAbsencesInRange(
            10L,
            model.getStartOn(),
            model.getEndOn()
        )).thenReturn(List.of());

        when(shiftRepository.findEmployeeOfficeShiftDaysInRange(
            10L,
            20L,
            model.getStartOn(),
            model.getEndOn()
        )).thenReturn(List.of());

        when(shiftRepository.findEmployeeOverlappingShiftDaysInRange(
            10L,
            model.getStartOn(),
            model.getEndOn(),
            model.getStartAt(),
            model.getEndAt()
        )).thenReturn(List.of());

        ShiftEntity e10 = shiftEntity(
            10L,
            20L,
            LocalDate.of(2026, 1, 10),
            LocalTime.of(9, 0),
            LocalTime.of(18, 0)
        );
        ShiftEntity e11 = shiftEntity(
            10L,
            20L,
            LocalDate.of(2026, 1, 11),
            LocalTime.of(9, 0),
            LocalTime.of(18, 0)
        );
        ShiftEntity e12 = shiftEntity(
            10L,
            20L,
            LocalDate.of(2026, 1, 12),
            LocalTime.of(9, 0),
            LocalTime.of(18, 0)
        );

        when(shiftMapper.toEntity(eq(model), eq(LocalDate.of(2026, 1, 10)))).thenReturn(e10);
        when(shiftMapper.toEntity(eq(model), eq(LocalDate.of(2026, 1, 11)))).thenReturn(e11);
        when(shiftMapper.toEntity(eq(model), eq(LocalDate.of(2026, 1, 12)))).thenReturn(e12);

        when(shiftRepository.saveAll(anyList())).thenAnswer(inv -> {
            @SuppressWarnings("unchecked")
            List<ShiftEntity> arg = (List<ShiftEntity>) inv.getArgument(0);
            return List.of(arg.get(2), arg.get(0), arg.get(1));
        });

        List<ShiftEntity> result = shiftService.create(model);

        assertEquals(3, result.size());
        assertEquals(LocalDate.of(2026, 1, 10), result.get(0).getScheduledOn());
        assertEquals(LocalDate.of(2026, 1, 11), result.get(1).getScheduledOn());
        assertEquals(LocalDate.of(2026, 1, 12), result.get(2).getScheduledOn());

        assertEquals(20L, result.get(0).getOfficeId());
        assertEquals(20L, result.get(1).getOfficeId());
        assertEquals(20L, result.get(2).getOfficeId());

        @SuppressWarnings("rawtypes")
        ArgumentCaptor<List> captor = ArgumentCaptor.forClass(List.class);
        verify(shiftRepository).saveAll(captor.capture());
        assertEquals(3, captor.getValue().size());

        verify(notificationProducer).notifyEmployeeScheduleUpdated(
            argThat(dto -> Objects.equals(dto.employeeId(), 10L))
        );
    }

    @Test
    void getShifts_shouldThrowBadRequest_whenFromAfterTo() {
        assertThrows(
            OrngException.class,
            () -> shiftService.getShifts(
                null,
                null,
                LocalDate.of(2026, 1, 12),
                LocalDate.of(2026, 1, 10)
            )
        );

        verifyNoInteractions(
            shiftRepository,
            absenceRepository,
            shiftMapper,
            scheduleExternalDataService,
            notificationProducer
        );
    }

    @Test
    void getShifts_shouldNormalizeEmptyEmployeeIdsToNull_andGroupResult() {
        ShiftEntity e1 = shiftEntity(
            10L,
            1L,
            LocalDate.of(2026, 1, 10),
            LocalTime.of(9, 0),
            LocalTime.of(18, 0)
        );
        ShiftEntity e2 = shiftEntity(
            11L,
            1L,
            LocalDate.of(2026, 1, 10),
            LocalTime.of(9, 0),
            LocalTime.of(18, 0)
        );
        ShiftEntity e3 = shiftEntity(
            10L,
            1L,
            LocalDate.of(2026, 1, 11),
            LocalTime.of(9, 0),
            LocalTime.of(18, 0)
        );

        when(shiftRepository.findByFilters(
            isNull(),
            isNull(),
            isNull(),
            isNull()
        )).thenReturn(List.of(e1, e2, e3));

        List<EmployeeShiftsModel> result = shiftService.getShifts(
            null,
            List.of(),
            null,
            null
        );

        assertEquals(2, result.size());

        assertEquals(10L, result.get(0).getEmployeeId());
        assertEquals(2, result.get(0).getShifts().size());

        assertEquals(11L, result.get(1).getEmployeeId());
        assertEquals(1, result.get(1).getShifts().size());

        verify(shiftRepository).findByFilters(null, null, null, null);
        verifyNoMoreInteractions(shiftRepository);
        verifyNoInteractions(absenceRepository, shiftMapper, notificationProducer);
    }

    @Test
    void update_shouldThrowNotFound_whenShiftMissing() {
        ShiftUpdateModel model = new ShiftUpdateModel()
            .setStartAt(LocalTime.of(10, 0))
            .setEndAt(LocalTime.of(18, 0));

        when(shiftRepository.findAllById(List.of(1L))).thenReturn(List.of());

        assertThrows(OrngException.class, () -> shiftService.update(List.of(1L), model));

        verify(shiftRepository).findAllById(List.of(1L));
        verifyNoMoreInteractions(shiftRepository);
        verifyNoInteractions(shiftMapper, scheduleExternalDataService, notificationProducer);
    }

    @Test
    void update_shouldThrowGone_whenAlreadyDeleted() {
        ShiftUpdateModel model = new ShiftUpdateModel()
            .setStartAt(LocalTime.of(10, 0))
            .setEndAt(LocalTime.of(18, 0));

        ShiftEntity e = new ShiftEntity();
        e.setId(1L);
        e.setDeleted(true);

        when(shiftRepository.findAllById(List.of(1L))).thenReturn(List.of(e));

        assertThrows(OrngException.class, () -> shiftService.update(List.of(1L), model));

        verify(shiftRepository).findAllById(List.of(1L));
        verifyNoMoreInteractions(shiftRepository);
        verifyNoInteractions(shiftMapper, scheduleExternalDataService, notificationProducer);
    }

    @Test
    void update_shouldThrowBadRequest_whenStartAtNotBeforeEndAt() {
        ShiftUpdateModel model = new ShiftUpdateModel()
            .setStartAt(LocalTime.of(18, 0))
            .setEndAt(LocalTime.of(10, 0));

        assertThrows(OrngException.class, () -> shiftService.update(List.of(1L), model));

        verifyNoInteractions(
            shiftRepository,
            shiftMapper,
            scheduleExternalDataService,
            notificationProducer
        );
    }

    @Test
    void update_shouldThrowBadRequest_whenShiftOutsideOfficeHours() {
        ShiftUpdateModel model = new ShiftUpdateModel()
            .setStartAt(LocalTime.of(10, 0))
            .setEndAt(LocalTime.of(18, 0));

        ShiftEntity e = new ShiftEntity();
        e.setId(1L);
        e.setDeleted(false);
        e.setEmployeeId(10L);
        e.setOfficeId(20L);
        e.setScheduledOn(LocalDate.of(2026, 1, 10));

        when(shiftRepository.findAllById(List.of(1L))).thenReturn(List.of(e));

        when(scheduleExternalDataService.fetchWorkingHoursOrThrow(20L)).thenReturn(List.of(
            new WorkingHoursDto(6, LocalTime.of(9, 0), LocalTime.of(17, 0))
        ));

        assertThrows(OrngException.class, () -> shiftService.update(List.of(1L), model));

        verify(shiftRepository).findAllById(List.of(1L));
        verify(scheduleExternalDataService).fetchWorkingHoursOrThrow(20L);
        verify(shiftRepository, never()).saveAll(anyList());
        verifyNoInteractions(shiftMapper, notificationProducer);
    }

    @Test
    void update_shouldThrowConflict_whenOverlapsOtherShiftOnSameDay() {
        ShiftUpdateModel model = new ShiftUpdateModel()
            .setStartAt(LocalTime.of(10, 0))
            .setEndAt(LocalTime.of(18, 0));

        ShiftEntity e = new ShiftEntity();
        e.setId(1L);
        e.setDeleted(false);
        e.setEmployeeId(10L);
        e.setOfficeId(20L);
        e.setScheduledOn(LocalDate.of(2026, 1, 10));

        when(shiftRepository.findAllById(List.of(1L))).thenReturn(List.of(e));

        stubOfficeHoursAllowingShift(20L, e.getScheduledOn(), e.getScheduledOn());

        when(shiftRepository.existsEmployeeOverlappingShiftOnDayExcludingIds(
            10L,
            LocalDate.of(2026, 1, 10),
            LocalTime.of(10, 0),
            LocalTime.of(18, 0),
            List.of(1L)
        )).thenReturn(true);

        assertThrows(OrngException.class, () -> shiftService.update(List.of(1L), model));

        verify(shiftRepository).existsEmployeeOverlappingShiftOnDayExcludingIds(
            10L,
            LocalDate.of(2026, 1, 10),
            LocalTime.of(10, 0),
            LocalTime.of(18, 0),
            List.of(1L)
        );
        verify(shiftRepository, never()).saveAll(anyList());
        verifyNoInteractions(shiftMapper, notificationProducer);
    }

    @Test
    void update_shouldUpdateAndSave_whenOk() {
        ShiftUpdateModel model = new ShiftUpdateModel()
            .setStartAt(LocalTime.of(10, 0))
            .setEndAt(LocalTime.of(18, 0));

        ShiftEntity e = new ShiftEntity();
        e.setId(1L);
        e.setDeleted(false);
        e.setEmployeeId(10L);
        e.setOfficeId(20L);
        e.setScheduledOn(LocalDate.of(2026, 1, 10));
        e.setStartAt(LocalTime.of(9, 0));
        e.setEndAt(LocalTime.of(17, 0));

        when(shiftRepository.findAllById(List.of(1L))).thenReturn(List.of(e));

        stubOfficeHoursAllowingShift(20L, e.getScheduledOn(), e.getScheduledOn());

        when(shiftRepository.existsEmployeeOverlappingShiftOnDayExcludingIds(
            10L,
            LocalDate.of(2026, 1, 10),
            LocalTime.of(10, 0),
            LocalTime.of(18, 0),
            List.of(1L)
        )).thenReturn(false);

        doAnswer(inv -> {
            ShiftUpdateModel m = inv.getArgument(0);
            ShiftEntity target = inv.getArgument(1);
            target.setStartAt(m.getStartAt());
            target.setEndAt(m.getEndAt());
            return null;
        }).when(shiftMapper).updateEntity(eq(model), eq(e));

        when(shiftRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        List<ShiftEntity> result = shiftService.update(List.of(1L), model);

        assertEquals(1, result.size());
        assertEquals(LocalTime.of(10, 0), result.get(0).getStartAt());
        assertEquals(LocalTime.of(18, 0), result.get(0).getEndAt());

        verify(shiftMapper).updateEntity(model, e);
        verify(shiftRepository).saveAll(anyList());
        verify(notificationProducer).notifyEmployeeScheduleUpdated(
            argThat(dto -> Objects.equals(dto.employeeId(), 10L))
        );
    }

    @Test
    void update_shouldThrowBadRequest_whenOfficeDoesNotWorkOnScheduledDay() {
        ShiftUpdateModel model = new ShiftUpdateModel()
            .setStartAt(LocalTime.of(10, 0))
            .setEndAt(LocalTime.of(18, 0));

        ShiftEntity e = new ShiftEntity();
        e.setId(1L);
        e.setDeleted(false);
        e.setEmployeeId(10L);
        e.setOfficeId(20L);
        e.setScheduledOn(LocalDate.of(2026, 1, 10));

        when(shiftRepository.findAllById(List.of(1L))).thenReturn(List.of(e));

        when(scheduleExternalDataService.fetchWorkingHoursOrThrow(20L)).thenReturn(List.of(
            new WorkingHoursDto(1, LocalTime.of(9, 0), LocalTime.of(19, 0))
        ));

        assertThrows(OrngException.class, () -> shiftService.update(List.of(1L), model));

        verify(scheduleExternalDataService).fetchWorkingHoursOrThrow(20L);
        verify(shiftRepository, never()).saveAll(anyList());
        verifyNoInteractions(shiftMapper, notificationProducer);
    }

    @Test
    void update_shouldThrowBadRequest_whenShiftStartsBeforeOfficeOpens() {
        ShiftUpdateModel model = new ShiftUpdateModel()
            .setStartAt(LocalTime.of(8, 59))
            .setEndAt(LocalTime.of(18, 0));

        ShiftEntity e = new ShiftEntity();
        e.setId(1L);
        e.setDeleted(false);
        e.setEmployeeId(10L);
        e.setOfficeId(20L);
        e.setScheduledOn(LocalDate.of(2026, 1, 10));

        when(shiftRepository.findAllById(List.of(1L))).thenReturn(List.of(e));

        when(scheduleExternalDataService.fetchWorkingHoursOrThrow(20L)).thenReturn(List.of(
            new WorkingHoursDto(6, LocalTime.of(9, 0), LocalTime.of(20, 0))
        ));

        assertThrows(OrngException.class, () -> shiftService.update(List.of(1L), model));

        verify(scheduleExternalDataService).fetchWorkingHoursOrThrow(20L);
        verify(shiftRepository, never()).saveAll(anyList());
        verifyNoInteractions(shiftMapper, notificationProducer);
    }

    @Test
    void update_shouldThrowBadRequest_whenShiftEndsAfterOfficeCloses() {
        ShiftUpdateModel model = new ShiftUpdateModel()
            .setStartAt(LocalTime.of(10, 0))
            .setEndAt(LocalTime.of(20, 1));

        ShiftEntity e = new ShiftEntity();
        e.setId(1L);
        e.setDeleted(false);
        e.setEmployeeId(10L);
        e.setOfficeId(20L);
        e.setScheduledOn(LocalDate.of(2026, 1, 10));

        when(shiftRepository.findAllById(List.of(1L))).thenReturn(List.of(e));

        when(scheduleExternalDataService.fetchWorkingHoursOrThrow(20L)).thenReturn(List.of(
            new WorkingHoursDto(6, LocalTime.of(9, 0), LocalTime.of(20, 0))
        ));

        assertThrows(OrngException.class, () -> shiftService.update(List.of(1L), model));

        verify(scheduleExternalDataService).fetchWorkingHoursOrThrow(20L);
        verify(shiftRepository, never()).saveAll(anyList());
        verifyNoInteractions(shiftMapper, notificationProducer);
    }

    @Test
    void update_shouldAllowShiftOnOfficeHoursBoundaries_whenStartEqualsOpenAndEndEqualsClose() {
        ShiftUpdateModel model = new ShiftUpdateModel()
            .setStartAt(LocalTime.of(9, 0))
            .setEndAt(LocalTime.of(20, 0));

        ShiftEntity e = new ShiftEntity();
        e.setId(1L);
        e.setDeleted(false);
        e.setEmployeeId(10L);
        e.setOfficeId(20L);
        e.setScheduledOn(LocalDate.of(2026, 1, 10));

        when(shiftRepository.findAllById(List.of(1L))).thenReturn(List.of(e));

        when(scheduleExternalDataService.fetchWorkingHoursOrThrow(20L)).thenReturn(List.of(
            new WorkingHoursDto(6, LocalTime.of(9, 0), LocalTime.of(20, 0))
        ));

        when(shiftRepository.existsEmployeeOverlappingShiftOnDayExcludingIds(
            10L,
            LocalDate.of(2026, 1, 10),
            LocalTime.of(9, 0),
            LocalTime.of(20, 0),
            List.of(1L)
        )).thenReturn(false);

        doAnswer(inv -> {
            ShiftUpdateModel m = inv.getArgument(0);
            ShiftEntity target = inv.getArgument(1);
            target.setStartAt(m.getStartAt());
            target.setEndAt(m.getEndAt());
            return null;
        }).when(shiftMapper).updateEntity(eq(model), eq(e));

        when(shiftRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        List<ShiftEntity> result = shiftService.update(List.of(1L), model);

        assertEquals(1, result.size());
        assertEquals(LocalTime.of(9, 0), result.get(0).getStartAt());
        assertEquals(LocalTime.of(20, 0), result.get(0).getEndAt());

        verify(scheduleExternalDataService).fetchWorkingHoursOrThrow(20L);
        verify(shiftRepository).saveAll(anyList());
        verify(shiftMapper).updateEntity(model, e);
        verify(notificationProducer).notifyEmployeeScheduleUpdated(
            argThat(dto -> Objects.equals(dto.employeeId(), 10L))
        );
    }

    @Test
    void update_shouldThrowBadRequest_whenWorkingHoursClientReturnsNull() {
        ShiftUpdateModel model = new ShiftUpdateModel()
            .setStartAt(LocalTime.of(10, 0))
            .setEndAt(LocalTime.of(18, 0));

        ShiftEntity e = new ShiftEntity();
        e.setId(1L);
        e.setDeleted(false);
        e.setEmployeeId(10L);
        e.setOfficeId(20L);
        e.setScheduledOn(LocalDate.of(2026, 1, 10));

        when(shiftRepository.findAllById(List.of(1L))).thenReturn(List.of(e));

        when(scheduleExternalDataService.fetchWorkingHoursOrThrow(20L)).thenReturn(null);

        assertThrows(OrngException.class, () -> shiftService.update(List.of(1L), model));

        verify(scheduleExternalDataService).fetchWorkingHoursOrThrow(20L);
        verify(shiftRepository, never()).saveAll(anyList());
        verifyNoInteractions(shiftMapper, notificationProducer);
    }

    @Test
    void delete_shouldThrowNotFound_whenShiftMissing() {
        when(shiftRepository.findAllById(List.of(1L))).thenReturn(List.of());

        assertThrows(OrngException.class, () -> shiftService.delete(List.of(1L)));

        verify(shiftRepository).findAllById(List.of(1L));
        verifyNoMoreInteractions(shiftRepository);
        verifyNoInteractions(notificationProducer);
    }

    @Test
    void delete_shouldThrowGone_whenAlreadyDeleted() {
        ShiftEntity e = new ShiftEntity();
        e.setId(1L);
        e.setDeleted(true);

        when(shiftRepository.findAllById(List.of(1L))).thenReturn(List.of(e));

        assertThrows(OrngException.class, () -> shiftService.delete(List.of(1L)));

        verify(shiftRepository).findAllById(List.of(1L));
        verifyNoMoreInteractions(shiftRepository);
        verifyNoInteractions(notificationProducer);
    }

    @Test
    void delete_shouldSoftDelete_whenOk() {
        ShiftEntity e = new ShiftEntity();
        e.setId(1L);
        e.setEmployeeId(10L);
        e.setDeleted(false);

        when(shiftRepository.findAllById(List.of(1L))).thenReturn(List.of(e));
        when(shiftRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        shiftService.delete(List.of(1L));

        assertTrue(e.isDeleted());
        verify(shiftRepository).saveAll(anyList());
        verify(notificationProducer).notifyEmployeeScheduleUpdated(
            argThat(dto -> Objects.equals(dto.employeeId(), 10L))
        );
    }

    private void stubOfficeHoursAllowingShift(Long officeId, LocalDate startOn, LocalDate endOn) {
        List<WorkingHoursDto> hours = new ArrayList<>();
        for (LocalDate d = startOn; !d.isAfter(endOn); d = d.plusDays(1)) {
            hours.add(new WorkingHoursDto(
                d.getDayOfWeek().getValue(),
                LocalTime.of(8, 0),
                LocalTime.of(20, 0)
            ));
        }
        when(scheduleExternalDataService.fetchWorkingHoursOrThrow(officeId)).thenReturn(hours);
    }

    @Test
    void getShiftsByEmployees_shouldCallRepositoryWithArguments() {
        List<Long> employeeIds = List.of(10L, 20L);
        LocalDate from = LocalDate.of(2026, 2, 1);
        LocalDate to = LocalDate.of(2026, 2, 28);

        when(shiftRepository.findEmployeesShiftsInRange(employeeIds, from, to))
            .thenReturn(List.of());

        List<EmployeeShiftsModel> result = shiftService.getShiftsByEmployees(employeeIds, from, to);

        assertThat(result).isEmpty();
        verify(shiftRepository).findEmployeesShiftsInRange(employeeIds, from, to);
        verifyNoMoreInteractions(shiftRepository);

        verifyNoInteractions(absenceRepository, shiftMapper, notificationProducer);
    }

    @Test
    void getShiftsByEmployees_shouldReturnEmpty_whenRepositoryReturnsEmpty() {
        when(shiftRepository.findEmployeesShiftsInRange(anyList(), any(), any()))
            .thenReturn(List.of());

        List<EmployeeShiftsModel> result = shiftService.getShiftsByEmployees(
            List.of(1L, 2L),
            LocalDate.of(2026, 2, 1),
            LocalDate.of(2026, 2, 28)
        );

        assertThat(result).isEmpty();
        verifyNoInteractions(notificationProducer);
    }

    @Test
    void getShiftsByEmployees_shouldGroupByEmployeeId_andPreserveFirstAppearanceOrder() {
        ShiftEntity s1 = shift(2L, "s1");
        ShiftEntity s2 = shift(1L, "s2");
        ShiftEntity s3 = shift(2L, "s3");
        ShiftEntity s4 = shift(3L, "s4");

        when(shiftRepository.findEmployeesShiftsInRange(anyList(), any(), any()))
            .thenReturn(List.of(s1, s2, s3, s4));

        List<EmployeeShiftsModel> result = shiftService.getShiftsByEmployees(
            List.of(1L, 2L, 3L),
            LocalDate.of(2026, 2, 1),
            LocalDate.of(2026, 2, 28)
        );

        assertThat(result)
            .extracting(EmployeeShiftsModel::getEmployeeId)
            .containsExactly(2L, 1L, 3L);

        EmployeeShiftsModel emp2 = result.get(0);
        assertThat(emp2.getShifts()).containsExactly(s1, s3);

        EmployeeShiftsModel emp1 = result.get(1);
        assertThat(emp1.getShifts()).containsExactly(s2);

        EmployeeShiftsModel emp3 = result.get(2);
        assertThat(emp3.getShifts()).containsExactly(s4);

        verifyNoInteractions(notificationProducer);
    }

    @Test
    void getShiftsByEmployees_shouldKeepAllShiftsForEmployee() {
        ShiftEntity a = shift(5L, "a");
        ShiftEntity b = shift(5L, "b");
        ShiftEntity c = shift(5L, "c");

        when(shiftRepository.findEmployeesShiftsInRange(anyList(), any(), any()))
            .thenReturn(List.of(a, b, c));

        List<EmployeeShiftsModel> result = shiftService.getShiftsByEmployees(
            List.of(5L),
            LocalDate.of(2026, 2, 1),
            LocalDate.of(2026, 2, 28)
        );

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getEmployeeId()).isEqualTo(5L);
        assertThat(result.getFirst().getShifts()).containsExactly(a, b, c);

        verifyNoInteractions(notificationProducer);
    }

    @Test
    void getUpdatedAfter_callsRepositoryAndMapsEntitiesToModels() {
        Long employeeId = 10L;
        ZonedDateTime changedAfter = ZonedDateTime.of(2026, 3, 1, 11, 0, 0, 0, ZoneOffset.UTC);

        ShiftEntity shift1 = new ShiftEntity();
        shift1.setId(1L);
        ShiftEntity shift2 = new ShiftEntity();
        shift2.setId(2L);

        List<ShiftEntity> entities = List.of(shift1, shift2);

        ShiftModel model1 = newShiftModel(
            1L,
            employeeId
        );
        ShiftModel model2 = newShiftModel(
            2L,
            employeeId
        );

        List<ShiftModel> models = List.of(model1, model2);

        when(shiftRepository.findUpdatedAfterForEmployee(employeeId, changedAfter)).thenReturn(
            entities);
        when(shiftMapper.toShiftModelsList(entities)).thenReturn(models);

        List<ShiftModel> result = shiftService.getUpdatedAfter(employeeId, changedAfter);

        assertThat(result).isSameAs(models);

        verify(shiftRepository).findUpdatedAfterForEmployee(employeeId, changedAfter);
        verify(shiftMapper).toShiftModelsList(entities);
        verifyNoMoreInteractions(shiftRepository, shiftMapper);
        verifyNoInteractions(notificationProducer);
    }

    @Test
    void getUpdatedAfter_returnsEmptyWhenRepositoryReturnsEmpty() {
        Long employeeId = 10L;
        ZonedDateTime changedAfter = ZonedDateTime.of(2026, 3, 1, 11, 0, 0, 0, ZoneOffset.UTC);

        when(shiftRepository.findUpdatedAfterForEmployee(employeeId, changedAfter))
            .thenReturn(List.of());
        when(shiftMapper.toShiftModelsList(List.of())).thenReturn(List.of());

        List<ShiftModel> result = shiftService.getUpdatedAfter(employeeId, changedAfter);

        assertThat(result).isEmpty();

        verify(shiftRepository).findUpdatedAfterForEmployee(employeeId, changedAfter);
        verify(shiftMapper).toShiftModelsList(List.of());
        verifyNoMoreInteractions(shiftRepository, shiftMapper);
        verifyNoInteractions(notificationProducer);
    }

    private ShiftModel newShiftModel(Long shiftId, Long employeeId) {
        return new ShiftModel(
            shiftId,
            10L,
            employeeId,
            LocalDate.of(2026, 3, 1),
            LocalTime.of(9, 0),
            LocalTime.of(18, 0),
            false,
            ZonedDateTime.of(2000, 3, 1, 11, 0, 0, 0, ZoneOffset.UTC),
            ZonedDateTime.of(2000, 3, 1, 11, 0, 0, 0, ZoneOffset.UTC)
        );
    }

}
