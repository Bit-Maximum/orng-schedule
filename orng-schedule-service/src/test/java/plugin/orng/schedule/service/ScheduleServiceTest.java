package plugin.orng.schedule.service;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;

import java.time.*;
import java.util.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import plugin.orng.employee.dto.*;
import plugin.orng.schedule.client.*;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.mapper.ScheduleMapper;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.repository.*;

@ExtendWith(MockitoExtension.class)
class ScheduleServiceTest {

    @Mock
    private ShiftRepository shiftRepository;

    @Mock
    private AbsenceRepository absenceRepository;

    @Mock
    private ScheduleMapper scheduleMapper;

    @Mock
    private ScheduleExternalDataService scheduleExternalDataService;

    @Mock
    private ScheduleEmployeeSelectionService scheduleEmployeeSelectionService;

    @InjectMocks
    private ScheduleService scheduleService;

    @Test
    void getOfficeScheduleByOffice_shouldThrowBadRequest_whenYearMonthInvalid() {
        assertThrows(
            RuntimeException.class,
            () -> scheduleService.getOfficeScheduleByOffice(1L, null, 2026, 13)
        );

        verifyNoInteractions(
            scheduleExternalDataService,
            scheduleEmployeeSelectionService,
            shiftRepository,
            absenceRepository,
            scheduleMapper
        );
    }

    @Test
    void getOfficeScheduleByOffice_shouldThrowUpstream_whenFetchEmployeeIdsFails() {
        when(scheduleExternalDataService.fetchEmployeeIdsByOfficeIdOrThrow(10L))
            .thenThrow(RuntimeException.class);

        assertThrows(
            RuntimeException.class,
            () -> scheduleService.getOfficeScheduleByOffice(10L, null, 2026, 1)
        );

        verify(scheduleExternalDataService).fetchEmployeeIdsByOfficeIdOrThrow(10L);
        verifyNoInteractions(
            scheduleEmployeeSelectionService,
            shiftRepository,
            absenceRepository,
            scheduleMapper
        );
    }

    @Test
    void getOfficeScheduleByOffice_shouldThrowUpstream_whenEmployeeSelectionFails() {
        YearMonth ym = YearMonth.of(2026, 1);
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();

        when(scheduleExternalDataService.fetchEmployeeIdsByOfficeIdOrThrow(10L))
            .thenReturn(List.of(1L, 2L));

        when(scheduleEmployeeSelectionService.findEmployeesByOfficeId(
            10L,
            null,
            from,
            to,
            null
        )).thenThrow(RuntimeException.class);

        assertThrows(
            RuntimeException.class,
            () -> scheduleService.getOfficeScheduleByOffice(10L, null, 2026, 1)
        );

        verify(scheduleExternalDataService).fetchEmployeeIdsByOfficeIdOrThrow(10L);
        verify(scheduleEmployeeSelectionService).findEmployeesByOfficeId(
            10L,
            null,
            from,
            to,
            null
        );

        verifyNoInteractions(absenceRepository);
        verify(scheduleMapper, never())
            .toModel(Mockito.<Map<String, List<EmployeeScheduleModel>>>any());
    }

