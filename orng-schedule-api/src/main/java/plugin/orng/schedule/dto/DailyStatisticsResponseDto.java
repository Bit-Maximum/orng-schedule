package plugin.orng.schedule.dto;

import java.time.*;
import java.util.*;

import com.fasterxml.jackson.databind.annotation.*;
import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

import plugin.orng.schedule.common.serializer.*;

@Data
@Accessors(chain = true)
@Schema(description = "Статистика рабочего дня в рамках недельного отчета")
public class DailyStatisticsResponseDto {

    @Schema(
        description = "Дата, за которую сформирован отчет",
        example = "2025-12-19"
    )
    private LocalDate reportDate;

    @JsonSerialize(using = DurationHHmmSerializer.class)
    @Schema(
        description = "Фактически отработанные часы сотрудников за день",
        example = "380:00"
    )
    private Duration actualHours;

    @Schema(description = "Статистика сотрудников по должностям")
    private List<PositionStatisticsResponseDto> positions;

}
