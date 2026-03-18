package plugin.orng.schedule.model;

import java.time.*;

import lombok.*;

@Data
@RequiredArgsConstructor
public class AbsencesCreateModel {

    private final Long employeeId;

    private final Long absenceTypeId;

    private final LocalDate startOn;

    private final LocalDate endOn;

}
