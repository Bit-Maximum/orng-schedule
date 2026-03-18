package plugin.orng.schedule.mapper;

import java.util.*;
import java.util.stream.*;

import org.mapstruct.*;

import plugin.orng.catalog.dto.*;
import plugin.orng.employee.dto.*;
import plugin.orng.office.dto.*;
import plugin.orng.schedule.dto.*;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.model.*;

@Mapper(componentModel = "spring", uses = {ShiftMapper.class, AbsenceMapper.class})
public interface ScheduleMapper {

    ScheduleResponseDto toDto(
        ScheduleModel model,
        @Context Map<Long, CityDto> citiesById,
        @Context Map<Long, OfficeDto> officesById
    );

    EmployeeScheduleResponseDto toDto(
        EmployeeScheduleModel model,
        @Context Map<Long, CityDto> citiesById,
        @Context Map<Long, OfficeDto> officesById
    );

    @AfterMapping
    default void enrichEmployee(
        EmployeeScheduleModel model,
        @MappingTarget EmployeeScheduleResponseDto dto,
        @Context Map<Long, CityDto> citiesById,
        @Context Map<Long, OfficeDto> officesById
    ) {
        if (model == null || dto == null) {
            return;
        }

        Long cityId = model.getCityId();
        if (cityId != null && citiesById != null) {
            dto.setCity(citiesById.get(cityId));
        }

        List<ShiftEntity> modelShifts = model.getShifts();
        List<ShiftWithOfficeInfoResponseDto> dtoShifts = dto.getShifts();
        if (modelShifts == null || dtoShifts == null || modelShifts.isEmpty() || dtoShifts.isEmpty()) {
            return;
        }
        if (officesById == null) {
            return;
        }

        Map<Long, Long> shiftIdToOfficeId = modelShifts.stream()
            .filter(Objects::nonNull)
            .filter(s -> s.getId() != null)
            .collect(Collectors.toMap(
                ShiftEntity::getId,
                ShiftEntity::getOfficeId, (a, b) -> a
            ));

        for (ShiftWithOfficeInfoResponseDto shiftDto : dtoShifts) {
            if (shiftDto == null || shiftDto.getId() == null) {
                continue;
            }

            Long officeId = shiftIdToOfficeId.get(shiftDto.getId());
            shiftDto.setOffice(officeId == null ? null : officesById.get(officeId));
        }
    }

    @Mapping(
        target = "attachedToOffice",
        expression = "java(attachedEmployeeIds == null ? null : attachedEmployeeIds.contains(emp.getId()))"
    )
    @Mapping(
        target = "shifts",
        expression = "java(shiftsByEmployee.getOrDefault(emp.getId(), java.util.List.of()))"
    )
    @Mapping(
        target = "absences",
        expression = "java(absencesByEmployee.getOrDefault(emp.getId(), java.util.List.of()))"
    )
    EmployeeScheduleModel toModel(
        EmployeeResponseDto emp,
        @Context Set<Long> attachedEmployeeIds,
        @Context Map<Long, List<ShiftEntity>> shiftsByEmployee,
        @Context Map<Long, List<AbsenceEntity>> absencesByEmployee
    );

    EmployeeScheduleModel toModel(
        EmployeeResponseDto emp,
        Boolean attachedToOffice,
        List<ShiftEntity> shifts,
        List<AbsenceEntity> absences
    );

    default ScheduleModel toModel(Map<String, List<EmployeeScheduleModel>> data) {
        return new ScheduleModel(data);
    }

    default Map<String, List<EmployeeScheduleResponseDto>> map(
        Map<String, List<EmployeeScheduleModel>> source,
        @Context Map<Long, CityDto> citiesById,
        @Context Map<Long, OfficeDto> officesById
    ) {
        Map<String, List<EmployeeScheduleResponseDto>> result = new LinkedHashMap<>();

        for (Map.Entry<String, List<EmployeeScheduleModel>> entry : source.entrySet()) {
            result.put(
                entry.getKey(),
                entry.getValue().stream()
                    .map(model -> toDto(model, citiesById, officesById))
                    .toList()
            );
        }

        return result;
    }

}
