package plugin.orng.schedule.config;

import java.util.concurrent.*;

import feign.*;
import jakarta.servlet.http.*;
import lombok.*;
import org.springframework.boot.context.properties.*;
import org.springframework.context.annotation.*;
import org.springframework.web.context.request.*;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(FeignTimeoutConfig.class)
public class FeignConfig {

    private final FeignTimeoutConfig properties;

    @Bean
    public Request.Options feignOptions() {
        return new Request.Options(
            properties.getConnectTimeout(), TimeUnit.MILLISECONDS,
            properties.getReadTimeout(), TimeUnit.MILLISECONDS,
            true
        );
    }

}
