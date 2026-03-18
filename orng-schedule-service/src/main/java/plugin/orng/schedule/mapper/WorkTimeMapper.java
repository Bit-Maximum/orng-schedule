package plugin.orng.schedule.mapper;

import java.util.*;

import org.mapstruct.*;

import plugin.orng.schedule.dto.*;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.model.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
    componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkTimeMapper {

    WorkTimeModel entityToModel(WorkTimeEntity entity);

    List<WorkTimeModel> entityToModelList(List<WorkTimeEntity> entities);

    WorkTimeModel dtoToModel(WorkTimeCreateDto dto);

    List<WorkTimeModel> dtoToModelList(List<WorkTimeCreateDto> dto);

    WorkTimeResponseDto toDto(WorkTimeModel model);

    List<WorkTimeResponseDto> toDtoList(List<WorkTimeModel> models);

    WorkTimeEntity toEntity(WorkTimeModel model);

    WorkTimeKeyModel toKeyModel(WorkTimeModel model);

}
