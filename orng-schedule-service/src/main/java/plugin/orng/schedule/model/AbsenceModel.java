package plugin.orng.schedule.model;

import java.time.*;

public record AbsenceModel(

    Long employeeId,

    AbsenceTypeModel absenceType,

    LocalDate absentOn
) {

}
