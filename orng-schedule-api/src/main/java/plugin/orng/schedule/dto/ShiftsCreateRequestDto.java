package plugin.orng.schedule.dto;

import java.time.*;

import io.swagger.v3.oas.annotations.media.*;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.*;

@Data
@Accessors(chain = true)
@Schema(description = "Запрос на создание смен сотрудника в интервале дат")
public class ShiftsCreateRequestDto {

    @NotNull
    @Positive
    @Schema(description = "ID сотрудника", example = "42")
    private Long employeeId;

    @NotNull
    @Positive
    @Schema(description = "ID офиса", example = "1")
    private Long officeId;

    @NotNull
    @Schema(description = "Дата начала смены", type = "string", format = "date", example = "2026-01-15")
    private LocalDate startOn;

    @NotNull
    @Schema(description = "Дата конца смены", type = "string", format = "date", example = "2026-01-16")
    private LocalDate endOn;

    @NotNull
    @Schema(description = "Время начала смены", type = "string", format = "time", example = "09:00")
    private LocalTime startAt;

    @NotNull
    @Schema(description = "Время конца смены", type = "string", format = "time", example = "18:00")
    private LocalTime endAt;

}
