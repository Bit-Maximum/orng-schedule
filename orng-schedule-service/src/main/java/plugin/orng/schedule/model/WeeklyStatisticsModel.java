package plugin.orng.schedule.model;

import java.time.*;
import java.util.*;

import lombok.*;

@Data
@RequiredArgsConstructor
public class WeeklyStatisticsModel {

    private final Duration planHours;

    private final Duration actualHours;

    private final List<DailyStatisticsModel> dailyStatistics;

}
