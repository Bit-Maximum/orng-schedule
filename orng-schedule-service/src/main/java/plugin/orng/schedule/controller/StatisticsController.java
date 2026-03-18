package plugin.orng.schedule.controller;

import java.time.*;
import java.util.*;

import lombok.*;
import org.springframework.security.access.prepost.*;
import org.springframework.validation.annotation.*;
import org.springframework.web.bind.annotation.*;

import plugin.orng.schedule.api.*;
import plugin.orng.schedule.dto.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.service.*;

@Validated
@RestController
@RequiredArgsConstructor
public class StatisticsController implements StatisticsApi {

    private final StatisticsService statisticsService;

    private final StatisticsMapper statisticsMapper;

    @Override
    @PreAuthorize("hasAnyRole('OFFICE_HEAD', 'REGION_MANAGER')")
    public MonthlyStatisticsResponseDto getMonthlyStatistics(
        Long officeId,
        Long regionId,
        int year,
        int month
    ) {
        return statisticsMapper.toDto(statisticsService.getMonthlyStatistics(
            officeId,
            regionId,
            year,
            month)
        );
    }

    @Override
    @PreAuthorize("hasAnyRole('OFFICE_HEAD', 'REGION_MANAGER')")
    public WeeklyStatisticsResponseDto getWeeklyStatistics(
        Long officeId,
        Long regionId,
        LocalDate date
    ) {
        return statisticsMapper.toDto(statisticsService.getWeeklyStatistics(
            officeId,
            regionId,
            date));
    }

    @Override
    @PreAuthorize("hasAnyRole('OFFICE_HEAD', 'REGION_MANAGER')")
    public List<EmployeeStatisticsResponseDto> getEmployeeStatistics(
        Long officeId,
        Long regionId,
        LocalDate date
    ) {
        return statisticsService.getEmployeeStatistics(officeId, regionId, date).stream()
            .map(statisticsMapper::toDto)
            .toList();
    }

}
