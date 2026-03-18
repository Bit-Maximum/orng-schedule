package plugin.orng.schedule.aggregator.utils.strategy.employee.search;

import java.util.*;

import lombok.*;
import org.springframework.stereotype.*;

import plugin.orng.schedule.service.*;

@Component
@RequiredArgsConstructor
public class PastSearchStrategy implements EmployeeSearchStrategy {

    private final ShiftService shiftService;

    @Override
    public boolean supports(EmployeeSearchContext c) {
        return c.searchRange().currentDate().isAfter(c.searchRange().endDate());
    }

    @Override
    public Set<Long> search(EmployeeSearchContext context) {
        List<Long> shiftsEmployeeIds = shiftService.getEmployeeIdsByShiftPeriod(
            context.officeId(),
            context.searchRange().startDate(),
            context.searchRange().endDate()
        );

        return new HashSet<>(shiftsEmployeeIds);
    }

}
