package plugin.orng.schedule.aggregator.utils;

import java.time.*;
import java.util.*;
import java.util.stream.*;

import lombok.*;
import org.springframework.stereotype.*;

import plugin.orng.schedule.aggregator.utils.model.*;
import plugin.orng.schedule.aggregator.utils.strategy.*;
import plugin.orng.schedule.client.model.*;
import plugin.orng.schedule.dto.timesheet.*;
import plugin.orng.schedule.mapper.timesheet.*;
import plugin.orng.schedule.model.*;

@Component
@RequiredArgsConstructor
public class TimeSheetResponseBuilder {

    private final TimeSheetAggregationSupport support;

    private final EmployeeTimesheetMapper employeeTimesheetMapper;

    private final TimesheetSummaryMapper summaryMapper;

    private final DayStrategyResolver dayResolver;

    public TimesheetResponseDto build(
        TimesheetRequest request,
        TimesheetSources sources
    ) {

        Map<EmployeeDateKey, AbsenceModel> absenceByKey =
            TimeSheetIndexer.indexAbsences(sources.getAbsences());

        Map<EmployeeDateKey, WorkTimeModel> workTimeByKey =
            TimeSheetIndexer.indexWorkTimes(sources.getWorkTimes());

        Map<EmployeeDateKey, PlannedShiftModel> plannedMinutesByKey =
            TimeSheetIndexer.indexPlannedShift(sources.getShifts());

        List<LocalDate> monthDays = support.allDaysOfMonth(request.year(), request.month());

        List<EmployeeTimesheetDto> employeeDtos = sources.getEmployees().stream()
            .map(employee -> buildEmployeeDto(
                employee,
                monthDays,
                absenceByKey,
                workTimeByKey,
                plannedMinutesByKey))
            .toList();

        Map<String, List<EmployeeTimesheetDto>> data = employeeDtos.stream()
            .collect(Collectors.groupingBy(
                dto -> dto.getPosition().getName(),
                Collectors.collectingAndThen(
                    Collectors.toList(), list -> {
                        list.sort(Comparator.comparing(
                            EmployeeTimesheetDto::getFullName,
                            String.CASE_INSENSITIVE_ORDER));
                        return list;
                    })
            ));

        return TimesheetResponseDto.builder()
            .data(data)
            .build();
    }

    private EmployeeTimesheetDto buildEmployeeDto(
        EmployeeTimeSheetModel employee,
        List<LocalDate> monthDays,
        Map<EmployeeDateKey, AbsenceModel> absences,
        Map<EmployeeDateKey, WorkTimeModel> workTimes,
        Map<EmployeeDateKey, PlannedShiftModel> shiftMinutes
    ) {
        long employeeId = employee.getId();
        List<DayDto> days = new ArrayList<>(monthDays.size());

        monthDays.forEach(day -> {
            EmployeeDateKey key = new EmployeeDateKey(employeeId, day);
            DayBuildContext context = new DayBuildContext(
                key,
                absences,
                workTimes,
                shiftMinutes
            );

            days.add(dayResolver.resolve(context));
        });

        long totalMinutes = days.stream()
            .filter(WorkDayDto.class::isInstance)
            .map(WorkDayDto.class::cast)
            .mapToLong(WorkDayDto::getWorkedMinutes)
            .sum();

        long absenceDaysCount = days.stream()
            .filter(AbsenceDayDto.class::isInstance)
            .count();

        long normMinutes = Math.max(
            employee.getCalendarNormMinutes() - employee.getDailyNormMinutes() * absenceDaysCount,
            0
        );
        TimesheetSummaryDto summary = summaryMapper.toSummary(normMinutes, totalMinutes);

        return employeeTimesheetMapper.toEmployeeTimesheet(employee, days, summary);
    }

}
