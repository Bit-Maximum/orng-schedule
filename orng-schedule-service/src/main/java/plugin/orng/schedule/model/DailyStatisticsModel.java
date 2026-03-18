package plugin.orng.schedule.model;

import java.time.*;
import java.util.*;

import lombok.*;

@Data
@RequiredArgsConstructor
public class DailyStatisticsModel {

    private final LocalDate reportDate;

    private final Duration actualHours;

    private final List<PositionStatisticsModel> positions;

}
