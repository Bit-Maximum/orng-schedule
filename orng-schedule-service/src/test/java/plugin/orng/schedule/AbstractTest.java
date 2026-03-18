package plugin.orng.schedule;

import org.springframework.boot.test.context.*;
import org.springframework.test.context.*;

@SpringBootTest
@ActiveProfiles("test")
@ContextConfiguration(initializers = PostgresEnvInitializer.class)
public abstract class AbstractTest {

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", PostgresEnvInitializer::url);
        registry.add("spring.datasource.username", PostgresEnvInitializer::username);
        registry.add("spring.datasource.password", PostgresEnvInitializer::password);
    }

}
