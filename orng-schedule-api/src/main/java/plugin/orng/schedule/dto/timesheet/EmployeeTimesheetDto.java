package plugin.orng.schedule.dto.timesheet;

import java.util.*;

import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

import plugin.orng.employee.dto.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(description = "Табель сотрудника")
public class EmployeeTimesheetDto {

    @Schema(description = "ID сотрудника", example = "1")
    private Long employeeId;

    @Schema(description = "ФИО сотрудника", example = "Иванов Иван Иванович")
    private String fullName;

    private PositionResponseDto position;

    private List<DayDto> days;

    private TimesheetSummaryDto summary;

}
