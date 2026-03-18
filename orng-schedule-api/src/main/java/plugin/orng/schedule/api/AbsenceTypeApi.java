package plugin.orng.schedule.api;

import java.util.*;

import io.swagger.v3.oas.annotations.*;
import org.springframework.web.bind.annotation.*;

import plugin.orng.schedule.dto.*;

public interface AbsenceTypeApi {

    @GetMapping("/absence-types")
    @Operation(summary = "Список типов отсутствий")
    List<AbsenceTypeResponseDto> getTypes();

}
