package plugin.orng.schedule.aggregator.utils.strategy.employee.search;

import java.util.*;

import lombok.*;
import org.springframework.stereotype.*;

@Component
@RequiredArgsConstructor
public class EmployeeSearchResolver {

    private final List<EmployeeSearchStrategy> strategies;

    public Set<Long> resolve(EmployeeSearchContext context) {
        return strategies.stream()
            .filter(s -> s.supports(context))
            .findFirst()
            .orElse(new FutureSearchStrategy())
            .search(context);
    }

}
