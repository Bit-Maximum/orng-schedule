package plugin.orng.schedule.api;

import java.util.*;

import io.swagger.v3.oas.annotations.*;
import jakarta.validation.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import plugin.orng.schedule.dto.*;

public interface AbsenceApi {

    @PostMapping("/absences")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать отсутствие сотрудника")
    List<AbsenceResponseDto> create(
        @RequestHeader("Authorization")
        @Parameter(hidden = true)
        String authHeader,
        @Valid
        @RequestBody
        AbsencesCreateRequestDto request
    );

    @DeleteMapping("/absences")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить отсутствие(я)")
    void delete(
        @RequestHeader("Authorization")
        @Parameter(hidden = true)
        String authHeader,
        @RequestParam(name = "id")
        List<Long> absenceIds
    );

}
