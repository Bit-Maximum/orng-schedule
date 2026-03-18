package plugin.orng.schedule.aggregator.base;

import java.util.*;

import plugin.orng.schedule.model.*;

public interface WorkTimeAggregator {

    List<WorkTimeModel> createWorkTimes(List<WorkTimeModel> items);

}
