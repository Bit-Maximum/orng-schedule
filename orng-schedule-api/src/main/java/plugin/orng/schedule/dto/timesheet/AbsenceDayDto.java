package plugin.orng.schedule.dto.timesheet;

import com.fasterxml.jackson.annotation.*;
import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

import plugin.orng.schedule.dto.*;

@Data
@SuperBuilder
@NoArgsConstructor
@JsonTypeName("absence")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Schema(description = "День отсутствия")
public class AbsenceDayDto extends DayDto {

    private AbsenceTypeResponseDto absenceType;

}
