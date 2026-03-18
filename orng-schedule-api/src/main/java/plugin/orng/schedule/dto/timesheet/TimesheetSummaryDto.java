package plugin.orng.schedule.dto.timesheet;

import java.time.*;

import com.fasterxml.jackson.databind.annotation.*;
import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

import plugin.orng.schedule.common.serializer.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(description = "Отчёт по табелю")
public class TimesheetSummaryDto {

    @JsonSerialize(using = DurationHHmmSerializer.class)
    @Schema(description = "Суммарное время работы", example = "120:00")
    private Duration totalWorkTime;

    @Schema(description = "Всего минут отработано", example = "7200")
    private Long totalMinutes;

    @JsonSerialize(using = DurationHHmmSerializer.class)
    @Schema(description = "Норма времени работы за месяц", example = "160:00")
    private Duration monthlyNorm;

    @Schema(description = "Норма времени работы в минутах", example = "9600")
    private Long normMinutes;

    @JsonSerialize(using = SignedDurationHHmmSerializer.class)
    @Schema(description = "Отклонение от нормы выработки", example = "-40:00")
    private Duration balanceTime;

    @Schema(description = "Отклонение от нормы выработки в минутах", example = "-2400")
    private Long balanceMinutes;

}
