package plugin.orng.schedule.model;

import java.util.*;

import lombok.*;

import plugin.orng.schedule.entity.*;

@Data
@RequiredArgsConstructor
public class EmployeeShiftsModel {

    private final Long employeeId;

    private final List<ShiftEntity> shifts;

}
