package plugin.orng.schedule.service;

import java.time.*;
import java.util.*;

import org.mockito.*;
import org.mockito.junit.jupiter.*;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import static org.assertj.core.api.Assertions.*;

import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.repository.*;

@ExtendWith(MockitoExtension.class)
class WorkTimeServiceImplTest {

    @Mock
    WorkTimeRepository repository;

    @Mock
    WorkTimeMapper mapper;

    @InjectMocks
    WorkTimeServiceImpl service;

    @Test
    void createWorkTimes_shouldInsert_whenEntityNotExists() {
        WorkTimeModel input = new WorkTimeModel(
            null,
            1L,
            1L,
            LocalDate.of(2026, 1, 15),
            60
        );

        WorkTimeEntity newEntity = mock(WorkTimeEntity.class);
        WorkTimeEntity savedEntity = mock(WorkTimeEntity.class);

        WorkTimeModel output = new WorkTimeModel(
            10L,
            1L,
            1L,
            LocalDate.of(2026, 1, 15),
            60
        );

        when(repository.findOne(
            1L,
            LocalDate.of(2026, 1, 15),
            1L)
        ).thenReturn(Optional.empty());
        when(mapper.toEntity(input)).thenReturn(newEntity);
        when(repository.save(newEntity)).thenReturn(savedEntity);
        when(mapper.entityToModel(savedEntity)).thenReturn(output);

        List<WorkTimeModel> result = service.createWorkTimes(List.of(input));

        assertThat(result).containsExactly(output);

        verify(repository).findOne(
            1L,
            LocalDate.of(2026, 1, 15),
            1L
        );
        verify(mapper).toEntity(input);
        verify(repository).save(newEntity);
        verify(mapper).entityToModel(savedEntity);

        verify(newEntity, never()).setWorkedMinutes(anyInt());
    }

    @Test
    void createWorkTimes_shouldUpdate_whenEntityExists() {
        WorkTimeModel input = new WorkTimeModel(
            null,
            1L,
            1L,
            LocalDate.of(2026, 1, 15),
            120
        );

        WorkTimeEntity existing = mock(WorkTimeEntity.class);
        WorkTimeEntity savedEntity = mock(WorkTimeEntity.class);

        WorkTimeModel output = new WorkTimeModel(
            10L,
            1L,
            1L,
            LocalDate.of(2026, 1, 15),
            120
        );

        when(repository.findOne(
            1L,
            LocalDate.of(2026, 1, 15),
            1L)
        ).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(savedEntity);
        when(mapper.entityToModel(savedEntity)).thenReturn(output);

        List<WorkTimeModel> result = service.createWorkTimes(List.of(input));

        assertThat(result).containsExactly(output);

        verify(repository).findOne(
            1L,
            LocalDate.of(2026, 1, 15),
            1L
        );
        verify(existing).setWorkedMinutes(120);
        verify(mapper, never()).toEntity(any(WorkTimeModel.class));
        verify(repository).save(existing);
        verify(mapper).entityToModel(savedEntity);
    }

    @Test
    void createWorkTimes_shouldProcessAllItems_inOrder() {
        WorkTimeModel a = new WorkTimeModel(
            null,
            1L,
            1L,
            LocalDate.of(2026, 1, 15),
            10
        );
        WorkTimeModel b = new WorkTimeModel(
            null,
            2L,
            1L,
            LocalDate.of(2026, 1, 15),
            20
        );

        WorkTimeEntity aEntity = mock(WorkTimeEntity.class);
        WorkTimeEntity bEntity = mock(WorkTimeEntity.class);

        WorkTimeEntity aSaved = mock(WorkTimeEntity.class);
        WorkTimeEntity bSaved = mock(WorkTimeEntity.class);

        WorkTimeModel aOut = new WorkTimeModel(
            1L,
            1L,
            1L,
            LocalDate.of(2026, 1, 15),
            10
        );
        WorkTimeModel bOut = new WorkTimeModel(
            2L,
            2L,
            1L,
            LocalDate.of(2026, 1, 15),
            20
        );

        when(repository.findOne(
            1L,
            LocalDate.of(2026, 1, 15),
            1L)
        ).thenReturn(Optional.empty());
        when(repository.findOne(
            2L,
            LocalDate.of(2026, 1, 15),
            1L)
        ).thenReturn(Optional.empty());

        when(mapper.toEntity(a)).thenReturn(aEntity);
        when(mapper.toEntity(b)).thenReturn(bEntity);

        when(repository.save(aEntity)).thenReturn(aSaved);
        when(repository.save(bEntity)).thenReturn(bSaved);

        when(mapper.entityToModel(aSaved)).thenReturn(aOut);
        when(mapper.entityToModel(bSaved)).thenReturn(bOut);

        List<WorkTimeModel> result = service.createWorkTimes(List.of(a, b));

        assertThat(result).containsExactly(aOut, bOut);

        InOrder inOrder = inOrder(repository, mapper);
        inOrder.verify(repository).findOne(
            1L,
            LocalDate.of(2026, 1, 15),
            1L
        );
        inOrder.verify(mapper).toEntity(a);
        inOrder.verify(repository).save(aEntity);
        inOrder.verify(mapper).entityToModel(aSaved);

        inOrder.verify(repository).findOne(
            2L,
            LocalDate.of(2026, 1, 15),
            1L
        );
        inOrder.verify(mapper).toEntity(b);
        inOrder.verify(repository).save(bEntity);
        inOrder.verify(mapper).entityToModel(bSaved);
    }

    @Test
    void findAllByEmployees_shouldCallRepositoryWithRange_andMapResult() {
        List<Long> employeeIds = List.of(10L, 20L);
        DateRange range = new DateRange(
            LocalDate.of(2026, 2, 1),
            LocalDate.of(2026, 2, 28),
            LocalDate.of(2026, 2, 15));

        List<WorkTimeEntity> entities = List.of(
            mock(WorkTimeEntity.class),
            mock(WorkTimeEntity.class)
        );
        when(repository.findAllByEmployees(employeeIds, range.startDate(), range.endDate()))
            .thenReturn(entities);

        List<WorkTimeModel> models = List.of(mock(WorkTimeModel.class), mock(WorkTimeModel.class));
        when(mapper.entityToModelList(entities)).thenReturn(models);

        List<WorkTimeModel> result = service.findAllByEmployees(employeeIds, range);

        assertThat(result).isSameAs(models);

        verify(repository).findAllByEmployees(
            employeeIds,
            range.startDate(),
            range.endDate());
        verify(mapper).entityToModelList(entities);
        verifyNoMoreInteractions(repository, mapper);
    }

    @Test
    void findAllByEmployees_shouldReturnEmpty_whenRepositoryReturnsEmpty() {
        List<Long> employeeIds = List.of(1L);
        DateRange range = new DateRange(
            LocalDate.of(2026, 2, 1),
            LocalDate.of(2026, 2, 28),
            LocalDate.of(2026, 2, 15));

        when(repository.findAllByEmployees(employeeIds, range.startDate(), range.endDate()))
            .thenReturn(List.of());

        when(mapper.entityToModelList(List.of())).thenReturn(List.of());

        List<WorkTimeModel> result = service.findAllByEmployees(employeeIds, range);

        assertThat(result).isEmpty();

        verify(repository).findAllByEmployees(
            employeeIds,
            range.startDate(),
            range.endDate()
        );
        verify(mapper).entityToModelList(List.of());
        verifyNoMoreInteractions(repository, mapper);
    }

}