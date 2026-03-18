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
@Schema(description = "Недельная статистика рабочего времени офиса")
public class WeeklyStatisticsResponseDto {

    @JsonSerialize(using = DurationHHmmSerializer.class)
    @Schema(
        description = "Суммарное количество плановых рабочих часов сотрудников за неделю",
        example = "2000:00"
    )
    private Duration planHours;

    @JsonSerialize(using = DurationHHmmSerializer.class)
    @Schema(
        description = "Фактически отработанные часы сотрудников за неделю",
        example = "1800:00"
    )
    private Duration actualHours;

    @Schema(description = "Статистика по дням недели")
    private List<DailyStatisticsResponseDto> dailyStatistics;

}
