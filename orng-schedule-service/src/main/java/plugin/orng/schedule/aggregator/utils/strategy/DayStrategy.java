package plugin.orng.schedule.aggregator.utils.strategy;

import plugin.orng.schedule.aggregator.utils.model.*;
import plugin.orng.schedule.dto.timesheet.*;

public interface DayStrategy {

    boolean supports(DayBuildContext context);

    DayDto build(DayBuildContext context);

}
