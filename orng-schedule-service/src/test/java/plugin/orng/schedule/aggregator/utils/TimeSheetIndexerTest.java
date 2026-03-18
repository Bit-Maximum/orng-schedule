package plugin.orng.schedule.aggregator.utils;

import java.time.*;
import java.util.*;

import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.*;

import plugin.orng.schedule.aggregator.utils.model.*;
import plugin.orng.schedule.model.*;

class TimeSheetIndexerTest {

    @Test
    void indexAbsences_shouldIndexByEmployeeAndDate() {
        LocalDate day1 = LocalDate.of(2026, 3, 1);
        LocalDate day2 = LocalDate.of(2026, 3, 2);

        AbsenceModel absence1 = new AbsenceModel(
            1L,
            null,
            day1
        );
        AbsenceModel absence2 = new AbsenceModel(
            1L,
            null,
            day2
        );
        AbsenceModel absence3 = new AbsenceModel(
            2L,
            null,
            day1
        );

        Map<EmployeeDateKey, AbsenceModel> idx =
            TimeSheetIndexer.indexAbsences(List.of(absence1, absence2, absence3));

        assertThat(idx)
            .hasSize(3)
            .containsEntry(new EmployeeDateKey(1L, day1), absence1)
            .containsEntry(new EmployeeDateKey(1L, day2), absence2)
            .containsEntry(new EmployeeDateKey(2L, day1), absence3);
    }

    @Test
    void indexAbsences_shouldThrowOnDuplicateKey() {
        LocalDate day = LocalDate.of(2026, 3, 1);

        AbsenceModel absence1 = new AbsenceModel(
            1L,
            null,
            day
        );
        AbsenceModel absence2 = new AbsenceModel(
            1L,
            null,
            day
        );

        assertThatThrownBy(() -> TimeSheetIndexer.indexAbsences(List.of(absence1, absence2)))
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void indexWorkTimes_shouldIndexByEmployeeDate_andMergeMultipleWorksOnSameDay() {
        LocalDate day = LocalDate.of(2026, 3, 1);

        WorkTimeModel work1 = new WorkTimeModel(1L, 1L, 10L, day, 60);
        WorkTimeModel work2 = new WorkTimeModel(2L, 1L, 11L, day, 30);
        WorkTimeModel work3 = new WorkTimeModel(3L, 2L, 10L, day, 15);
        WorkTimeModel merged = new WorkTimeModel(1L, 1L, 10L, day, 90);

        Map<EmployeeDateKey, WorkTimeModel> idx =
            TimeSheetIndexer.indexWorkTimes(List.of(work1, work2, work3));

        assertThat(idx)
            .hasSize(2)
            .containsEntry(new EmployeeDateKey(1L, day), merged)
            .containsEntry(new EmployeeDateKey(2L, day), work3);
    }

}
