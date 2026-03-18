package plugin.orng.schedule.dto.timesheet;

import java.time.*;

import com.fasterxml.jackson.annotation.*;
import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

import plugin.orng.schedule.common.*;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)
@Schema(description = "Объект дня из табеля")
public abstract class DayDto {

    private DayType type;

    private LocalDate dateOn;

}
