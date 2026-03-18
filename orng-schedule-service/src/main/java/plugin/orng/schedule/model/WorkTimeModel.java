package plugin.orng.schedule.model;

import java.time.*;

import lombok.*;

@Builder
public record WorkTimeModel(

    Long id,

    Long employeeId,

    Long officeId,

    LocalDate dateOn,

    Integer workedMinutes
) {

}
