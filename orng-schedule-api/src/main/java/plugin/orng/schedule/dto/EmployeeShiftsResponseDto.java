package plugin.orng.schedule.dto;

import java.util.*;

import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

@Data
@Accessors(chain = true)
@Schema(description = "Список смен сотрудника (группировка по employeeId)")
public class EmployeeShiftsResponseDto {

    @Schema(description = "ID сотрудника", example = "42")
    private Long employeeId;

    @Schema(description = "Смены сотрудника")
    private List<ShiftResponseDto> shifts;

}
