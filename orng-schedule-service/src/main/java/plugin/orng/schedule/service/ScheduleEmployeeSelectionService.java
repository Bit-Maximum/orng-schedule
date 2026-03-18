package plugin.orng.schedule.service;

import java.time.*;
import java.util.*;
import java.util.stream.*;

import lombok.*;
import org.springframework.stereotype.*;

import plugin.orng.employee.dto.*;
import plugin.orng.office.dto.*;
import plugin.orng.schedule.repository.*;

@Service
@RequiredArgsConstructor
public class ScheduleEmployeeSelectionService {

    private final ShiftRepository shiftRepository;

    private final ScheduleExternalDataService scheduleExternalDataService;

    public List<EmployeeResponseDto> findEmployeesByOfficeId(
        Long officeId,
        Long positionId,
        LocalDate from,
        LocalDate to,
        Boolean substitutionGroup
    ) {
        List<Long> employeeIds;

        if (YearMonth.from(from).isBefore(YearMonth.now())) {
            employeeIds = shiftRepository.findOfficeEmployeeIdsWithShiftsInRange(
                officeId,
                from,
                to
            );
        } else {
            List<Long> employeeIdsAttachedToOffice =
                scheduleExternalDataService.fetchEmployeeIdsByOfficeIdOrThrow(officeId);

            List<Long> employeeIdsFromShifts =
                shiftRepository.findOfficeEmployeeIdsWithShiftsInRange(
                    officeId,
                    from,
                    to
                );

            employeeIds = Stream.concat(
                    employeeIdsAttachedToOffice.stream(),
                    employeeIdsFromShifts.stream()
                )
                .distinct()
                .toList();
        }

        return scheduleExternalDataService.fetchEmployeesByIdsOrThrow(
            employeeIds,
            positionId,
            substitutionGroup
        );
    }

    public RegionEmployeeSelection findEmployeesByRegionId(
        Long regionId,
        LocalDate from,
        LocalDate to
    ) {
        List<Long> officeIds = scheduleExternalDataService.fetchOfficesByRegionIdOrThrow(regionId)
            .stream()
            .map(OfficeDto::getId)
            .toList();

        if (officeIds.isEmpty()) {
            return new RegionEmployeeSelection(List.of(), List.of());
        }

        List<Long> employeeIds;

        if (YearMonth.from(from).isBefore(YearMonth.now())) {
            employeeIds = shiftRepository.findEmployeeIdsWithShiftsInOfficesRange(
                officeIds,
                from,
                to
            );
        } else {
            List<Long> regionEmployeeIds = scheduleExternalDataService
                .fetchEmployeesByRegionIdOrThrow(regionId, null)
                .stream()
                .map(EmployeeResponseDto::getId)
                .toList();

            List<Long> shiftEmployeeIds = shiftRepository.findEmployeeIdsWithShiftsInOfficesRange(
                officeIds,
                from,
                to
            );

            employeeIds = Stream.concat(regionEmployeeIds.stream(), shiftEmployeeIds.stream())
                .distinct()
                .toList();
        }

        if (employeeIds.isEmpty()) {
            return new RegionEmployeeSelection(List.of(), officeIds);
        }

        List<EmployeeResponseDto> employees = scheduleExternalDataService.fetchEmployeesByIdsOrThrow(
            employeeIds,
            null,
            true
        );

        return new RegionEmployeeSelection(employees, officeIds);
    }

    public List<EmployeeResponseDto> findEmployeesByOfficeId(
        Long officeId,
        LocalDate from,
        LocalDate to
    ) {
        return findEmployeesByOfficeId(officeId, null, from, to, false);
    }

    public record RegionEmployeeSelection(
        List<EmployeeResponseDto> employees,
        List<Long> officeIds
    ) {

    }

}
