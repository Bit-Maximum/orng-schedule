package plugin.orng.schedule.service;

import java.time.*;
import java.time.temporal.*;
import java.util.*;
import java.util.stream.*;

import feign.*;
import lombok.*;
import org.springframework.stereotype.*;
import org.springframework.util.*;

import plugin.orng.employee.dto.*;
import plugin.orng.office.dto.*;
import plugin.orng.schedule.aggregator.utils.*;
import plugin.orng.schedule.client.*;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.exception.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.repository.*;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private static final int WORKING_DAYS_IN_WEEK = 5;

    private static final DayOfWeek WEEK_START = DayOfWeek.MONDAY;

    private final ScheduleExternalDataService scheduleExternalDataService;

    private final ScheduleEmployeeSelectionService scheduleEmployeeSelectionService;

    private final TimeSheetAggregationSupport timeSheetAggregationSupport;

    private final WorkTimeRepository workTimeRepository;

    private final ShiftRepository shiftRepository;

    public MonthlyStatisticsModel getMonthlyStatistics(
        Long officeId,
        Long regionId,
        int year,
        int month
    ) {
        validateOfficeOrRegion(officeId, regionId);

        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate from = yearMonth.atDay(1);
        LocalDate to = yearMonth.atEndOfMonth();

        StatisticsSelectionData sourceData = selectEmployeesAndWorkTimes(
            officeId,
            regionId,
            from,
            to
        );

        long workingDaysInMonth = timeSheetAggregationSupport.countWorkingDaysInMonth(year, month);
        Map<Long, Long> actualByEmployee = groupActualMinutesByEmployee(sourceData.workTimes());

        long totalPlanMinutes = 0L;
        long totalActualMinutes = 0L;
        long totalOvertimeMinutes = 0L;
        long totalMissingMinutes = 0L;

        for (EmployeeResponseDto e : sourceData.employees()) {
            long planEmp = calculateEmployeePlanMinutes(e, workingDaysInMonth);
            long actualEmp = actualByEmployee.getOrDefault(e.getId(), 0L);

            totalPlanMinutes += planEmp;
            totalActualMinutes += actualEmp;
            totalOvertimeMinutes += Math.max(actualEmp - planEmp, 0L);
            totalMissingMinutes += Math.max(planEmp - actualEmp, 0L);
        }

        return new MonthlyStatisticsModel(
            Duration.ofMinutes(totalPlanMinutes),
            Duration.ofMinutes(totalActualMinutes),
            Duration.ofMinutes(totalOvertimeMinutes),
            Duration.ofMinutes(totalMissingMinutes)
        );
    }

    public WeeklyStatisticsModel getWeeklyStatistics(Long officeId, Long regionId, LocalDate date) {
        validateOfficeOrRegion(officeId, regionId);

        LocalDate from = weekStart(date);
        LocalDate to = weekEnd(date);

        StatisticsSelectionData sourceData = selectEmployeesAndWorkTimes(
            officeId,
            regionId,
            from,
            to
        );

        List<EmployeeResponseDto> employees = sourceData.employees();
        List<WorkTimeEntity> workTimes = sourceData.workTimes();

        Map<Long, EmployeeResponseDto> employeeById = employees.stream()
            .collect(Collectors.toMap(EmployeeResponseDto::getId, e -> e));

        long dailyPlanMinutes = employees.stream()
            .map(EmployeeResponseDto::getWorkingNorm)
            .filter(Objects::nonNull)
            .mapToLong(norm -> Math.floorDiv(norm.getWeeklyMinutes(), WORKING_DAYS_IN_WEEK))
            .sum();

        Map<LocalDate, Long> actualMinutesByDate = groupActualMinutesByDate(workTimes);

        Map<LocalDate, Set<Long>> shiftEmployeeIdsByDate;
        Set<Integer> workingDays;

        if (officeId != null) {
            shiftEmployeeIdsByDate = fetchShiftEmployeeIdsByDate(officeId, employees, from, to);

            workingDays = scheduleExternalDataService.fetchWorkingHoursOrThrow(officeId).stream()
                .map(WorkingHoursDto::getDayOfWeek)
                .collect(Collectors.toSet());
        } else {
            List<Long> officeIds = scheduleExternalDataService.fetchOfficesByRegionIdOrThrow(
                    regionId)
                .stream()
                .map(OfficeDto::getId)
                .toList();

            shiftEmployeeIdsByDate = fetchShiftEmployeeIdsByDate(officeIds, employees, from, to);

            workingDays = officeIds.stream()
                .flatMap(id -> scheduleExternalDataService.fetchWorkingHoursOrThrow(id).stream())
                .map(WorkingHoursDto::getDayOfWeek)
                .collect(Collectors.toSet());
        }

        List<DailyStatisticsModel> dailyData = new ArrayList<>();
        long totalPlanMinutes = 0L;
        long totalActualMinutes = 0L;

        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            boolean isWorkingDay = workingDays.contains(d.getDayOfWeek().getValue());

            long planMinutesForDay = isWorkingDay ? dailyPlanMinutes : 0L;
            long actualMinutesForDay = actualMinutesByDate.getOrDefault(d, 0L);

            totalPlanMinutes += planMinutesForDay;
            totalActualMinutes += actualMinutesForDay;

            Set<Long> employeeIdsForDay = shiftEmployeeIdsByDate.getOrDefault(d, Set.of());
            List<PositionStatisticsModel> positionsForDay =
                buildPositionsForEmployeeIds(employeeIdsForDay, employeeById);

            dailyData.add(new DailyStatisticsModel(
                d,
                Duration.ofMinutes(actualMinutesForDay),
                positionsForDay
            ));
        }

        return new WeeklyStatisticsModel(
            Duration.ofMinutes(totalPlanMinutes),
            Duration.ofMinutes(totalActualMinutes),
            dailyData
        );
    }

    public List<EmployeeStatisticsModel> getEmployeeStatistics(
        Long officeId,
        Long regionId,
        LocalDate date
    ) {
        validateOfficeOrRegion(officeId, regionId);

        LocalDate from = weekStart(date);
        LocalDate to = weekEnd(date);

        StatisticsSelectionData data = selectEmployeesAndWorkTimes(
            officeId,
            regionId,
            from,
            to
        );

        Map<Long, Long> actualMinutesByEmployee =
            groupActualMinutesByEmployee(data.workTimes());

        return data.employees().stream()
            .map(e -> {
                int weeklyMinutes = e.getWorkingNorm().getWeeklyMinutes();
                long actualMinutes = actualMinutesByEmployee.getOrDefault(e.getId(), 0L);

                return new EmployeeStatisticsModel(
                    e.getFullName(),
                    Duration.ofMinutes(weeklyMinutes),
                    Duration.ofMinutes(actualMinutes)
                );
            })
            .toList();
    }

    private LocalDate weekStart(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(WEEK_START));
    }

    private LocalDate weekEnd(LocalDate date) {
        return weekStart(date).plusDays(6);
    }

    private long calculateEmployeePlanMinutes(
        EmployeeResponseDto employee,
        long workingDaysInMonth
    ) {
        int weeklyMinutes = employee.getWorkingNorm().getWeeklyMinutes();
        long minutesPerDay = Math.floorDiv(weeklyMinutes, WORKING_DAYS_IN_WEEK);
        return minutesPerDay * workingDaysInMonth;
    }

    private Map<LocalDate, Set<Long>> fetchShiftEmployeeIdsByDate(
        Long officeId,
        List<EmployeeResponseDto> employees,
        LocalDate from,
        LocalDate to
    ) {
        List<Long> employeeIds = employees.stream()
            .map(EmployeeResponseDto::getId)
            .toList();

        List<ShiftEntity> shifts = shiftRepository.findOfficeShiftsByEmployeesInRange(
            officeId,
            employeeIds,
            from,
            to
        );

        return shifts.stream()
            .collect(Collectors.groupingBy(
                ShiftEntity::getScheduledOn,
                Collectors.mapping(ShiftEntity::getEmployeeId, Collectors.toSet()))
            );
    }

    private Map<LocalDate, Set<Long>> fetchShiftEmployeeIdsByDate(
        List<Long> officeIds,
        List<EmployeeResponseDto> employees,
        LocalDate from,
        LocalDate to
    ) {
        List<Long> employeeIds = employees.stream()
            .map(EmployeeResponseDto::getId)
            .toList();

        List<ShiftEntity> shifts = shiftRepository.findRegionShiftsByEmployeesInRange(
            officeIds,
            employeeIds,
            from,
            to
        );

        return shifts.stream()
            .collect(Collectors.groupingBy(
                ShiftEntity::getScheduledOn,
                Collectors.mapping(ShiftEntity::getEmployeeId, Collectors.toSet())
            ));
    }

    private List<WorkTimeEntity> fetchWorkTimes(
        Long officeId,
        List<EmployeeResponseDto> employees,
        LocalDate from,
        LocalDate to
    ) {
        List<Long> employeeIds = employees.stream()
            .map(EmployeeResponseDto::getId)
            .toList();

        return workTimeRepository.findAllByEmployeesInOffice(officeId, employeeIds, from, to);
    }

    private List<WorkTimeEntity> fetchWorkTimes(
        List<Long> officeIds,
        List<EmployeeResponseDto> employees,
        LocalDate from,
        LocalDate to
    ) {
        List<Long> employeeIds = employees.stream()
            .map(EmployeeResponseDto::getId)
            .toList();

        return workTimeRepository.findAllByEmployeesInOffices(
            employeeIds,
            officeIds,
            from,
            to
        );
    }

    private Map<Long, Long> groupActualMinutesByEmployee(List<WorkTimeEntity> workTimeEntities) {
        return workTimeEntities.stream()
            .collect(Collectors.groupingBy(
                WorkTimeEntity::getEmployeeId,
                Collectors.summingLong(WorkTimeEntity::getWorkedMinutes)
            ));
    }

    private Map<LocalDate, Long> groupActualMinutesByDate(List<WorkTimeEntity> workTimeEntities) {
        return workTimeEntities.stream()
            .collect(Collectors.groupingBy(
                WorkTimeEntity::getDateOn,
                Collectors.summingLong(WorkTimeEntity::getWorkedMinutes)
            ));
    }

    private List<PositionStatisticsModel> buildPositionsForEmployeeIds(
        Set<Long> employeeIds,
        Map<Long, EmployeeResponseDto> employeeById
    ) {
        if (CollectionUtils.isEmpty(employeeIds)) {
            return List.of();
        }

        return employeeIds.stream()
            .map(employeeById::get)
            .filter(Objects::nonNull)
            .collect(Collectors.groupingBy(
                e -> e.getPosition().getName(),
                Collectors.counting()
            ))
            .entrySet()
            .stream()
            .sorted(Map.Entry.comparingByKey())
            .map(e -> new PositionStatisticsModel(e.getKey(), Math.toIntExact(e.getValue())))
            .toList();
    }

    private void validateOfficeOrRegion(Long officeId, Long regionId) {

        boolean office = officeId != null;
        boolean region = regionId != null;

        if (office == region) {
            throw ScheduleExceptionFabric.badRequest(
                "Необходимо указать либо officeId либо regionId"
            );
        }
    }

    private StatisticsSelectionData selectEmployeesAndWorkTimes(
        Long officeId,
        Long regionId,
        LocalDate from,
        LocalDate to
    ) {
        List<EmployeeResponseDto> employees;
        List<WorkTimeEntity> workTimes;

        if (officeId == null) {
            ScheduleEmployeeSelectionService.RegionEmployeeSelection selection =
                scheduleEmployeeSelectionService.findEmployeesByRegionId(regionId, from, to);

            employees = selection.employees();
            workTimes = fetchWorkTimes(
                selection.officeIds(),
                employees,
                from,
                to
            );
        } else {
            employees = scheduleEmployeeSelectionService.findEmployeesByOfficeId(
                officeId,
                from,
                to
            );

            workTimes = fetchWorkTimes(
                officeId,
                employees,
                from,
                to
            );
        }

        return new StatisticsSelectionData(employees, workTimes);
    }

    private record StatisticsSelectionData(
        List<EmployeeResponseDto> employees,
        List<WorkTimeEntity> workTimes
    ) {

    }

}
