package plugin.orng.schedule.aggregator.utils.model;

import java.util.*;

import lombok.*;

import plugin.orng.schedule.client.model.*;
import plugin.orng.schedule.model.*;

@Data
@Builder
public class TimesheetSources {

    private List<EmployeeTimeSheetModel> employees;

    private List<AbsenceModel> absences;

    private List<EmployeeShiftsModel> shifts;

    private List<WorkTimeModel> workTimes;

}
