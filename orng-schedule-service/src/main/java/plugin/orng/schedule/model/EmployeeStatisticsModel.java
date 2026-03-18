package plugin.orng.schedule.model;

import java.time.*;

import lombok.*;

@Data
@RequiredArgsConstructor
public class EmployeeStatisticsModel {

    private final String fullName;

    private final Duration planHours;

    private final Duration actualHours;

}
