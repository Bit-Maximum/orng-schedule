package plugin.orng.schedule.client.model;

import lombok.*;

@Data
@NoArgsConstructor
public class EmployeeTimeSheetModel {

    private Long id;

    private String fullName;

    private Long regionId;

    private PositionModel position;

    private Integer weeklyMinutes;

    private Long dailyNormMinutes;

    private Long calendarNormMinutes;

}
