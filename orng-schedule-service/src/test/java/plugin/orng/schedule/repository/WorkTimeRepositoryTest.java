package plugin.orng.schedule.repository;

import java.time.*;
import java.util.*;

import org.springframework.beans.factory.annotation.*;
import org.springframework.dao.*;

import org.junit.jupiter.api.*;

import static org.assertj.core.api.Assertions.*;

import plugin.orng.schedule.*;
import plugin.orng.schedule.entity.*;

class WorkTimeRepositoryTest extends AbstractTest {

    @Autowired
    private WorkTimeRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void findOne_shouldReturnEmpty_whenNotExists() {
        Optional<WorkTimeEntity> result = repository.findOne(
            1L,
            LocalDate.of(2026, 1, 15),
            1L
        );

        assertThat(result).isEmpty();
    }

    @Test
    void findOne_shouldReturnEntity_whenExists() {
        WorkTimeEntity saved = repository.save(
            new WorkTimeEntity(
                1L,
                1L,
                LocalDate.of(2026, 1, 15),
                60
            )
        );

        Optional<WorkTimeEntity> result = repository.findOne(
            1L,
            LocalDate.of(2026, 1, 15),
            1L
        );

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(saved.getId());
        assertThat(result.get().getEmployeeId()).isEqualTo(1L);
        assertThat(result.get().getOfficeId()).isEqualTo(1L);
        assertThat(result.get().getDateOn()).isEqualTo(LocalDate.of(2026, 1, 15));
        assertThat(result.get().getWorkedMinutes()).isEqualTo(60);
    }

    @Test
    void save_shouldFailOnUniqueConstraint_forSameEmployeeOfficeDate() {
        repository.save(new WorkTimeEntity(
                1L,
                1L,
                LocalDate.of(2026, 1, 15),
                10
            )
        );

        assertThatThrownBy(() -> repository.save(
            new WorkTimeEntity(
                1L,
                1L,
                LocalDate.of(2026, 1, 15),
                20
            ))).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void save_shouldFailOnCheckConstraint_whenWorkedMinutesOutOfRange() {
        assertThatThrownBy(() -> repository.save(
            new WorkTimeEntity(
                1L,
                1L,
                LocalDate.of(2026, 1, 15),
                2000
            ))).isInstanceOf(DataIntegrityViolationException.class);
    }

}