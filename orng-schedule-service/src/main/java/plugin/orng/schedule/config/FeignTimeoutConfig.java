package plugin.orng.schedule.config;

import lombok.*;
import org.springframework.boot.context.properties.*;

@Getter
@Setter
@ConfigurationProperties(prefix = "spring.cloud.openfeign.client.config.default")
public class FeignTimeoutConfig {

    private int connectTimeout;

    private int readTimeout;

}
