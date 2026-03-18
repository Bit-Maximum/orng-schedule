package plugin.orng.schedule.aggregator.utils;

import java.time.*;
import java.util.*;
import java.util.stream.*;

import lombok.experimental.*;

import plugin.orng.schedule.aggregator.utils.model.*;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.model.*;

@UtilityClass
public class TimeSheetIndexer {

    public static Map<EmployeeDateKey, AbsenceModel> indexAbsences(
        List<AbsenceModel> absences
    ) {
        return absences.stream()
            .collect(Collectors.toMap(
                absence ->
                    new EmployeeDateKey(absence.employeeId(), absence.absentOn()),
                absence -> absence
            ));
    }

    public static Map<EmployeeDateKey, WorkTimeModel> indexWorkTimes(
        List<WorkTimeModel> workTimes
    ) {
        Map<EmployeeDateKey, WorkTimeModel> result = new HashMap<>();

        for (WorkTimeModel wt : workTimes) {
            EmployeeDateKey key = new EmployeeDateKey(wt.employeeId(), wt.dateOn());

            result.merge(
                key, wt, (a, b) -> {
                    int sumMinutes = a.workedMinutes() + b.workedMinutes();

                    long officeId = Math.min(a.officeId(), b.officeId());
                    long wtId = Math.min(a.id(), b.id());

                    return new WorkTimeModel(
                        wtId,
                        a.employeeId(),
                        officeId,
                        a.dateOn(),
                        sumMinutes
                    );
                });
        }

        return result;
    }

    public static Map<EmployeeDateKey, PlannedShiftModel> indexPlannedShift(
        List<EmployeeShiftsModel> shifts
    ) {
        Map<EmployeeDateKey, PlannedShiftModel> result = new HashMap<>();

        for (EmployeeShiftsModel employeeShifts : shifts) {
            Long employeeId = employeeShifts.getEmployeeId();

            for (ShiftEntity shift : employeeShifts.getShifts()) {

                long minutes = Duration.between(shift.getStartAt(), shift.getEndAt()).toMinutes();
                long officeId = shift.getOfficeId();

                result.merge(
                    new EmployeeDateKey(employeeId, shift.getScheduledOn()),
                    new PlannedShiftModel(officeId, minutes, shift.getScheduledOn()), (a, b) ->
                        new PlannedShiftModel(
                            Math.min(a.officeId(), b.officeId()),
                            a.plannedToWorkMinutes() + b.plannedToWorkMinutes(),
                            a.plannedOn()
                        )
                );
            }
        }

        return result;
    }

}
