package plugin.orng.schedule.aggregator;

import java.util.*;

import lombok.*;
import org.springframework.stereotype.*;

import plugin.orng.employee.dto.*;
import plugin.orng.schedule.aggregator.base.*;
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

@Service
@RequiredArgsConstructor
public class TimeSheetAggregatorImpl implements TimeSheetAggregator {

    private final ScheduleTimeProperties props;

    private final OfficeFacade officeFacade;

    private final EmployeeFacade employeeFacade;

    private final AbsenceService absenceService;

    private final ShiftService shiftService;

    private final WorkTimeService workTimeService;

    private final TimeSheetAggregationSupport support;

    private final TimeSheetResponseBuilder builder;

    private final EmployeeSearchResolver searchResolver;

    @Override
    public TimesheetResponseDto buildTimeSheetByOffice(
        long officeId,
        Long positionId,
        int year,
        int month
    ) {
        DateRange searchRange = support.resolveShiftDateRange(year, month);
        List<EmployeeTimeSheetModel> employees = findEmployeesOfOffice(
            officeId,
            positionId,
            searchRange
        );

        if (employees.isEmpty()) {
            return TimesheetResponseDto.builder()
                .data(new HashMap<>())
                .build();
        }

        calculateNorms(employees, year, month);
        List<Long> foundEmployeeId = employees.stream()
            .map(EmployeeTimeSheetModel::getId)
            .toList();

        List<AbsenceModel> absences = absenceService.getAbsencesByEmployeeIdsForPeriod(
            foundEmployeeId,
            searchRange.startDate(),
            searchRange.endDate()
        );

        List<EmployeeShiftsModel> shifts = shiftService.getShifts(
            officeId,
            foundEmployeeId,
            searchRange.startDate(),
            searchRange.endDate()
        );

        List<WorkTimeModel> workTimes = workTimeService.findAllByEmployeesInOffice(
            officeId,
            foundEmployeeId,
            searchRange
        );
        return builder.build(
            new TimesheetRequest(year, month),
            TimesheetSources.builder()
                .employees(employees)
                .absences(absences)
                .workTimes(workTimes)
                .shifts(shifts)
                .build()
        );
    }

    @Override
    public TimesheetResponseDto buildTimeSheetByRegion(
        long regionId,
        TimeSheetRequestModel request
    ) {
        List<EmployeeTimeSheetModel> employees = findSubstitutionGroupByRegion(
            regionId,
            request.positionId()
        );
        calculateNorms(employees, request.year(), request.month());

        DateRange searchRange = support.resolveShiftDateRange(request.year(), request.month());
        List<Long> foundEmployeeId = employees.stream()
            .map(EmployeeTimeSheetModel::getId)
            .toList();

        List<AbsenceModel> absences = absenceService.getAbsencesByEmployeeIdsForPeriod(
            foundEmployeeId,
            searchRange.startDate(),
            searchRange.endDate()
        );

        List<EmployeeShiftsModel> shifts = shiftService.getShiftsByEmployees(
            foundEmployeeId,
            searchRange.startDate(),
            searchRange.endDate()
        );

        List<WorkTimeModel> workTimes = workTimeService.findAllByEmployees(
            foundEmployeeId,
            searchRange
        );
        return builder.build(
            new TimesheetRequest(request.year(), request.month()),
            TimesheetSources.builder()
                .employees(employees)
                .absences(absences)
                .workTimes(workTimes)
                .shifts(shifts)
                .build()
        );
    }

    private List<EmployeeTimeSheetModel> findSubstitutionGroupByRegion(
        long regionId,
        Long positionId
    ) {
        EmployeeFilterRequestDto filter = new EmployeeFilterRequestDto();
        filter.setRegionId(regionId);
        filter.setSubstitutionGroup(true);
        filter.setSize(props.getEmployeeRequestPageSize());
        if (positionId != null) {
            filter.setPositionId(List.of(positionId));
        }

        return employeeFacade.findAllPagesForTimeSheet(filter);
    }

    private List<EmployeeTimeSheetModel> findEmployeesOfOffice(
        long officeId,
        Long positionId,
        DateRange searchRange
    ) {
        Set<Long> employeeIds = searchResolver.resolve(
            new EmployeeSearchContext(
                officeId,
                searchRange
            )
        );

        if (employeeIds.isEmpty()) {
            return List.of();
        }

        EmployeeFilterRequestDto filter = new EmployeeFilterRequestDto();
        filter.setId(List.copyOf(employeeIds));
        filter.setSize(employeeIds.size());
        filter.setSubstitutionGroup(false);
        if (positionId != null) {
            filter.setPositionId(List.of(positionId));
        }

        return employeeFacade.findForTimeSheet(filter);
    }

    private void calculateNorms(
        List<EmployeeTimeSheetModel> employees,
        int year,
        int month
    ) {
        long workingDaysInMonth = support.countWorkingDaysInMonth(year, month);
        long workDaysPerWeek = props.getWorkDaysOfWeek().size();

        employees.forEach(e -> applyNorms(e, workDaysPerWeek, workingDaysInMonth));
    }

    private void applyNorms(
        EmployeeTimeSheetModel employee,
        long workDaysPerWeek,
        long workingDaysInMonth
    ) {
        long daily = employee.getWeeklyMinutes() / workDaysPerWeek;
        long monthly = daily * workingDaysInMonth;

        employee.setDailyNormMinutes(daily);
        employee.setCalendarNormMinutes(monthly);
    }

}
