package plugin.orng.schedule.mapper;

import java.time.*;
import java.util.*;

import org.mapstruct.*;

import plugin.orng.schedule.dto.*;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.model.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,
    componentModel = MappingConstants.ComponentModel.SPRING,
    uses = AbsenceTypeMapper.class)
public interface AbsenceMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "absenceType", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    AbsenceEntity toEntity(AbsencesCreateModel model, LocalDate absentOn);

    AbsenceResponseDto toDto(AbsenceEntity entity);

    AbsencesCreateModel toModel(AbsencesCreateRequestDto dto);

    @Mapping(source = "absenceType", target = "absenceType")
    AbsenceModel toModel(AbsenceEntity entity);

    List<AbsenceModel> toModelsList(List<AbsenceEntity> entity);

}
