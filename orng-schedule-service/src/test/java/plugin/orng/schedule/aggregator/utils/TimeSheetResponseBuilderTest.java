package plugin.orng.schedule.aggregator.utils;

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
import plugin.orng.schedule.aggregator.utils.model.*;
import plugin.orng.schedule.aggregator.utils.strategy.*;
import plugin.orng.schedule.client.model.*;
import plugin.orng.schedule.dto.timesheet.*;
import plugin.orng.schedule.mapper.timesheet.*;

@ExtendWith(MockitoExtension.class)
class TimeSheetResponseBuilderTest {

    @Mock
    private TimeSheetAggregationSupport support;

    @Mock
    private EmployeeTimesheetMapper employeeTimesheetMapper;

    @Mock
    private TimesheetSummaryMapper summaryMapper;

    @Mock
    private DayStrategyResolver dayResolver;

    @InjectMocks
    private TimeSheetResponseBuilder builder;

    private static EmployeeTimesheetDto employeeDto(String positionName, String fullName) {
        PositionResponseDto position = new PositionResponseDto().setName(positionName);

        return new EmployeeTimesheetDto()
            .setPosition(position)
            .setFullName(fullName);
    }

    @Test
    void build_groupsByPositionName() {
        TimesheetRequest request = new TimesheetRequest(2026, 3);
        List<LocalDate> monthDays = List.of(
            LocalDate.of(2026, 3, 1),
            LocalDate.of(2026, 3, 2)
        );
        when(support.allDaysOfMonth(2026, 3)).thenReturn(monthDays);

        EmployeeTimeSheetModel e1 = new EmployeeTimeSheetModel();
        EmployeeTimeSheetModel e2 = new EmployeeTimeSheetModel();
        EmployeeTimeSheetModel e3 = new EmployeeTimeSheetModel();

        e1.setId(1L);
        e2.setId(2L);
        e3.setId(3L);

        e1.setCalendarNormMinutes(100L);
        e2.setCalendarNormMinutes(100L);
        e3.setCalendarNormMinutes(100L);

        e1.setDailyNormMinutes(10L);
        e2.setDailyNormMinutes(10L);
        e3.setDailyNormMinutes(10L);

        TimesheetSources sources = mock(TimesheetSources.class);
        when(sources.getEmployees()).thenReturn(List.of(e1, e2, e3));
        when(sources.getAbsences()).thenReturn(List.of());
        when(sources.getWorkTimes()).thenReturn(List.of());
        when(sources.getShifts()).thenReturn(List.of());

        when(dayResolver.resolve(any(DayBuildContext.class)))
            .thenReturn(new EmptyDayDto());

        TimesheetSummaryDto summary = TimesheetSummaryDto.builder()
            .normMinutes(0L)
            .totalMinutes(0L)
            .balanceMinutes(0L)
            .build();
        when(summaryMapper.toSummary(anyLong(), anyLong())).thenReturn(summary);

        when(employeeTimesheetMapper.toEmployeeTimesheet(eq(e1), anyList(), eq(summary)))
            .thenReturn(employeeDto("Dev", "Bob"));

        when(employeeTimesheetMapper.toEmployeeTimesheet(eq(e2), anyList(), eq(summary)))
            .thenReturn(employeeDto("Dev", "Alice"));

        when(employeeTimesheetMapper.toEmployeeTimesheet(eq(e3), anyList(), eq(summary)))
            .thenReturn(employeeDto("QA", "Zed"));

        TimesheetResponseDto response = builder.build(request, sources);

        assertThat(response).isNotNull();
        assertThat(response.getData()).containsOnlyKeys("Dev", "QA");

        assertThat(response.getData().get("Dev"))
            .extracting(EmployeeTimesheetDto::getFullName)
            .containsExactly("Alice", "Bob");

        assertThat(response.getData().get("QA"))
            .extracting(EmployeeTimesheetDto::getFullName)
            .containsExactly("Zed");

        verify(support).allDaysOfMonth(2026, 3);
    }

