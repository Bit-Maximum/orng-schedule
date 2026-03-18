package plugin.orng.schedule.api;

import java.util.*;

import io.swagger.v3.oas.annotations.tags.*;
import jakarta.validation.*;
import org.springframework.web.bind.annotation.*;

import plugin.orng.schedule.dto.*;

@Tag(name = "Рабочее время")
public interface WorkTimeApi {

    @PostMapping("/worktimes")
    List<WorkTimeResponseDto> createWorkTimes(
        @Valid @RequestBody WorkTimeCreateListDto workTimeCreateListDto
    );

}
