package plugin.orng.schedule.aggregator.utils.strategy.employee.search;

import plugin.orng.schedule.model.*;

public record EmployeeSearchContext(

    Long officeId,

    DateRange searchRange
) {

}
