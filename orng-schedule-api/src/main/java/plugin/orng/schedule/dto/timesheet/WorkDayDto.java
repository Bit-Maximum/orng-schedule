package plugin.orng.schedule.dto.timesheet;

import java.time.*;

import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.databind.annotation.*;
import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

import plugin.orng.schedule.common.serializer.*;

@Data
@SuperBuilder
@NoArgsConstructor
@JsonTypeName("work")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Рабочий день")
public class WorkDayDto extends DayDto {

    @Schema(description = "ID офиса", example = "1")
    private Long officeId;

    @JsonSerialize(using = DurationHHmmSerializer.class)
    @Schema(description = "Время работы", example = "08:00")
    private Duration workTime;

    @Schema(description = "Время работы в минутах", example = "480")
    private Long workedMinutes;

    @Schema(description = "Флаг, что время работы подтверждено", example = "true")
    private Boolean isDraft;

}
