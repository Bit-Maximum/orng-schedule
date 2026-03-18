package plugin.orng.schedule.service;

import java.time.*;
import java.util.*;
import java.util.stream.*;

import feign.*;
import lombok.*;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.*;

import plugin.orng.employee.dto.*;
import plugin.orng.schedule.client.*;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.exception.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.repository.*;

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleMapper scheduleMapper;

    private final ShiftRepository shiftRepository;

    private final AbsenceRepository absenceRepository;

    private final ScheduleExternalDataService scheduleExternalDataService;

    private final ScheduleEmployeeSelectionService scheduleEmployeeSelectionService;

    @Transactional(readOnly = true)
    public ScheduleModel getOfficeScheduleByOffice(
        Long officeId,
        Long positionId,
        int year,
        int month
    ) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();

        List<Long> employeeIdsAttachedToOffice =
            scheduleExternalDataService.fetchEmployeeIdsByOfficeIdOrThrow(officeId);

        Set<Long> attachedEmployeeIdsSet = new HashSet<>(employeeIdsAttachedToOffice);

        List<EmployeeResponseDto> employees =
            scheduleEmployeeSelectionService.findEmployeesByOfficeId(
                officeId,
                positionId,
                from,
                to,
                null
            );

        if (employees.isEmpty()) {
            return scheduleMapper.toModel(Collections.emptyMap());
        }

        List<Long> empIds = employees.stream()
            .map(EmployeeResponseDto::getId)
            .toList();

        List<ShiftEntity> shifts = shiftRepository
            .findOfficeShiftsByEmployeesInRange(officeId, empIds, from, to);

        Map<Long, List<ShiftEntity>> shiftsByEmployee =
            shifts.stream()
                .collect(Collectors.groupingBy(
                    ShiftEntity::getEmployeeId,
                    LinkedHashMap::new,
                    Collectors.toList()
                ));

        List<AbsenceEntity> absences =
            absenceRepository.findEmployeesAbsencesInRange(empIds, from, to);

        Map<Long, List<AbsenceEntity>> absencesByEmployee =
            absences.stream()
                .collect(Collectors.groupingBy(
                    AbsenceEntity::getEmployeeId,
                    LinkedHashMap::new,
                    Collectors.toList()
                ));

        Map<String, List<EmployeeScheduleModel>> data =
            employees.stream()
                .collect(Collectors.groupingBy(
                    emp -> emp.getPosition().getName(),
                    LinkedHashMap::new,
                    Collectors.mapping(
                        emp -> scheduleMapper.toModel(
                            emp,
                            attachedEmployeeIdsSet,
                            shiftsByEmployee,
                            absencesByEmployee),
                        Collectors.toList()
                    )
                ));

        return scheduleMapper.toModel(data);
    }

    @Transactional(readOnly = true)
    public ScheduleModel getOfficeScheduleByRegion(
        Long regionId,
        Long positionId,
        int year,
        int month
    ) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();

        List<EmployeeResponseDto> employees =
            scheduleExternalDataService.fetchEmployeesByRegionIdOrThrow(regionId, positionId);
        if (employees.isEmpty()) {
            return scheduleMapper.toModel(new LinkedHashMap<>());
        }

        List<Long> employeeIds = employees.stream()
            .map(EmployeeResponseDto::getId)
            .distinct()
            .toList();

        List<ShiftEntity> shifts = shiftRepository.findEmployeesShiftsInRange(
            employeeIds,
            from,
            to);
        Map<Long, List<ShiftEntity>> shiftsByEmployee = shifts.stream()
            .collect(Collectors.groupingBy(ShiftEntity::getEmployeeId));

        List<AbsenceEntity> absences = absenceRepository.findEmployeesAbsencesInRange(
            employeeIds,
            from,
            to);
        Map<Long, List<AbsenceEntity>> absencesByEmployee = absences.stream()
            .collect(Collectors.groupingBy(AbsenceEntity::getEmployeeId));

        Map<String, List<EmployeeScheduleModel>> data = employees.stream()
            .collect(Collectors.groupingBy(
                e -> e.getPosition().getName(),
                LinkedHashMap::new,
                Collectors.mapping(
                    e -> scheduleMapper.toModel(
                        e,
                        null,
                        shiftsByEmployee,
                        absencesByEmployee),
                    Collectors.toList()
                )
            ));

        return scheduleMapper.toModel(data);
    }

    @Transactional(readOnly = true)
    public EmployeeScheduleModel getEmployeeSchedule(Long employeeId, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();

        EmployeeResponseDto employee =
            scheduleExternalDataService.fetchEmployeeByEmployeeIdOrThrow(employeeId);

        List<ShiftEntity> shifts =
            shiftRepository.findEmployeeShiftsInRange(employeeId, from, to);

        List<AbsenceEntity> absences =
            absenceRepository.findEmployeeAbsencesInRange(employeeId, from, to);

        return scheduleMapper.toModel(employee, null, shifts, absences);
    }

}
