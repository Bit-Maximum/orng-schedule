package plugin.orng.schedule.dto;

import java.time.*;

import io.swagger.v3.oas.annotations.media.*;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.*;

@Data
@Accessors(chain = true)
@Schema(description = "Запрос на обновление времени смены")
public class ShiftUpdateRequestDto {

    @NotNull
    @Schema(description = "Время начала смены", example = "09:00")
    private LocalTime startAt;

    @NotNull
    @Schema(description = "Время окончания смены", example = "18:00")
    private LocalTime endAt;

}
