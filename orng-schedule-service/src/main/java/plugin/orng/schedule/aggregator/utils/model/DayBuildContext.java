package plugin.orng.schedule.aggregator.utils.model;

import java.util.*;

import plugin.orng.schedule.model.*;

public record DayBuildContext(

    EmployeeDateKey key,

    Map<EmployeeDateKey, AbsenceModel> absences,

    Map<EmployeeDateKey, WorkTimeModel> workTimes,

    Map<EmployeeDateKey, PlannedShiftModel> shifts
) {

}
