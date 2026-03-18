package plugin.orng.schedule.service.base;

import java.util.*;

import plugin.orng.schedule.model.*;

public interface WorkTimeService {

    List<WorkTimeModel> createWorkTimes(List<WorkTimeModel> items);

    List<WorkTimeModel> findAllByEmployeesInOffice(
        Long officeId,
        List<Long> employeeIds,
        DateRange dateRange
    );

    List<WorkTimeModel> findAllByEmployees(
        List<Long> employeeIds,
        DateRange dateRange
    );

}
