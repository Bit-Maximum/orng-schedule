package plugin.orng.schedule.client;

import org.springframework.cloud.openfeign.*;

import plugin.orng.office.api.*;
import plugin.orng.schedule.config.*;

@FeignClient(
    name = "office-service/working-hours-api",
    url = "${orng.office.base-url}",
    configuration = FeignConfig.class
)
public interface WorkingHoursClient extends WorkingHoursApi {

}
