package plugin.orng.schedule.mapper.timesheet;

import java.time.*;

import org.mapstruct.*;

import plugin.orng.schedule.common.*;
import plugin.orng.schedule.dto.timesheet.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING,
    imports = {DayType.class, Duration.class})
public interface TimesheetSummaryMapper {

    @Mapping(target = "normMinutes", source = "normMinutes")
    @Mapping(target = "totalMinutes", source = "totalMinutes")
    @Mapping(target = "balanceMinutes",
        expression = "java(totalMinutes - normMinutes)")
    @Mapping(target = "monthlyNorm",
        expression = "java(Duration.ofMinutes(normMinutes))")
    @Mapping(target = "totalWorkTime",
        expression = "java(Duration.ofMinutes(totalMinutes))")
    @Mapping(target = "balanceTime",
        expression = "java(Duration.ofMinutes(totalMinutes - normMinutes))")
    TimesheetSummaryDto toSummary(Long normMinutes, Long totalMinutes);

}
