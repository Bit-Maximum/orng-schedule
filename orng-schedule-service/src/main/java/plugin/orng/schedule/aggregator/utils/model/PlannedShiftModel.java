package plugin.orng.schedule.aggregator.utils.model;

import java.time.*;

public record PlannedShiftModel(

    long officeId,

    long plannedToWorkMinutes,

    LocalDate plannedOn
) {

}
