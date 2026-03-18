package plugin.orng.schedule.controller;

import java.util.*;

import lombok.*;
import org.springframework.security.access.prepost.*;
import org.springframework.web.bind.annotation.*;

import plugin.orng.schedule.aggregator.base.*;
import plugin.orng.schedule.api.*;
import plugin.orng.schedule.dto.*;
import plugin.orng.schedule.mapper.*;

@RestController
@RequiredArgsConstructor
public class WorkTimeController implements WorkTimeApi {

    private final WorkTimeAggregator workTimeAggregator;

    private final WorkTimeMapper workTimeMapper;

    @Override
    @PreAuthorize("hasAnyRole('OFFICE_HEAD', 'REGION_MANAGER')")
    public List<WorkTimeResponseDto> createWorkTimes(
        WorkTimeCreateListDto workTimeCreateListDto
    ) {
        return workTimeMapper.toDtoList(
            workTimeAggregator.createWorkTimes(workTimeMapper.dtoToModelList(
                workTimeCreateListDto.getItems())
            )
        );
    }

}