    @Test
    void getOfficeScheduleByOffice_shouldGroupByPositionName_andAttachShiftsAndAbsences() {
        Long officeId = 10L;

        when(scheduleMapper.toModel(Mockito.<Map<String, List<EmployeeScheduleModel>>>any()))
            .thenAnswer(inv -> new ScheduleModel(inv.getArgument(0)));

        when(scheduleMapper.toModel(
            any(EmployeeResponseDto.class),
            ArgumentMatchers.<Set<Long>>any(),
            ArgumentMatchers.<Map<Long, List<ShiftEntity>>>any(),
            ArgumentMatchers.<Map<Long, List<AbsenceEntity>>>any()
        )).thenAnswer(inv -> {
            EmployeeResponseDto emp = inv.getArgument(0);
            Set<Long> attachedEmployeeIds = inv.getArgument(1);
            Map<Long, List<ShiftEntity>> shiftsByEmployee = inv.getArgument(2);
            Map<Long, List<AbsenceEntity>> absencesByEmployee = inv.getArgument(3);

            Long empId = emp.getId();
            Boolean attachedToOffice = attachedEmployeeIds == null
                ? null
                : attachedEmployeeIds.contains(empId);

            return new EmployeeScheduleModel(
                empId,
                emp.getCityId(),
                emp.getFullName(),
                emp.isSubstitutionGroup(),
                attachedToOffice,
                shiftsByEmployee.getOrDefault(empId, List.of()),
                absencesByEmployee.getOrDefault(empId, List.of())
            );
        });

        when(scheduleExternalDataService.fetchEmployeeIdsByOfficeIdOrThrow(officeId))
            .thenReturn(List.of(1L, 2L));

        YearMonth ym = YearMonth.of(2026, 1);
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();

        EmployeeResponseDto emp1 = mock(EmployeeResponseDto.class);
        PositionResponseDto pos1 = mock(PositionResponseDto.class);
        when(emp1.getPosition()).thenReturn(pos1);
        when(pos1.getName()).thenReturn("Повар");
        when(emp1.getId()).thenReturn(1L);
        when(emp1.getCityId()).thenReturn(55L);
        when(emp1.getFullName()).thenReturn("Ivan Ivanov");
        when(emp1.isSubstitutionGroup()).thenReturn(false);

        EmployeeResponseDto emp2 = mock(EmployeeResponseDto.class);
        PositionResponseDto pos2 = mock(PositionResponseDto.class);
        when(emp2.getPosition()).thenReturn(pos2);
        when(pos2.getName()).thenReturn("Повар");
        when(emp2.getId()).thenReturn(2L);
        when(emp2.getCityId()).thenReturn(55L);
        when(emp2.getFullName()).thenReturn("Petr Petrov");
        when(emp2.isSubstitutionGroup()).thenReturn(false);

        when(scheduleEmployeeSelectionService.findEmployeesByOfficeId(
            officeId,
            null,
            from,
            to,
            null
        )).thenReturn(List.of(emp1, emp2));

        ShiftEntity s1 = new ShiftEntity();
        s1.setOfficeId(officeId);
        s1.setEmployeeId(1L);
        s1.setScheduledOn(LocalDate.of(2026, 1, 10));
        s1.setStartAt(LocalTime.of(9, 0));
        s1.setEndAt(LocalTime.of(18, 0));
        s1.setDeleted(false);

        ShiftEntity s2 = new ShiftEntity();
        s2.setOfficeId(officeId);
        s2.setEmployeeId(2L);
        s2.setScheduledOn(LocalDate.of(2026, 1, 11));
        s2.setStartAt(LocalTime.of(9, 0));
        s2.setEndAt(LocalTime.of(18, 0));
        s2.setDeleted(false);

        when(shiftRepository.findOfficeShiftsByEmployeesInRange(
            officeId,
            List.of(1L, 2L),
            from,
            to
        )).thenReturn(List.of(s1, s2));

        AbsenceEntity a1 = new AbsenceEntity();
        a1.setEmployeeId(1L);
        a1.setAbsentOn(LocalDate.of(2026, 1, 12));
        a1.setDeleted(false);

        when(absenceRepository.findEmployeesAbsencesInRange(
            List.of(1L, 2L),
            from,
            to
        )).thenReturn(List.of(a1));

        ScheduleModel result = scheduleService.getOfficeScheduleByOffice(officeId, null, 2026, 1);

        Map<String, List<EmployeeScheduleModel>> data = result.getData();
        assertEquals(1, data.size());
        assertTrue(data.containsKey("Повар"));

        List<EmployeeScheduleModel> cooks = data.get("Повар");
        assertEquals(2, cooks.size());

        EmployeeScheduleModel m1 = cooks.stream()
            .filter(m -> Objects.equals(m.getId(), 1L))
            .findFirst()
            .orElseThrow();

        assertEquals("Ivan Ivanov", m1.getFullName());
        assertFalse(m1.isSubstitutionGroup());
        assertEquals(55L, m1.getCityId());
        assertEquals(Boolean.TRUE, m1.getAttachedToOffice());
        assertEquals(1, m1.getShifts().size());
        assertEquals(1L, m1.getShifts().get(0).getEmployeeId());
        assertEquals(1, m1.getAbsences().size());
        assertEquals(1L, m1.getAbsences().get(0).getEmployeeId());

        EmployeeScheduleModel m2 = cooks.stream()
            .filter(m -> Objects.equals(m.getId(), 2L))
            .findFirst()
            .orElseThrow();

        assertEquals("Petr Petrov", m2.getFullName());
        assertFalse(m2.isSubstitutionGroup());
        assertEquals(55L, m2.getCityId());
        assertEquals(Boolean.TRUE, m2.getAttachedToOffice());
        assertEquals(1, m2.getShifts().size());
        assertEquals(2L, m2.getShifts().get(0).getEmployeeId());
        assertTrue(m2.getAbsences().isEmpty());

        verify(scheduleExternalDataService).fetchEmployeeIdsByOfficeIdOrThrow(officeId);
        verify(scheduleEmployeeSelectionService).findEmployeesByOfficeId(
            officeId,
            null,
            from,
            to,
            null
        );

        verify(shiftRepository).findOfficeShiftsByEmployeesInRange(
            officeId,
            List.of(1L, 2L),
            from,
            to
        );
        verify(absenceRepository).findEmployeesAbsencesInRange(List.of(1L, 2L), from, to);

        verify(scheduleMapper).toModel(Mockito.<Map<String, List<EmployeeScheduleModel>>>any());
        verify(scheduleMapper, times(2)).toModel(
            any(EmployeeResponseDto.class),
            ArgumentMatchers.<Set<Long>>any(),
            ArgumentMatchers.<Map<Long, List<ShiftEntity>>>any(),
            ArgumentMatchers.<Map<Long, List<AbsenceEntity>>>any()
        );
    }

