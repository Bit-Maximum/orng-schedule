package plugin.orng.schedule.api;

import java.time.*;
import java.util.*;

import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import plugin.orng.schedule.dto.*;

@RequestMapping("/statistics")
public interface StatisticsApi {

    @GetMapping("/monthly")
    @ResponseStatus(HttpStatus.OK)
    MonthlyStatisticsResponseDto getMonthlyStatistics(
        @RequestParam(required = false) @Positive Long officeId,
        @RequestParam(required = false) @Positive Long regionId,
        @RequestParam @Min(2000) int year,
        @RequestParam @Min(1) @Max(12) int month
    );

    @GetMapping("/weekly")
    @ResponseStatus(HttpStatus.OK)
    WeeklyStatisticsResponseDto getWeeklyStatistics(
        @RequestParam(required = false) @Positive Long officeId,
        @RequestParam(required = false) @Positive Long regionId,
        @RequestParam LocalDate date
    );

    @GetMapping("/employees")
    @ResponseStatus(HttpStatus.OK)
    List<EmployeeStatisticsResponseDto> getEmployeeStatistics(
        @RequestParam(required = false) @Positive Long officeId,
        @RequestParam(required = false) @Positive Long regionId,
        @RequestParam LocalDate date
    );

}
