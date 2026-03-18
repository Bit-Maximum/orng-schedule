package plugin.orng.schedule.dto;

import io.swagger.v3.oas.annotations.media.*;
import lombok.*;
import lombok.experimental.*;

@Data
@Builder
@Accessors(chain = true)
@Schema(description = "Тип отсутствия")
public class AbsenceTypeResponseDto {

    @Schema(description = "ID типа отсутствия", example = "1")
    private Long id;

    @Schema(description = "Код отсутствия", example = "sick")
    private String code;

    @Schema(description = "Название отсутствия", example = "Больничный")
    private String name;

}
