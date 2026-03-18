package plugin.orng.schedule.model;

import java.time.*;

public record ShiftModel(

    Long id,

    Long officeId,

    Long employeeId,

    LocalDate scheduledOn,

    LocalTime startAt,

    LocalTime endAt,

    boolean deleted,

    ZonedDateTime createdAt,

    ZonedDateTime updatedAt
) {

}
