package plugin.orng.schedule.model;

import java.time.*;

import lombok.*;

@Builder
public record WorkTimeKeyModel(

    Long employeeId,

    Long officeId,

    LocalDate dateOn
) {

}