    @Test
    void getOfficeScheduleByOffice_shouldNotCallOfficeShiftsOrAbsences_whenNoEmployeesReturned() {
        Long officeId = 10L;

        when(scheduleMapper.toModel(Mockito.<Map<String, List<EmployeeScheduleModel>>>any()))
            .thenAnswer(inv -> new ScheduleModel(inv.getArgument(0)));

        when(scheduleExternalDataService.fetchEmployeeIdsByOfficeIdOrThrow(officeId))
            .thenReturn(List.of(1L));

        YearMonth ym = YearMonth.of(2026, 1);
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();

        when(scheduleEmployeeSelectionService.findEmployeesByOfficeId(
            officeId,
            null,
            from,
            to,
            null
        )).thenReturn(List.of());

        ScheduleModel result = scheduleService.getOfficeScheduleByOffice(officeId, null, 2026, 1);

        assertTrue(result.getData().isEmpty());

        verify(scheduleExternalDataService).fetchEmployeeIdsByOfficeIdOrThrow(officeId);
        verify(scheduleEmployeeSelectionService).findEmployeesByOfficeId(
            officeId,
            null,
            from,
            to,
            null
        );

        verify(shiftRepository, never()).findOfficeShiftsByEmployeesInRange(
            anyLong(),
            anyList(),
            any(),
            any()
        );
        verifyNoInteractions(absenceRepository);

        verify(scheduleMapper).toModel(Mockito.<Map<String, List<EmployeeScheduleModel>>>any());
        verify(scheduleMapper, never()).toModel(
            any(EmployeeResponseDto.class),
            anySet(),
            ArgumentMatchers.<Map<Long, List<ShiftEntity>>>any(),
            ArgumentMatchers.<Map<Long, List<AbsenceEntity>>>any()
        );
    }

