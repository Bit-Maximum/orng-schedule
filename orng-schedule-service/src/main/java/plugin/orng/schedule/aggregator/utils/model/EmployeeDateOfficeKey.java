package plugin.orng.schedule.aggregator.utils.model;

import java.time.*;

public record EmployeeDateOfficeKey(

    Long employeeId,

    LocalDate dateOn,

    Long officeId
) {

}
