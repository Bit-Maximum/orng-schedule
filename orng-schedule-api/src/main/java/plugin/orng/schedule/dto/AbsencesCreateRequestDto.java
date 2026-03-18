package plugin.orng.schedule.dto;

import java.time.*;

import io.swagger.v3.oas.annotations.media.*;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.*;

@Data
@Accessors(chain = true)
@Schema(description = "Создание отсутствия сотрудника")
public class AbsencesCreateRequestDto {

    @NotNull
    @Positive
    @Schema(description = "ID сотрудника", example = "101")
    private Long employeeId;

    @NotNull
    @Positive
    @Schema(description = "ID типа отсутствия", example = "1")
    private Long absenceTypeId;

    @NotNull
    @Schema(description = "Дата начала отсутствия", example = "2026-01-20")
    private LocalDate startOn;

    @NotNull
    @Schema(description = "Дата конца отсутствия", example = "2026-01-25")
    private LocalDate endOn;

}
