package plugin.orng.schedule.api;

import java.time.*;
import java.util.*;

import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.tags.*;
import jakarta.validation.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import plugin.orng.schedule.dto.*;

@Tag(name = "Рабочие смены")
public interface ShiftApi {

    @PostMapping("/shifts")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать смены")
    List<ShiftResponseDto> create(
        @RequestHeader("Authorization")
        @Parameter(hidden = true)
        String authHeader,
        @Valid
        @RequestBody
        ShiftsCreateRequestDto request
    );

    @GetMapping("/shifts")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Получить список смен (сгруппировано по employeeId)")
    List<EmployeeShiftsResponseDto> getShifts(
        @RequestParam(required = false)
        Long officeId,
        @RequestParam(name = "employeeId", required = false)
        List<Long> employeeIds,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate from,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate to
    );

    @PutMapping("/shifts")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Обновить время смен(ы)")
    List<ShiftResponseDto> update(
        @RequestHeader("Authorization")
        @Parameter(hidden = true)
        String authHeader,
        @RequestParam(name = "id")
        List<Long> shiftIds,
        @Valid
        @RequestBody
        ShiftUpdateRequestDto request
    );

    @DeleteMapping("/shifts")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Снять смен(ы)")
    void delete(
        @RequestHeader("Authorization")
        @Parameter(hidden = true)
        String authHeader,
        @RequestParam(name = "id")
        List<Long> shiftIds
    );

    @GetMapping("/shifts/updated-after")
    @Operation(summary = "Получить смены сотрудника, изменённые после указанного времени")
    List<ShiftExtendedDto> getUpdatedAfter(
        @RequestParam @NotNull Long employeeId,
        @RequestParam @NotNull ZonedDateTime changedAfter
    );

}
