package plugin.orng.schedule.dto;

import java.util.*;

import io.swagger.v3.oas.annotations.media.*;
import jakarta.validation.*;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(description = "Список на добавление отработанного времени")
public class WorkTimeCreateListDto {

    @Valid
    @NotEmpty(message = "Список назначенного времени не может быть пустым")
    @Schema(description = "Список объектов рабочего времени")
    private List<WorkTimeCreateDto> items;

}
