package plugin.orng.schedule.model;

import java.util.*;

import lombok.*;

import plugin.orng.schedule.entity.*;

@Data
@RequiredArgsConstructor
public class EmployeeScheduleModel {

    private final Long id;

    private final Long cityId;

    private final String fullName;

    private final boolean substitutionGroup;

    private final Boolean attachedToOffice;

    private final List<ShiftEntity> shifts;

    private final List<AbsenceEntity> absences;

}
