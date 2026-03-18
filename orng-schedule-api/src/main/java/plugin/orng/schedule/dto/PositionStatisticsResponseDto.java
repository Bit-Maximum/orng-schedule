package plugin.orng.schedule.dto;

import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

@Data
@Accessors(chain = true)
@Schema(description = "Статистика сотрудников по должности")
public class PositionStatisticsResponseDto {

    @Schema(
        description = "Название должности",
        example = "Менеджер по работе с клиентами"
    )
    private String name;

    @Schema(
        description = "Количество сотрудников с данной должностью, работавших в этот день",
        example = "5"
    )
    private Integer employeesAmount;

}