    @Test
    void getEmployeeSchedule_shouldReturnModel_withShiftsAndAbsences() {
        Long employeeId = 7L;

        when(scheduleMapper.toModel(
            any(EmployeeResponseDto.class),
            ArgumentMatchers.<Boolean>any(),
            ArgumentMatchers.<List<ShiftEntity>>any(),
            ArgumentMatchers.<List<AbsenceEntity>>any()
        )).thenAnswer(inv -> {
            EmployeeResponseDto emp = inv.getArgument(0);
            Boolean attached = inv.getArgument(1);
            List<ShiftEntity> shifts = inv.getArgument(2);
            List<AbsenceEntity> absences = inv.getArgument(3);

            return new EmployeeScheduleModel(
                emp.getId(),
                emp.getCityId(),
                emp.getFullName(),
                emp.isSubstitutionGroup(),
                attached,
                shifts,
                absences
            );
        });

        EmployeeResponseDto emp = mock(EmployeeResponseDto.class);
        when(emp.getId()).thenReturn(employeeId);
        when(emp.getCityId()).thenReturn(99L);
        when(emp.getFullName()).thenReturn("Maria");
        when(emp.isSubstitutionGroup()).thenReturn(false);

        when(scheduleExternalDataService.fetchEmployeeByEmployeeIdOrThrow(employeeId))
            .thenReturn(emp);

        YearMonth ym = YearMonth.of(2026, 1);
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();

        ShiftEntity s = new ShiftEntity();
        s.setOfficeId(100L);
        s.setEmployeeId(employeeId);
        s.setScheduledOn(LocalDate.of(2026, 1, 5));
        s.setStartAt(LocalTime.of(10, 0));
        s.setEndAt(LocalTime.of(14, 0));
        s.setDeleted(false);

        AbsenceEntity a = new AbsenceEntity();
        a.setEmployeeId(employeeId);
        a.setAbsentOn(LocalDate.of(2026, 1, 20));
        a.setDeleted(false);

        when(shiftRepository.findEmployeeShiftsInRange(employeeId, from, to))
            .thenReturn(List.of(s));
        when(absenceRepository.findEmployeeAbsencesInRange(employeeId, from, to))
            .thenReturn(List.of(a));

        EmployeeScheduleModel result = scheduleService.getEmployeeSchedule(employeeId, 2026, 1);

        assertEquals(employeeId, result.getId());
        assertEquals(99L, result.getCityId());
        assertEquals("Maria", result.getFullName());
        assertFalse(result.isSubstitutionGroup());
        assertNull(result.getAttachedToOffice());
        assertEquals(1, result.getShifts().size());
        assertEquals(1, result.getAbsences().size());

        verify(scheduleExternalDataService).fetchEmployeeByEmployeeIdOrThrow(employeeId);
        verify(shiftRepository).findEmployeeShiftsInRange(employeeId, from, to);
        verify(absenceRepository).findEmployeeAbsencesInRange(employeeId, from, to);

        verify(scheduleMapper).toModel(eq(emp), isNull(), eq(List.of(s)), eq(List.of(a)));
    }

    @Test
    void getEmployeeSchedule_shouldThrowBadRequest_whenEmployeeNotFound() {
        Long employeeId = 7L;

        when(scheduleExternalDataService.fetchEmployeeByEmployeeIdOrThrow(employeeId))
            .thenThrow(RuntimeException.class);

        assertThrows(
            RuntimeException.class,
            () -> scheduleService.getEmployeeSchedule(employeeId, 2026, 1)
        );

        verify(scheduleExternalDataService).fetchEmployeeByEmployeeIdOrThrow(employeeId);
        verifyNoInteractions(shiftRepository, absenceRepository, scheduleMapper);
    }

}
