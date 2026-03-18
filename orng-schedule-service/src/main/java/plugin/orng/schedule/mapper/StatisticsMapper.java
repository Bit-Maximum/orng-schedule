package plugin.orng.schedule.mapper;

import org.mapstruct.*;

import plugin.orng.schedule.dto.*;
import plugin.orng.schedule.model.*;

@Mapper(componentModel = "spring")
public interface StatisticsMapper {

    MonthlyStatisticsResponseDto toDto(MonthlyStatisticsModel model);

    PositionStatisticsResponseDto toDto(PositionStatisticsModel model);

    DailyStatisticsResponseDto toDto(DailyStatisticsModel model);

    WeeklyStatisticsResponseDto toDto(WeeklyStatisticsModel model);

    EmployeeStatisticsResponseDto toDto(EmployeeStatisticsModel model);

}
