package plugin.orng.schedule.dto;

import java.time.*;

import com.fasterxml.jackson.databind.annotation.*;
import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

import plugin.orng.schedule.common.serializer.*;

@Data
@Accessors(chain = true)
@Schema(description = "Статистика рабочего времени сотрудника")
public class EmployeeStatisticsResponseDto {

    @Schema(
        description = "ФИО сотрудника",
        example = "Иванов Иван Иванович"
    )
    private String fullName;

    @JsonSerialize(using = DurationHHmmSerializer.class)
    @Schema(
        description = "Плановое количество рабочих часов сотрудника",
        example = "160:00"
    )
    private Duration planHours;

    @JsonSerialize(using = DurationHHmmSerializer.class)
    @Schema(
        description = "Фактически отработанные часы сотрудника",
        example = "150:30"
    )
    private Duration actualHours;

}
