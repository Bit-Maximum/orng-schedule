package plugin.orng.schedule.model;

import java.time.*;

import lombok.*;

@Data
@RequiredArgsConstructor
public class MonthlyStatisticsModel {

    private final Duration planHours;

    private final Duration actualHours;

    private final Duration overtimeHours;

    private final Duration missingHours;

}
