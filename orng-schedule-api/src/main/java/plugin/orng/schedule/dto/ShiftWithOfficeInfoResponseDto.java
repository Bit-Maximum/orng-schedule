package plugin.orng.schedule.dto;

import java.time.*;

import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

import plugin.orng.office.dto.*;

@Data
@Accessors(chain = true)
@Schema(description = "Смена сотрудника с информацией об офисе")
public class ShiftWithOfficeInfoResponseDto {

    @Schema(description = "Идентификатор смены", example = "1001")
    private Long id;

    @Schema(description = "Офис (обогащённые данные из office-service)", implementation = OfficeDto.class)
    private OfficeDto office;

    @Schema(description = "ID сотрудника", example = "2")
    private Long employeeId;

    @Schema(description = "Дата смены", type = "string", format = "date", example = "2026-01-15")
    private LocalDate scheduledOn;

    @Schema(description = "Время начала смены", type = "string", format = "time", example = "09:00")
    private LocalTime startAt;

    @Schema(description = "Время конца смены", type = "string", format = "time", example = "18:00")
    private LocalTime endAt;

}
