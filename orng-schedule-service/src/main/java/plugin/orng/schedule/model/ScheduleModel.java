package plugin.orng.schedule.model;

import java.util.*;

import lombok.*;

@Data
@RequiredArgsConstructor
public class ScheduleModel {

    private final Map<String, List<EmployeeScheduleModel>> data;

}
