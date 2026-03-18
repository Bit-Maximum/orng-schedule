package plugin.orng.schedule.mapper;

import org.mapstruct.*;

import plugin.orng.schedule.dto.*;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.model.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
    componentModel = MappingConstants.ComponentModel.SPRING)
public interface AbsenceTypeMapper {

    AbsenceTypeResponseDto toDto(AbsenceTypeEntity entity);

    AbsenceTypeResponseDto toDto(AbsenceTypeModel model);

    AbsenceTypeModel toModel(AbsenceTypeEntity entity);

}
