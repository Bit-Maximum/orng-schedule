package plugin.orng.schedule;

import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.boot.context.properties.*;
import org.springframework.cloud.openfeign.*;

@EnableFeignClients
@SpringBootApplication
@ConfigurationPropertiesScan
public class OrngScheduleApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrngScheduleApplication.class, args);
    }

}
