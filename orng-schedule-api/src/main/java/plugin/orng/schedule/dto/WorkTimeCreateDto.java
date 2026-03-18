package plugin.orng.schedule.dto;

import java.time.*;

import io.swagger.v3.oas.annotations.media.*;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.*;

@Data
@AllArgsConstructor
@Accessors(chain = true)
@Schema(description = "Рабочее время за день")
public class WorkTimeCreateDto {

    @Schema(description = "ID сотрудника", example = "1")
    private long employeeId;

    @Schema(description = "ID офиса", example = "1")
    private long officeId;

    @Min(value = 0, message = "Отработанное время не может быть отрицательным")
    @Schema(description = "Фактически отработанное время в минутах", example = "1")
    @Max(
        value = 1440,
        message = "Отработанное время не должно превышать количество минут в одном дне"
    )
    private int workedMinutes;

    @NotNull(message = "Дата рабочего дня обязательна для указания")
    @Schema(
        description = "Дата рабочего дня",
        type = "string",
        format = "date",
        example = "2026-01-15"
    )
    private LocalDate dateOn;

}
