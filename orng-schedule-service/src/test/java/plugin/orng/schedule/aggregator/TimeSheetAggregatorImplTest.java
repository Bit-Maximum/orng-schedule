package plugin.orng.schedule.aggregator;

import java.time.*;
import java.util.*;

import org.mockito.*;
import org.mockito.junit.jupiter.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import static org.assertj.core.api.Assertions.*;

import plugin.orng.employee.dto.*;
import plugin.orng.schedule.aggregator.utils.*;
import plugin.orng.schedule.aggregator.utils.model.*;
import plugin.orng.schedule.aggregator.utils.strategy.employee.search.*;
import plugin.orng.schedule.client.facade.*;
import plugin.orng.schedule.client.model.*;
import plugin.orng.schedule.config.*;
import plugin.orng.schedule.dto.timesheet.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.service.*;
import plugin.orng.schedule.service.base.*;

@ExtendWith(MockitoExtension.class)
class TimeSheetAggregatorImplTest {

    @Mock
    ScheduleTimeProperties props;

    @Mock
    OfficeFacade officeFacade;

    @Mock
    EmployeeFacade employeeFacade;

    @Mock
    AbsenceService absenceService;

    @Mock
    ShiftService shiftService;

    @Mock
    WorkTimeService workTimeService;

    @Mock
    EmployeeSearchResolver searchResolver;

    @Mock
    TimeSheetAggregationSupport support;

    @Mock
    TimeSheetResponseBuilder builder;

    @InjectMocks
    TimeSheetAggregatorImpl aggregator;

