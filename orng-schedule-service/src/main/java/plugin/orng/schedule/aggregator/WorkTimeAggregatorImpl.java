package plugin.orng.schedule.aggregator;

import java.time.*;
import java.util.*;

import lombok.*;
import org.springframework.stereotype.*;

import plugin.orng.schedule.aggregator.base.*;
import plugin.orng.schedule.config.*;
import plugin.orng.schedule.exception.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.service.base.*;

@Service
@RequiredArgsConstructor
public class WorkTimeAggregatorImpl implements WorkTimeAggregator {

    private final WorkTimeService workTimeService;

    private final WorkTimeMapper mapper;

    private final ScheduleTimeProperties props;

    @Override
    public List<WorkTimeModel> createWorkTimes(List<WorkTimeModel> items) {
        ZonedDateTime now = ZonedDateTime.now(props.getDayBarrierTimezone().toZoneId());

        boolean hasFutureDates = items.stream()
            .map(WorkTimeModel::dateOn)
            .anyMatch(dateOn -> dateOn.isAfter(now.toLocalDate()));

        if (hasFutureDates) {
            throw ScheduleExceptionFabric.badRequest(
                "Одна или несколько дат записи позже текущей даты по временной зоне: "
                + props.getDayBarrierTimezone().getDisplayName());
        }

        long uniqueRecords = items.stream()
            .map(mapper::toKeyModel)
            .distinct()
            .count();

        if (uniqueRecords != items.size()) {
            throw ScheduleExceptionFabric.badRequest(
                "В запросе найдены несколько дубликатов записей рабочего времени"
            );
        }

        return workTimeService.createWorkTimes(items);
    }

}
