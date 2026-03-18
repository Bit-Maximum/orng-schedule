package plugin.orng.schedule.dto.timesheet;

import com.fasterxml.jackson.annotation.*;
import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

@Data
@SuperBuilder
@NoArgsConstructor
@JsonTypeName("empty")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Schema(description = "Нерабочий день")
public class EmptyDayDto extends DayDto {

}
