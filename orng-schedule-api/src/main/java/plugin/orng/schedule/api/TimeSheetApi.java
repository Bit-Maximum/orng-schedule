package plugin.orng.schedule.api;

import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.tags.*;
import jakarta.validation.constraints.*;
import org.springdoc.core.annotations.*;
import org.springframework.cloud.openfeign.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import plugin.orng.schedule.dto.timesheet.*;

@Tag(name = "Рабочее время")
public interface TimeSheetApi {

    @GetMapping("/timesheets/by-office/{officeId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Получить табель офиса за месяц")
    @Parameters(value = {
        @Parameter(
            name = "officeId",
            description = "ID офиса",
            required = true,
            schema = @Schema(implementation = Integer.class, example = "1", minimum = "1")
        ),
        @Parameter(
            name = "year",
            description = "Год",
            required = true,
            schema = @Schema(implementation = Integer.class, example = "2026", minimum = "2000")
        ),
        @Parameter(
            name = "month",
            description = "Месяц (1-12)",
            required = true,
            schema = @Schema(implementation = Integer.class, example = "1", minimum = "1", maximum = "12")
        ),
        @Parameter(
            name = "positionId",
            description = "Опциональный фильтр по ID должности сотрудников, отображаемых в табеле",
            schema = @Schema(implementation = Integer.class, example = "1", minimum = "1")
        )
    })
    TimesheetResponseDto getTimeSheetByOffice(
        @PathVariable @Positive long officeId,
        @RequestParam(required = false) @Positive Long positionId,
        @RequestParam @Min(2000) int year,
        @RequestParam @Min(1) @Max(12) int month
    );

    @GetMapping("/timesheets/by-region/{regionId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Получить табель по региону для группы подмены за месяц")
    @Parameters(value = {
        @Parameter(
            name = "regionId",
            description = "ID региона",
            required = true,
            schema = @Schema(implementation = Integer.class, example = "1", minimum = "1")
        ),
        @Parameter(
            name = "year",
            description = "Год",
            required = true,
            schema = @Schema(implementation = Integer.class, example = "2026", minimum = "2000")
        ),
        @Parameter(
            name = "month",
            description = "Месяц (1-12)",
            required = true,
            schema = @Schema(implementation = Integer.class, example = "1", minimum = "1", maximum = "12")
        ),
        @Parameter(
            name = "positionId",
            description = "Опциональный фильтр по ID должности сотрудников, отображаемых в табеле",
            schema = @Schema(implementation = Integer.class, example = "1", minimum = "1")
        )
    })
    TimesheetResponseDto getTimeSheetByRegion(
        @PathVariable @Positive long regionId,
        @SpringQueryMap @ParameterObject TimeSheetRegionRequestDto requestDto
    );

}
