package plugin.orng.schedule.config;

import java.time.*;
import java.util.*;

import lombok.*;
import org.springframework.boot.context.properties.*;

@Getter
@Setter
@ConfigurationProperties(prefix = "orng.worktime")
public class ScheduleTimeProperties {

    /*
     * Временная зона, по которой происходит отсчёт времени.
     * Формат: Asia/Krasnoyarsk
     */
    private TimeZone dayBarrierTimezone;

    /*
     * Рабочие дни недели.
     */
    private Set<DayOfWeek> workDaysOfWeek;

    /*
     * Размер страницы, указываемый
     * при получении всех страниц с сотрудниками.
     */
    private int employeeRequestPageSize;

}
