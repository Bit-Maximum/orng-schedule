package plugin.orng.schedule.model;

import java.time.*;

import lombok.*;

@Data
@RequiredArgsConstructor
public class ShiftsCreateModel {

    private final Long employeeId;

    private final Long officeId;

    private final LocalDate startOn;

    private final LocalDate endOn;

    private final LocalTime startAt;

    private final LocalTime endAt;

}
