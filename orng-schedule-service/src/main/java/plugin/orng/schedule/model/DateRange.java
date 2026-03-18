package plugin.orng.schedule.model;

import java.time.*;

public record DateRange(

    LocalDate startDate,

    LocalDate endDate,

    LocalDate currentDate
) {

}
