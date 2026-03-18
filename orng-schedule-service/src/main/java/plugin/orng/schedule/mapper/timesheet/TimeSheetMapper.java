package plugin.orng.schedule.mapper.timesheet;

import org.mapstruct.*;

import plugin.orng.schedule.dto.timesheet.*;
import plugin.orng.schedule.model.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
    componentModel = MappingConstants.ComponentModel.SPRING)
public interface TimeSheetMapper {

    TimeSheetRequestModel toModel(TimeSheetRegionRequestDto dto);

}
