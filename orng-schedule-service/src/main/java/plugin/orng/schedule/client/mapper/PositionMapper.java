package plugin.orng.schedule.client.mapper;

import org.mapstruct.*;

import plugin.orng.employee.dto.*;
import plugin.orng.schedule.client.model.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
    componentModel = MappingConstants.ComponentModel.SPRING)
public interface PositionMapper {

    PositionModel toModel(PositionResponseDto dto);

    PositionResponseDto toDto(PositionModel model);

}
