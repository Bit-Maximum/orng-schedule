package plugin.orng.schedule.client.mapper;

import java.util.*;

import org.mapstruct.*;

import plugin.orng.employee.dto.*;
import plugin.orng.schedule.client.model.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
    componentModel = MappingConstants.ComponentModel.SPRING,
    uses = PositionMapper.class)
public interface EmployeeMapper {

    @Mapping(source = "workingNorm.weeklyMinutes", target = "weeklyMinutes")
    EmployeeTimeSheetModel toModel(EmployeeResponseDto dto);

    List<EmployeeTimeSheetModel> toModelsList(List<EmployeeResponseDto> dto);

}
