package plugin.orng.schedule.dto;

import java.util.*;

import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

@Data
@Accessors(chain = true)
@Schema(description = "График смен офиса, сгруппированный по должностям")
public class ScheduleResponseDto {

    @Schema(
        description = """
            Данные графика смен.
            Ключ — название должности (например: "Кассир").
            Значение — список сотрудников с их сменами/отсутствиями.
            """,
        implementation = EmployeeScheduleResponseDto.class
    )
    private Map<String, List<EmployeeScheduleResponseDto>> data;

}
