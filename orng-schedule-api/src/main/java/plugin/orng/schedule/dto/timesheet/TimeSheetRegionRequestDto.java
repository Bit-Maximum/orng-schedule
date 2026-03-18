package plugin.orng.schedule.dto.timesheet;

import io.swagger.v3.oas.annotations.media.*;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(description = "Запрос на получение табеля по региону")
public class TimeSheetRegionRequestDto {

    @Schema(description = "ID должности для фильтрации табеля")
    private Long positionId;

    @Schema(description = "Год")
    @Size(min = 2000, message = "Самый ранний доступный год: 2000 г.")
    private int year;

    @Schema(description = "Месяц (1-12)")
    @Size(min = 1, max = 12, message = "Номер месяца должен быть в диапазоне от 1 до 12.")
    private int month;

}
