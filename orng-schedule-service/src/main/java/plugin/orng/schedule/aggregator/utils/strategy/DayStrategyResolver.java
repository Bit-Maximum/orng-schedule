package plugin.orng.schedule.aggregator.utils.strategy;

import java.util.*;

import lombok.*;
import org.springframework.stereotype.*;

import plugin.orng.schedule.aggregator.utils.model.*;
import plugin.orng.schedule.dto.timesheet.*;
import plugin.orng.schedule.mapper.timesheet.*;

@Component
@RequiredArgsConstructor
public class DayStrategyResolver {

    private final List<DayStrategy> strategies;

    private final TimesheetDayMapper timesheetDayMapper;

    public DayDto resolve(DayBuildContext context) {
        return strategies.stream()
            .filter(s -> s.supports(context))
            .findFirst()
            .orElse(new EmptyDayStrategy(timesheetDayMapper))
            .build(context);
    }

}
