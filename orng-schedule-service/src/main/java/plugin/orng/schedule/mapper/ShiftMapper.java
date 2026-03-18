package plugin.orng.schedule.mapper;

import java.time.*;
import java.util.*;

import org.mapstruct.*;

import plugin.orng.schedule.dto.*;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.model.*;

@Mapper(componentModel = "spring")
public interface ShiftMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "officeId", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    ShiftEntity toEntity(ShiftsCreateModel model, LocalDate scheduledOn);

    ShiftResponseDto toDto(ShiftEntity entity);

    EmployeeShiftsResponseDto toDto(EmployeeShiftsModel model);

    ShiftsCreateModel toModel(ShiftsCreateRequestDto dto);

    ShiftUpdateModel toModel(ShiftUpdateRequestDto request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "officeId", ignore = true)
    @Mapping(target = "employeeId", ignore = true)
    @Mapping(target = "scheduledOn", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(ShiftUpdateModel model, @MappingTarget ShiftEntity entity);

    ShiftModel toShiftModel(ShiftEntity entity);

    List<ShiftModel> toShiftModelsList(List<ShiftEntity> entities);

    ShiftExtendedDto toDto(ShiftModel model);

    List<ShiftExtendedDto> toDtosList(List<ShiftModel> models);

}
