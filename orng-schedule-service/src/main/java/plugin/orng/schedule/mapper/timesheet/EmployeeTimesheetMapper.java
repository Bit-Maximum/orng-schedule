package plugin.orng.schedule.mapper.timesheet;

import java.util.*;

import org.mapstruct.*;

import plugin.orng.schedule.client.mapper.*;
import plugin.orng.schedule.client.model.*;
import plugin.orng.schedule.dto.timesheet.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING,
    uses = {PositionMapper.class})
public interface EmployeeTimesheetMapper {

    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "fullName", source = "employee.fullName")
    @Mapping(target = "position", source = "employee.position")
    @Mapping(target = "days", source = "days")
    @Mapping(target = "summary", source = "summary")
    EmployeeTimesheetDto toEmployeeTimesheet(
        EmployeeTimeSheetModel employee,
        List<DayDto> days,
        TimesheetSummaryDto summary
    );

}
