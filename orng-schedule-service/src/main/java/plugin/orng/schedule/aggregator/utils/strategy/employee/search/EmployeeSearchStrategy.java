package plugin.orng.schedule.aggregator.utils.strategy.employee.search;

import java.util.*;

public interface EmployeeSearchStrategy {

    boolean supports(EmployeeSearchContext context);

    Set<Long> search(EmployeeSearchContext context);

}