    @Test
    void buildTimeSheetByOffice_shouldAssembleSources() {
        long officeId = 10L;
        Long positionId = null;
        int year = 2026;
        int month = 3;

        List<Long> officeEmployeeIds = List.of(1L, 2L, 3L);

        when(searchResolver.resolve(any(EmployeeSearchContext.class)))
            .thenReturn(new HashSet<>(officeEmployeeIds));

        EmployeeTimeSheetModel e1 = mock(EmployeeTimeSheetModel.class);
        EmployeeTimeSheetModel e2 = mock(EmployeeTimeSheetModel.class);
        EmployeeTimeSheetModel e3 = mock(EmployeeTimeSheetModel.class);

        when(e1.getId()).thenReturn(1L);
        when(e2.getId()).thenReturn(2L);
        when(e3.getId()).thenReturn(3L);

        when(e1.getWeeklyMinutes()).thenReturn(2400);
        when(e2.getWeeklyMinutes()).thenReturn(2000);
        when(e3.getWeeklyMinutes()).thenReturn(1800);

        List<EmployeeTimeSheetModel> employees = List.of(e1, e2, e3);

        ArgumentCaptor<EmployeeFilterRequestDto> filterCaptor =
            ArgumentCaptor.forClass(EmployeeFilterRequestDto.class);
        when(employeeFacade.findForTimeSheet(filterCaptor.capture())).thenReturn(employees);

        when(support.countWorkingDaysInMonth(year, month)).thenReturn(20L);
        when(props.getWorkDaysOfWeek()).thenReturn(Set.of(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY
        ));

        DateRange range = new DateRange(
            LocalDate.of(2026, 3, 1),
            LocalDate.of(2026, 3, 31),
            LocalDate.of(2026, 3, 15));
        when(support.resolveShiftDateRange(year, month)).thenReturn(range);

        List<AbsenceModel> absences = List.of(mock(AbsenceModel.class));
        List<EmployeeShiftsModel> shifts = List.of(mock(EmployeeShiftsModel.class));
        List<WorkTimeModel> workTimes = List.of(mock(WorkTimeModel.class));

        when(absenceService.getAbsencesByEmployeeIdsForPeriod(
            eq(officeEmployeeIds),
            eq(range.startDate()),
            eq(range.endDate())))
            .thenReturn(absences);

        when(shiftService.getShifts(
            eq(officeId),
            eq(officeEmployeeIds),
            eq(range.startDate()),
            eq(range.endDate())))
            .thenReturn(shifts);

        when(workTimeService.findAllByEmployeesInOffice(
            eq(officeId),
            eq(officeEmployeeIds),
            eq(range)))
            .thenReturn(workTimes);

        TimesheetResponseDto expected = mock(TimesheetResponseDto.class);
        when(builder.build(
            any(TimesheetRequest.class),
            any(TimesheetSources.class))
        ).thenReturn(expected);

        TimesheetResponseDto actual = aggregator.buildTimeSheetByOffice(
            officeId,
            positionId,
            year,
            month
        );

        assertThat(actual).isSameAs(expected);

        EmployeeFilterRequestDto usedFilter = filterCaptor.getValue();
        assertThat(usedFilter.getId()).containsExactlyElementsOf(officeEmployeeIds);
        assertThat(usedFilter.getSize()).isEqualTo(officeEmployeeIds.size());
        assertThat(usedFilter.getPositionId()).isNull();

        verify(e1).setDailyNormMinutes(2400L / 5);
        verify(e1).setCalendarNormMinutes((2400L / 5) * 20);

        verify(e2).setDailyNormMinutes(2000L / 5);
        verify(e2).setCalendarNormMinutes((2000L / 5) * 20);

        verify(e3).setDailyNormMinutes(1800L / 5);
        verify(e3).setCalendarNormMinutes((1800L / 5) * 20);

        verify(employeeFacade).findForTimeSheet(any(EmployeeFilterRequestDto.class));

        verify(support).countWorkingDaysInMonth(year, month);
        verify(support).resolveShiftDateRange(year, month);

        verify(absenceService).getAbsencesByEmployeeIdsForPeriod(
            officeEmployeeIds,
            range.startDate(),
            range.endDate()
        );
        verify(shiftService).getShifts(
            officeId,
            officeEmployeeIds,
            range.startDate(),
            range.endDate()
        );
        verify(workTimeService).findAllByEmployeesInOffice(officeId, officeEmployeeIds, range);

        ArgumentCaptor<TimesheetRequest> reqCaptor = ArgumentCaptor.forClass(TimesheetRequest.class);
        ArgumentCaptor<TimesheetSources> srcCaptor = ArgumentCaptor.forClass(TimesheetSources.class);

        verify(builder).build(reqCaptor.capture(), srcCaptor.capture());

        TimesheetRequest req = reqCaptor.getValue();
        assertThat(req.year()).isEqualTo(year);
        assertThat(req.month()).isEqualTo(month);

        TimesheetSources src = srcCaptor.getValue();
        assertThat(src.getEmployees()).isSameAs(employees);
        assertThat(src.getAbsences()).isSameAs(absences);
        assertThat(src.getWorkTimes()).isSameAs(workTimes);
        assertThat(src.getShifts()).isSameAs(shifts);

        verifyNoMoreInteractions(
            builder,
            officeFacade,
            employeeFacade,
            absenceService,
            workTimeService,
            support,
            props
        );
    }

