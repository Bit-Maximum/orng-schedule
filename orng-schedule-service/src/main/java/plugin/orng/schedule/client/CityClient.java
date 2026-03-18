package plugin.orng.schedule.client;

import org.springframework.cloud.openfeign.*;

import plugin.orng.catalog.api.*;
import plugin.orng.schedule.config.*;

@FeignClient(
    name = "catalog-service/city-api",
    url = "${orng.catalog.base-url}",
    configuration = FeignConfig.class
)
public interface CityClient extends CityApi {

}
