package plugin.orng.schedule.service;

import java.util.*;
import java.util.function.*;
import java.util.stream.*;

import feign.*;
import lombok.*;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.*;

import plugin.orng.catalog.dto.*;
import plugin.orng.catalog.filter.*;
import plugin.orng.employee.dto.*;
import plugin.orng.office.dto.*;
import plugin.orng.office.filter.*;
import plugin.orng.schedule.client.*;
import plugin.orng.schedule.exception.*;

@Service
@RequiredArgsConstructor
public class ScheduleExternalDataService {

    private final CityClient cityClient;

    private final OfficeClient officeClient;

    private final EmployeeClient employeeClient;

    private final WorkingHoursClient workingHoursClient;

    public List<OfficeDto> fetchOfficesByRegionIdOrThrow(Long regionId) {
        try {
            OfficeFilter filter = new OfficeFilter()
                .setRegionId(List.of(regionId));

            List<OfficeDto> offices = officeClient.findAll(filter, 0, 200).getContent();
            return offices != null
                ? offices
                : List.of();
        } catch (FeignException e) {
            throw ScheduleExceptionFabric.upstreamService(
                "Не удалось получить информацию об офисах из сервиса офисов"
            );
        }
    }

    public List<Long> fetchEmployeeIdsByOfficeIdOrThrow(Long officeId) {
        try {
            List<Long> body = officeClient.findEmployeeIdsByOffice(officeId).getBody();
            return body != null
                ? body
                : List.of();
        } catch (FeignException ex) {
            throw ScheduleExceptionFabric.upstreamService(
                "Не удалось получить идентификаторы сотрудников из сервиса офисов"
            );
        }
    }

    public List<EmployeeResponseDto> fetchEmployeesByIdsOrThrow(
        List<Long> employeeIds,
        Long positionId,
        Boolean substitutionGroup
    ) {
        if (employeeIds == null || employeeIds.isEmpty()) {
            return List.of();
        }

        try {
            EmployeeFilterRequestDto filter = new EmployeeFilterRequestDto()
                .setId(employeeIds)
                .setPositionId(positionId != null ? List.of(positionId) : null)
                .setSubstitutionGroup(substitutionGroup)
                .setPage(0)
                .setSize(employeeIds.size());

            List<EmployeeResponseDto> employees = employeeClient.findEmployees(filter).getContent();
            return employees != null
                ? employees
                : List.of();

        } catch (FeignException ex) {
            throw ScheduleExceptionFabric.upstreamService(
                "Не удалось получить сотрудников из сервиса сотрудников"
            );
        }
    }

    public List<EmployeeResponseDto> fetchEmployeesByRegionIdOrThrow(
        Long regionId,
        Long positionId
    ) {
        try {
            EmployeeFilterRequestDto filter = new EmployeeFilterRequestDto()
                .setRegionId(regionId)
                .setPositionId(positionId != null ? List.of(positionId) : null)
                .setSubstitutionGroup(true);

            List<EmployeeResponseDto> employees = employeeClient.findEmployees(filter).getContent();
            return employees != null ?
                employees
                : List.of();

        } catch (FeignException ex) {
            throw ScheduleExceptionFabric.upstreamService(
                "Не удалось получить сотрудников из сервиса сотрудников"
            );
        }
    }

    public EmployeeResponseDto fetchEmployeeByEmployeeIdOrThrow(Long employeeId) {
        return fetchEmployeesByIdsOrThrow(List.of(employeeId), null, null).stream()
            .findFirst()
            .orElseThrow(() -> ScheduleExceptionFabric.badRequest(
                "Сотрудник с ID " + employeeId + " не найден"
            ));
    }

    @Cacheable(cacheNames = "workingHoursByOfficeId", key = "#officeId")
    public List<WorkingHoursDto> fetchWorkingHoursOrThrow(Long officeId) {
        try {
            List<WorkingHoursDto> workingHours = workingHoursClient.findAllByOfficeId(officeId);
            return workingHours != null
                ? workingHours
                : List.of();
        } catch (FeignException ex) {
            throw ScheduleExceptionFabric.upstreamService(
                "Из службы офисов не удалось получить рабочие часы офиса: " + officeId
            );
        }
    }

    public Map<Long, CityDto> fetchCitiesOrThrow(Set<Long> cityIds) {
        if (cityIds == null || cityIds.isEmpty()) {
            return Map.of();
        }

        try {
            CityFilter filter = new CityFilter().setId(new ArrayList<>(cityIds));
            CatalogPageResponseDto<CityDto> page = cityClient.findAll(filter, 0, cityIds.size());

            if (page == null || page.getContent() == null || page.getContent().isEmpty()) {
                return Map.of();
            }

            return page.getContent().stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                    CityDto::getId,
                    Function.identity(), (a, b) -> a,
                    LinkedHashMap::new
                ));
        } catch (FeignException ex) {
            throw ScheduleExceptionFabric.upstreamService(
                "Не удалось получить список городов из сервиса справочников"
            );
        }
    }

    public Map<Long, OfficeDto> fetchOfficesOrThrow(Set<Long> officeIds) {
        if (officeIds == null || officeIds.isEmpty()) {
            return Map.of();
        }

        try {
            OfficeFilter filter = new OfficeFilter().setId(new ArrayList<>(officeIds));
            OfficePageResponseDto<OfficeDto> page = officeClient.findAll(
                filter,
                0,
                officeIds.size());

            if (page == null || page.getContent() == null || page.getContent().isEmpty()) {
                return Map.of();
            }

            return page.getContent().stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                    OfficeDto::getId,
                    Function.identity(), (a, b) -> a,
                    LinkedHashMap::new
                ));
        } catch (FeignException ex) {
            throw ScheduleExceptionFabric.upstreamService(
                "Не удалось получить список офисов из сервиса офисов"
            );
        }
    }

}