    @Test
    void build_calculatesTotalMinutes_onlyFromWorkDayDto_andPassesToSummaryMapper() {
        TimesheetRequest request = mock(TimesheetRequest.class);
        when(request.year()).thenReturn(2026);
        when(request.month()).thenReturn(3);

        List<LocalDate> monthDays = List.of(
            LocalDate.of(2026, 3, 1),
            LocalDate.of(2026, 3, 2),
            LocalDate.of(2026, 3, 3)
        );
        when(support.allDaysOfMonth(2026, 3)).thenReturn(monthDays);

        TimesheetSources sources = mock(TimesheetSources.class);
        EmployeeTimeSheetModel employee = mock(EmployeeTimeSheetModel.class);

        when(employee.getId()).thenReturn(42L);
        when(employee.getCalendarNormMinutes()).thenReturn(100L);
        when(sources.getEmployees()).thenReturn(List.of(employee));
        when(sources.getAbsences()).thenReturn(List.of());
        when(sources.getWorkTimes()).thenReturn(List.of());
        when(sources.getShifts()).thenReturn(List.of());

        WorkDayDto work60 = new WorkDayDto()
            .setWorkedMinutes(60L);

        EmptyDayDto empty = new EmptyDayDto();

        WorkDayDto work30 = new WorkDayDto()
            .setWorkedMinutes(30L);

        when(dayResolver.resolve(any(DayBuildContext.class)))
            .thenReturn(work60, empty, work30);

        TimesheetSummaryDto summary = TimesheetSummaryDto.builder().build();
        when(summaryMapper.toSummary(anyLong(), anyLong())).thenReturn(summary);

        when(employeeTimesheetMapper.toEmployeeTimesheet(eq(employee), anyList(), eq(summary)))
            .thenReturn(employeeDto("Dev", "Any"));

        builder.build(request, sources);

        verify(summaryMapper).toSummary(100L, 90L);
        verify(dayResolver, times(3)).resolve(any(DayBuildContext.class));
    }

    @Test
    void build_passesCorrectEmployeeDateKey_toDayResolverContext() {
        TimesheetRequest request = mock(TimesheetRequest.class);
        when(request.year()).thenReturn(2026);
        when(request.month()).thenReturn(3);

        LocalDate d1 = LocalDate.of(2026, 3, 1);
        LocalDate d2 = LocalDate.of(2026, 3, 2);
        when(support.allDaysOfMonth(2026, 3)).thenReturn(List.of(d1, d2));

        TimesheetSources sources = mock(TimesheetSources.class);
        EmployeeTimeSheetModel employee = mock(EmployeeTimeSheetModel.class);

        when(employee.getId()).thenReturn(7L);
        when(employee.getCalendarNormMinutes()).thenReturn(0L);
        when(sources.getEmployees()).thenReturn(List.of(employee));

        when(sources.getAbsences()).thenReturn(List.of());
        when(sources.getWorkTimes()).thenReturn(List.of());
        when(sources.getShifts()).thenReturn(List.of());

        when(dayResolver.resolve(any(DayBuildContext.class)))
            .thenReturn(new EmptyDayDto());

        TimesheetSummaryDto summary = TimesheetSummaryDto.builder().build();
        when(summaryMapper.toSummary(anyLong(), anyLong())).thenReturn(summary);

        when(employeeTimesheetMapper.toEmployeeTimesheet(eq(employee), anyList(), eq(summary)))
            .thenReturn(employeeDto("Dev", "Any"));

        ArgumentCaptor<DayBuildContext> captor = ArgumentCaptor.forClass(DayBuildContext.class);

        builder.build(request, sources);

        verify(dayResolver, times(2))
            .resolve(captor.capture());

        List<DayBuildContext> contexts = captor.getAllValues();
        assertThat(contexts.get(0).key()).isEqualTo(new EmployeeDateKey(7L, d1));
        assertThat(contexts.get(1).key()).isEqualTo(new EmployeeDateKey(7L, d2));
    }

}