    @Test
    void buildTimeSheetByOffice_shouldPassPositionId() {
        long officeId = 10L;
        Long positionId = 99L;
        int year = 2026;
        int month = 3;

        when(searchResolver.resolve(any(EmployeeSearchContext.class)))
            .thenReturn(Set.of(1L));

        EmployeeTimeSheetModel employee = mock(EmployeeTimeSheetModel.class);
        when(employee.getId()).thenReturn(1L);
        when(employee.getWeeklyMinutes()).thenReturn(2000);

        ArgumentCaptor<EmployeeFilterRequestDto> filterCaptor =
            ArgumentCaptor.forClass(EmployeeFilterRequestDto.class);
        when(employeeFacade.findForTimeSheet(any(EmployeeFilterRequestDto.class)))
            .thenReturn(List.of(employee));

        when(support.countWorkingDaysInMonth(year, month)).thenReturn(20L);
        when(props.getWorkDaysOfWeek()).thenReturn(Set.of(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY
        ));

        DateRange range = new DateRange(
            LocalDate.of(2026, 3, 1),
            LocalDate.of(2026, 3, 31),
            LocalDate.of(2026, 3, 15));
        when(support.resolveShiftDateRange(year, month)).thenReturn(range);

        when(absenceService.getAbsencesByEmployeeIdsForPeriod(
            anyList(),
            any(),
            any())
        ).thenReturn(List.of());

        when(shiftService.getShifts(
            anyLong(),
            anyList(),
            any(),
            any())
        ).thenReturn(List.of());

        when(workTimeService.findAllByEmployeesInOffice(
            anyLong(),
            anyList(),
            any())
        ).thenReturn(List.of());

        TimesheetResponseDto expected = mock(TimesheetResponseDto.class);
        when(builder.build(any(), any())).thenReturn(expected);

        aggregator.buildTimeSheetByOffice(officeId, positionId, year, month);

        verify(employeeFacade).findForTimeSheet(filterCaptor.capture());

        EmployeeFilterRequestDto usedFilter = filterCaptor.getValue();
        assertThat(usedFilter.getPositionId()).isEqualTo(List.of(positionId));
    }

    @Test
    void buildTimeSheetByRegion_shouldBuildResponse() {
        long regionId = 77L;

        TimeSheetRequestModel request = new TimeSheetRequestModel(
            5L,
            2026,
            2
        );

        EmployeeTimeSheetModel e1 = new EmployeeTimeSheetModel();
        e1.setId(10L);
        e1.setWeeklyMinutes(400);
        e1.setFullName("B");
        EmployeeTimeSheetModel e2 = new EmployeeTimeSheetModel();
        e2.setId(20L);
        e2.setWeeklyMinutes(300);
        e2.setFullName("A");
        List<EmployeeTimeSheetModel> employees = List.of(e1, e2);

        when(props.getWorkDaysOfWeek()).thenReturn(Set.of(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.FRIDAY,
            DayOfWeek.WEDNESDAY
        ));

        when(employeeFacade.findAllPagesForTimeSheet(any(EmployeeFilterRequestDto.class)))
            .thenReturn(employees);

        DateRange range = new DateRange(
            LocalDate.of(2026, 2, 1),
            LocalDate.of(2026, 2, 28),
            LocalDate.of(2026, 2, 15));
        when(support.resolveShiftDateRange(request.year(), request.month())).thenReturn(
            range);

        List<Long> employeeIds = List.of(10L, 20L);

        List<AbsenceModel> absences = List.of(mock(AbsenceModel.class));
        when(absenceService.getAbsencesByEmployeeIdsForPeriod(
            employeeIds,
            range.startDate(),
            range.endDate())
        ).thenReturn(absences);

        List<EmployeeShiftsModel> shifts = List.of(mock(EmployeeShiftsModel.class));
        when(shiftService.getShiftsByEmployees(
            employeeIds,
            range.startDate(),
            range.endDate())
        ).thenReturn(shifts);

        List<WorkTimeModel> workTimes = List.of(mock(WorkTimeModel.class));
        when(workTimeService.findAllByEmployees(employeeIds, range))
            .thenReturn(workTimes);

        TimesheetResponseDto expected = TimesheetResponseDto.builder()
            .data(java.util.Map.of())
            .build();

        when(builder.build(
            any(TimesheetRequest.class),
            any(TimesheetSources.class))
        ).thenReturn(expected);

        TimesheetResponseDto result = aggregator.buildTimeSheetByRegion(
            regionId,
            request
        );

        assertThat(result).isSameAs(expected);

        ArgumentCaptor<EmployeeFilterRequestDto> filterCaptor = ArgumentCaptor.forClass(
            EmployeeFilterRequestDto.class
        );
        verify(employeeFacade).findAllPagesForTimeSheet(filterCaptor.capture());
        EmployeeFilterRequestDto passedFilter = filterCaptor.getValue();

        assertThat(passedFilter.getRegionId()).isEqualTo(regionId);
        assertThat(passedFilter.getSubstitutionGroup()).isTrue();
        assertThat(passedFilter.getPositionId()).isEqualTo(List.of(request.positionId()));

        verify(support).resolveShiftDateRange(request.year(), request.month());

        verify(absenceService).getAbsencesByEmployeeIdsForPeriod(
            employeeIds,
            range.startDate(),
            range.endDate()
        );
        verify(shiftService).getShiftsByEmployees(
            employeeIds,
            range.startDate(),
            range.endDate()
        );
        verify(workTimeService).findAllByEmployees(employeeIds, range);

        ArgumentCaptor<TimesheetRequest> reqCaptor = ArgumentCaptor.forClass(TimesheetRequest.class);
        ArgumentCaptor<TimesheetSources> srcCaptor = ArgumentCaptor.forClass(TimesheetSources.class);

        verify(builder).build(reqCaptor.capture(), srcCaptor.capture());

        TimesheetRequest req = reqCaptor.getValue();
        assertThat(req.year()).isEqualTo(request.year());
        assertThat(req.month()).isEqualTo(request.month());

        TimesheetSources src = srcCaptor.getValue();
        assertThat(src.getEmployees()).isSameAs(employees);
        assertThat(src.getAbsences()).isSameAs(absences);
        assertThat(src.getShifts()).isSameAs(shifts);
        assertThat(src.getWorkTimes()).isSameAs(workTimes);

    }

