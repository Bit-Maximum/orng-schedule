package plugin.orng.schedule.client.facade;

import java.util.*;

import feign.*;
import lombok.*;
import lombok.extern.slf4j.*;
import org.springframework.stereotype.*;

import plugin.orng.employee.dto.*;
import plugin.orng.schedule.client.*;
import plugin.orng.schedule.client.mapper.*;
import plugin.orng.schedule.client.model.*;
import plugin.orng.schedule.exception.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmployeeFacade {

    private final EmployeeClient employeeClient;

    private final EmployeeMapper employeeMapper;

    public List<EmployeeTimeSheetModel> findForTimeSheet(EmployeeFilterRequestDto filter) {
        try {
            PageResponseDto<EmployeeResponseDto> response = employeeClient.findEmployees(filter);

            if (response == null) {
                log.trace("(!) Employee service return null");
                return List.of();
            }

            return employeeMapper.toModelsList(response.getContent());

        } catch (FeignException.NotFound ex) {
            log.trace("(!) Employee service return NotFound", ex);
            throw ScheduleExceptionFabric.upstreamService(
                "Указанные сотрудники не найдены в сервисе Сотрудников"
            );
        } catch (FeignException ex) {
            log.trace("(!) Employee service unknown exception", ex);
            throw ScheduleExceptionFabric.upstreamService(
                "Не удалось получить информацию из сервиса Сотрудников"
            );
        }
    }

    public List<EmployeeTimeSheetModel> findAllPagesForTimeSheet(EmployeeFilterRequestDto filter) {
        try {
            return collectEmployeesAllPages(filter);

        } catch (FeignException.NotFound ex) {
            log.trace("(!) Employee service return NotFound", ex);
            throw ScheduleExceptionFabric.upstreamService(
                "Указанные сотрудники не найдены в сервисе Сотрудников"
            );
        } catch (FeignException ex) {
            log.trace("(!) Employee service unknown exception", ex);
            throw ScheduleExceptionFabric.upstreamService(
                "Не удалось получить информацию из сервиса Сотрудников"
            );
        }
    }

    private List<EmployeeTimeSheetModel> collectEmployeesAllPages(EmployeeFilterRequestDto filter) {
        PageResponseDto<EmployeeResponseDto> response = employeeClient.findEmployees(filter);
        if (response == null) {
            log.trace("(!) Employee service return null");
            return List.of();
        }

        List<EmployeeTimeSheetModel> result = new ArrayList<>(
            employeeMapper.toModelsList(response.getContent())
        );

        int pageNumber = response.getPage().getNumber();
        int totalPages = response.getPage().getTotalPages();
        EmployeeFilterRequestDto nextFilter = getNextPageFilter(filter);

        while (pageNumber + 1 < totalPages) {
            pageNumber++;

            response = employeeClient.findEmployees(nextFilter);

            if (response == null) {
                log.trace("(!) Employee service return null on page {}", pageNumber);
                return List.of();
            }

            nextFilter = getNextPageFilter(filter);
            totalPages = response.getPage().getTotalPages();
            result.addAll(employeeMapper.toModelsList(response.getContent()));
        }

        return result;
    }

    private EmployeeFilterRequestDto getNextPageFilter(EmployeeFilterRequestDto filter) {
        return new EmployeeFilterRequestDto()
            .setPage(filter.getPage() + 1)
            .setSize(filter.getSize())
            .setId(filter.getId())
            .setSubstitutionGroup(filter.getSubstitutionGroup())
            .setRegionId(filter.getRegionId())
            .setCityId(filter.getCityId())
            .setPositionId(filter.getPositionId())
            .setFullName(filter.getFullName())
            .setWorkingNormId(filter.getWorkingNormId());
    }

}
