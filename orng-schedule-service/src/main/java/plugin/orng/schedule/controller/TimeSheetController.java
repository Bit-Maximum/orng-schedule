package plugin.orng.schedule.controller;

import lombok.*;
import org.springframework.security.access.prepost.*;
import org.springframework.web.bind.annotation.*;

import plugin.orng.schedule.aggregator.base.*;
import plugin.orng.schedule.api.*;
import plugin.orng.schedule.dto.timesheet.*;
import plugin.orng.schedule.mapper.timesheet.*;

@RestController
@RequiredArgsConstructor
public class TimeSheetController implements TimeSheetApi {

    private final TimeSheetAggregator timeSheetAggregator;

    private final TimeSheetMapper timeSheetMapper;

    @Override
    @PreAuthorize("hasRole('OFFICE_HEAD')")
    public TimesheetResponseDto getTimeSheetByOffice(
        long officeId,
        Long positionId,
        int year,
        int month
    ) {
        return timeSheetAggregator.buildTimeSheetByOffice(officeId, positionId, year, month);
    }

    @Override
    @PreAuthorize("hasRole('REGION_MANAGER')")
    public TimesheetResponseDto getTimeSheetByRegion(
        long regionId,
        TimeSheetRegionRequestDto requestDto
    ) {
        return timeSheetAggregator.buildTimeSheetByRegion(
            regionId,
            timeSheetMapper.toModel(requestDto)
        );
    }

}
