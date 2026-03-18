package plugin.orng.schedule.dto;

import java.time.*;

import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

@Data
@Accessors(chain = true)
@Schema(description = "Расширенный объект смены")
public class ShiftExtendedDto {

    @Schema(description = "Идентификатор смены", example = "1001")
    private Long id;

    @Schema(description = "ID офиса", example = "1")
    private Long officeId;

    @Schema(description = "ID сотрудника", example = "2")
    private Long employeeId;

    @Schema(description = "Дата смены", example = "2026-01-15")
    private LocalDate scheduledOn;

    @Schema(description = "Время начала смены", example = "09:00")
    private LocalTime startAt;

    @Schema(description = "Время конца смены", example = "18:00")
    private LocalTime endAt;

    @Schema(description = "Флаг, удалена ли данная смена", example = "false")
    private boolean deleted;

    @Schema(description = "Время создания смены", example = "2026-03-01T11:00:00Z")
    private ZonedDateTime createdAt;

    @Schema(description = "Время последнего обновления смены", example = "2026-03-01T11:00:00Z")
    private ZonedDateTime updatedAt;

}
