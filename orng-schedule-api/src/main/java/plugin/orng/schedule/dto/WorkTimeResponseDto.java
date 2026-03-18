package plugin.orng.schedule.dto;

import java.time.*;

import io.swagger.v3.oas.annotations.media.*;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.*;

@Data
@AllArgsConstructor
@Accessors(chain = true)
@Schema(description = "Объект рабочего времени")
public class WorkTimeResponseDto {

    @Schema(description = "ID записи рабочих часов", example = "1")
    private final long id;

    @Schema(description = "ID сотрудника", example = "1")
    private final long employeeId;

    @Schema(description = "ID офиса", example = "1")
    private final long officeId;

    @Size(
        message = "Отработанное время не должно превышать количество минут в одном дне",
        max = 1440
    )
    @Schema(description = "Фактически отработанное время в минутах", example = "1")
    private final int workedMinutes;

    @NotNull(message = "Дата рабочего дня обязательна для указания")
    @Schema(
        description = "Дата рабочего дня",
        type = "string",
        format = "date",
        example = "2026-01-15"
    )
    private final LocalDate dateOn;

}
