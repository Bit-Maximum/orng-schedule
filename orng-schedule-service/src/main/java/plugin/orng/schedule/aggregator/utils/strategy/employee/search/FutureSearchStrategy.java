package plugin.orng.schedule.aggregator.utils.strategy.employee.search;

import java.util.*;

import lombok.*;
import org.springframework.stereotype.*;

@Component
@RequiredArgsConstructor
public class FutureSearchStrategy implements EmployeeSearchStrategy {

    @Override
    public boolean supports(EmployeeSearchContext c) {
        return c.searchRange().currentDate().isBefore(c.searchRange().startDate());
    }

    @Override
    public Set<Long> search(EmployeeSearchContext context) {
        return Set.of();
    }

}
