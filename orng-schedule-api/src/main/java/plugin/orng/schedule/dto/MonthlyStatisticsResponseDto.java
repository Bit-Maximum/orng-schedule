package plugin.orng.schedule.dto;

import java.time.*;

import com.fasterxml.jackson.databind.annotation.*;
import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

import plugin.orng.schedule.common.serializer.*;

@Data
@Accessors(chain = true)
@Schema(description = "Сводная статистика рабочего времени офиса за месяц")
public class MonthlyStatisticsResponseDto {

    @JsonSerialize(using = DurationHHmmSerializer.class)
    @Schema(
        description = "Общее плановое количество рабочих часов сотрудников за месяц",
        example = "1473:30"
    )
    private Duration planHours;

    @JsonSerialize(using = DurationHHmmSerializer.class)
    @Schema(
        description = "Фактически отработанные часы сотрудников за месяц",
        example = "1400:30"
    )
    private Duration actualHours;

    @JsonSerialize(using = DurationHHmmSerializer.class)
    @Schema(
        description = "Сверхурочные часы сотрудников",
        example = "50:30"
    )
    private Duration overtimeHours;

    @JsonSerialize(using = DurationHHmmSerializer.class)
    @Schema(
        description = "Недоработанные часы сотрудников",
        example = "15:00"
    )
    private Duration missingHours;

}
