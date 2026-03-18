package plugin.orng.schedule.aggregator.utils.strategy;

import lombok.*;
import org.springframework.stereotype.*;

import plugin.orng.schedule.aggregator.utils.model.*;
import plugin.orng.schedule.dto.timesheet.*;
import plugin.orng.schedule.mapper.timesheet.*;

@Component
@RequiredArgsConstructor
public class EmptyDayStrategy implements DayStrategy {

    private final TimesheetDayMapper mapper;

    @Override
    public boolean supports(DayBuildContext context) {
        return !context.absences().containsKey(context.key())
               && !context.workTimes().containsKey(context.key())
               && !context.shifts().containsKey(context.key());

    }

    @Override
    public DayDto build(DayBuildContext context) {
        return mapper.toEmptyDay(
            context.key().dateOn()
        );
    }

}
