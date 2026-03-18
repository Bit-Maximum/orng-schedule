package plugin.orng.schedule.mapper.timesheet;

import java.time.*;

import org.mapstruct.*;

import plugin.orng.schedule.aggregator.utils.model.*;
import plugin.orng.schedule.common.*;
import plugin.orng.schedule.dto.timesheet.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.model.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING,
    uses = {AbsenceTypeMapper.class},
    imports = {DayType.class, Duration.class})
public interface TimesheetDayMapper {

    @Mapping(target = "dateOn", source = "absentOn")
    @Mapping(target = "type", expression = "java(DayType.ABSENCE)")
    @Mapping(target = "absenceType", source = "absence.absenceType")
    AbsenceDayDto toAbsenceDay(AbsenceModel absence);

    @Mapping(target = "dateOn", source = "dateOn")
    @Mapping(target = "isDraft", constant = "false")
    @Mapping(target = "officeId", source = "workTime.officeId")
    @Mapping(target = "type", expression = "java(DayType.WORK)")
    @Mapping(target = "workedMinutes",
        expression = "java((long) workTime.workedMinutes())")
    @Mapping(target = "workTime",
        expression = "java(Duration.ofMinutes(workTime.workedMinutes()))")
    WorkDayDto toWorkTimeDay(WorkTimeModel workTime);

    @Mapping(target = "dateOn", source = "plannedOn")
    @Mapping(target = "isDraft", constant = "true")
    @Mapping(target = "officeId", source = "shift.officeId")
    @Mapping(target = "type", expression = "java(DayType.WORK)")
    @Mapping(target = "workedMinutes", source = "shift.plannedToWorkMinutes")
    @Mapping(target = "workTime",
        expression = "java(Duration.ofMinutes(shift.plannedToWorkMinutes()))")
    WorkDayDto toShiftDay(PlannedShiftModel shift);

    @Mapping(target = "dateOn", source = "date")
    @Mapping(target = "type", expression = "java(DayType.EMPTY)")
    EmptyDayDto toEmptyDay(LocalDate date);

}
