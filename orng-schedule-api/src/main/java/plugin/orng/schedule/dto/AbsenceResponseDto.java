package plugin.orng.schedule.dto;

import java.time.*;

import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

@Data
@Accessors(chain = true)
@Schema(description = "Отсутствие сотрудника на конкретную дату")
public class AbsenceResponseDto {

    @Schema(description = "ID отсутствия", example = "5001")
    private Long id;

    @Schema(description = "ID сотрудника", example = "1")
    private Long employeeId;

    @Schema(description = "Дата отсутствия", example = "2026-01-22")
    private LocalDate absentOn;

    @Schema(description = "Тип отсутствия")
    private AbsenceTypeResponseDto absenceType;

}
