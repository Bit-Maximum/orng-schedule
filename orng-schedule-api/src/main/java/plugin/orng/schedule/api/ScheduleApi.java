package plugin.orng.schedule.api;

import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.media.*;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import plugin.orng.schedule.dto.*;

public interface ScheduleApi {

    @GetMapping("/schedules/by-office/{officeId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Получить расписание офиса за месяц")
    @Parameters(value = {
        @Parameter(
            name = "year",
            description = "Год",
            required = true,
            schema = @Schema(implementation = Integer.class, example = "2026", minimum = "2000", maximum = "2100")
        ),
        @Parameter(
            name = "month",
            description = "Месяц (1-12)",
            required = true,
            schema = @Schema(implementation = Integer.class, example = "1", minimum = "1", maximum = "12")
        )
    })
    ScheduleResponseDto getOfficeScheduleByOffice(
        @PathVariable @Positive Long officeId,
        @RequestParam(required = false) @Positive Long positionId,
        @RequestParam @Min(2000)int year,
        @RequestParam @Min(1) @Max(12) int month
    );

    @GetMapping("/schedules/by-region/{regionId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Получить расписание группы подмены по региону за месяц")
    @Parameters(value = {
        @Parameter(
            name = "year",
            description = "Год",
            required = true,
            schema = @Schema(implementation = Integer.class, example = "2026", minimum = "2000", maximum = "2100")
        ),
        @Parameter(
            name = "month",
            description = "Месяц (1-12)",
            required = true,
            schema = @Schema(implementation = Integer.class, example = "1", minimum = "1", maximum = "12")
        )
    })
    ScheduleResponseDto getOfficeScheduleByRegion(
        @PathVariable @Positive Long regionId,
        @RequestParam(required = false) @Positive Long positionId,
        @RequestParam @Min(2000) int year,
        @RequestParam @Min(1) @Max(12) int month
    );

    @GetMapping("/schedules/by-employee/{employeeId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Получить расписание сотрудника на месяц")
    @Parameters(value = {
        @Parameter(
            name = "year",
            description = "Год",
            required = true,
            schema = @Schema(implementation = Integer.class, example = "2026", minimum = "2000", maximum = "2100")
        ),
        @Parameter(
            name = "month",
            description = "Месяц (1-12)",
            required = true,
            schema = @Schema(implementation = Integer.class, example = "1", minimum = "1", maximum = "12")
        )
    })
    EmployeeScheduleResponseDto getEmployeeSchedule(
        @PathVariable @Positive Long employeeId,
        @RequestParam @Min(2000) int year,
        @RequestParam @Min(1) @Max(12) int month
    );

}
