package plugin.orng.schedule.aggregator;

import java.time.*;
import java.util.*;

import org.mockito.*;
import org.mockito.junit.jupiter.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import static org.assertj.core.api.Assertions.*;

import plugin.orng.schedule.config.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.service.base.*;

@ExtendWith(MockitoExtension.class)
class WorkTimeAggregatorImplTest {

    @Mock
    ScheduleTimeProperties props;

    @Mock
    WorkTimeService workTimeService;

    @Mock
    WorkTimeMapper mapper;

    @InjectMocks
    WorkTimeAggregatorImpl aggregator;

    @BeforeEach
    void setUp() {
        when(props.getDayBarrierTimezone()).thenReturn(TimeZone.getTimeZone("UTC"));
    }

    @Test
    void createWorkTimes_shouldThrow_whenHasFutureDates() {
        LocalDate tomorrowUtc = LocalDate.now(ZoneId.of("UTC")).plusDays(1);

        WorkTimeModel item = new WorkTimeModel(
            null,
            1L,
            1L,
            tomorrowUtc,
            10
        );

        assertThatThrownBy(() -> aggregator.createWorkTimes(List.of(item)))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("позже текущей даты");

        verifyNoInteractions(workTimeService);
        verifyNoInteractions(mapper);
    }

    @Test
    void createWorkTimes_shouldThrow_whenHasDuplicatesByKey() {
        LocalDate todayUtc = LocalDate.now(ZoneId.of("UTC"));

        WorkTimeModel a = new WorkTimeModel(null, 1L, 1L, todayUtc, 10);
        WorkTimeModel b = new WorkTimeModel(null, 1L, 1L, todayUtc, 20);
        WorkTimeModel c = new WorkTimeModel(null, 2L, 1L, todayUtc, 30);

        WorkTimeKeyModel sameKey = new WorkTimeKeyModel(
            1L,
            1L,
            todayUtc
        );
        WorkTimeKeyModel otherKey = new WorkTimeKeyModel(
            2L,
            1L,
            todayUtc
        );

        when(mapper.toKeyModel(a)).thenReturn(sameKey);
        when(mapper.toKeyModel(b)).thenReturn(sameKey);
        when(mapper.toKeyModel(c)).thenReturn(otherKey);

        assertThatThrownBy(() -> aggregator.createWorkTimes(List.of(a, b, c)))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("дубликатов");

        verifyNoInteractions(workTimeService);
        verify(mapper).toKeyModel(a);
        verify(mapper).toKeyModel(b);
        verify(mapper).toKeyModel(c);
    }

    @Test
    void createWorkTimes_shouldAllow_whenValid() {
        LocalDate todayUtc = LocalDate.now(ZoneId.of("UTC"));

        WorkTimeModel a = new WorkTimeModel(
            null,
            1L,
            1L,
            todayUtc,
            10
        );
        WorkTimeModel b = new WorkTimeModel(
            null,
            2L,
            1L,
            todayUtc,
            20
        );

        when(mapper.toKeyModel(a)).thenReturn(new WorkTimeKeyModel(
            1L,
            1L,
            todayUtc
        ));
        when(mapper.toKeyModel(b)).thenReturn(new WorkTimeKeyModel(
            2L,
            1L,
            todayUtc
        ));

        List<WorkTimeModel> saved = List.of(
            new WorkTimeModel(100L, 1L, 1L, todayUtc, 10),
            new WorkTimeModel(200L, 2L, 1L, todayUtc, 20)
        );

        when(workTimeService.createWorkTimes(List.of(a, b))).thenReturn(saved);

        List<WorkTimeModel> result = aggregator.createWorkTimes(List.of(a, b));

        assertThat(result).isEqualTo(saved);

        verify(mapper).toKeyModel(a);
        verify(mapper).toKeyModel(b);
        verify(workTimeService).createWorkTimes(List.of(a, b));
        verifyNoMoreInteractions(workTimeService);
    }

}
