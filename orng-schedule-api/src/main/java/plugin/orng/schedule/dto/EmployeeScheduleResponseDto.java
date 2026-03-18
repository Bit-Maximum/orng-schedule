package plugin.orng.schedule.dto;

import java.util.*;

import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

import plugin.orng.catalog.dto.*;

@Data
@Accessors(chain = true)
@Schema(description = "Данные о сменах конкретного сотрудника")
public class EmployeeScheduleResponseDto {

    @Schema(description = "ID сотрудника", example = "101")
    private Long id;

    @Schema(description = "Полное имя сотрудника", example = "Иванов Иван")
    private String fullName;

    @Schema(description = "Признак группы подмены", example = "false")
    private boolean substitutionGroup;

    @Schema(description = "Признак привязки сотрудника к офису", example = "true")
    private Boolean attachedToOffice;

    @Schema(description = "Город (обогащённые данные из catalog)", implementation = CityDto.class)
    private CityDto city;

    @Schema(description = "Список смен сотрудника", implementation = ShiftWithOfficeInfoResponseDto.class)
    private List<ShiftWithOfficeInfoResponseDto> shifts;

    @Schema(description = "Список отсутствий сотрудника", implementation = AbsenceResponseDto.class)
    private List<AbsenceResponseDto> absences;

}
