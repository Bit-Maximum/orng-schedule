package plugin.orng.schedule.aggregator.utils.model;

import java.time.*;

public record EmployeeDateKey(

    Long employeeId,

    LocalDate dateOn
) {

}