    @Test
    void buildTimeSheetByRegion_shouldPassNullPositionId() {
        long regionId = 77L;

        TimeSheetRequestModel request = new TimeSheetRequestModel(
            null,
            2026,
            2
        );

        EmployeeTimeSheetModel e1 = new EmployeeTimeSheetModel();
        e1.setId(10L);
        e1.setWeeklyMinutes(400);
        List<EmployeeTimeSheetModel> employees = List.of(e1);
        when(employeeFacade.findAllPagesForTimeSheet(any(EmployeeFilterRequestDto.class)))
            .thenReturn(employees);

        DateRange range = new DateRange(
            LocalDate.of(2026, 2, 1),
            LocalDate.of(2026, 2, 28),
            LocalDate.of(2026, 2, 15));

        when(props.getWorkDaysOfWeek()).thenReturn(Set.of(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY
        ));

        when(support.resolveShiftDateRange(request.year(), request.month())).thenReturn(range);

        List<Long> employeeIds = List.of(10L);

        when(absenceService.getAbsencesByEmployeeIdsForPeriod(
            employeeIds,
            range.startDate(),
            range.endDate())
        ).thenReturn(List.of());

        when(shiftService.getShiftsByEmployees(
            employeeIds,
            range.startDate(),
            range.endDate())
        ).thenReturn(List.of());

        when(workTimeService.findAllByEmployees(
            employeeIds,
            range)
        ).thenReturn(List.of());

        TimesheetResponseDto expected = TimesheetResponseDto.builder()
            .data(java.util.Map.of())
            .build();
        when(builder.build(
            any(TimesheetRequest.class),
            any(TimesheetSources.class))
        ).thenReturn(expected);

        aggregator.buildTimeSheetByRegion(regionId, request);

        ArgumentCaptor<EmployeeFilterRequestDto> filterCaptor = ArgumentCaptor.forClass(
            EmployeeFilterRequestDto.class);
        verify(employeeFacade).findAllPagesForTimeSheet(filterCaptor.capture());

        EmployeeFilterRequestDto passedFilter = filterCaptor.getValue();
        assertThat(passedFilter.getRegionId()).isEqualTo(regionId);
        assertThat(passedFilter.getSubstitutionGroup()).isTrue();
        assertThat(passedFilter.getPositionId()).isNull();
    }

}
