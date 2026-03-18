package plugin.orng.schedule.dto.timesheet;

import java.util.*;

import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(description = "Табель отработанных часов")
public class TimesheetResponseDto {

    private Map<String, List<EmployeeTimesheetDto>> data;

}
