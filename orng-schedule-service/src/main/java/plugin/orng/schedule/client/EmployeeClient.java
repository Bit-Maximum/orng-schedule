package plugin.orng.schedule.client;

import org.springframework.cloud.openfeign.*;

import plugin.orng.employee.api.*;
import plugin.orng.schedule.config.*;

@FeignClient(
    name = "employee-service",
    url = "${orng.employee.base-url}",
    configuration = FeignConfig.class
)
public interface EmployeeClient extends EmployeeApi {

}
