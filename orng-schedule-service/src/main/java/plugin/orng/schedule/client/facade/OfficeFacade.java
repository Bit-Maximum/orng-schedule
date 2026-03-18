package plugin.orng.schedule.client.facade;

import java.util.*;

import feign.*;
import lombok.*;
import lombok.extern.slf4j.*;
import org.springframework.http.*;
import org.springframework.stereotype.*;

import plugin.orng.schedule.client.*;
import plugin.orng.schedule.exception.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class OfficeFacade {

    private final OfficeClient officeClient;

    public List<Long> findEmployeeIdsOfOffice(Long officeId) {
        try {

            ResponseEntity<List<Long>> response =
                officeClient.findEmployeeIdsByOffice(officeId);

            if (response == null || response.getBody() == null || response.getBody().isEmpty()) {
                log.trace("(!) Office service return null");
                return List.of();
            }

            if (response.getStatusCode() != HttpStatus.OK) {
                log.trace("(!) Office service returned bad response");
                throw ScheduleExceptionFabric.upstreamService(
                    "Не удалось получить список сотрудников офиса из сервиса Офисов"
                );
            }

            return response.getBody();

        } catch (FeignException.NotFound ex) {
            log.trace("(!) Office service return NotFound", ex);
            throw ScheduleExceptionFabric.upstreamService(
                "Указанные офис не найден в сервисе Офисов"
            );
        } catch (FeignException ex) {
            log.trace("(!) Employee service unknown exception", ex);
            throw ScheduleExceptionFabric.upstreamService(
                "Не удалось получить информацию из сервиса Офисов"
            );
        }
    }

}
