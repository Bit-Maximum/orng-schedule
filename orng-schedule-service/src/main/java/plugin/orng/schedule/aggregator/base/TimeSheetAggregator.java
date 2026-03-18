package plugin.orng.schedule.aggregator.base;

import plugin.orng.schedule.dto.timesheet.*;
import plugin.orng.schedule.model.*;

public interface TimeSheetAggregator {

    TimesheetResponseDto buildTimeSheetByOffice(
        long officeId,
        Long positionId,
        int year,
        int month
    );

    TimesheetResponseDto buildTimeSheetByRegion(
        long regionId,
        TimeSheetRequestModel requestModel
    );

}
