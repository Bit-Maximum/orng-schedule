package plugin.orng.schedule.service;

import java.time.*;
import java.util.*;
import java.util.stream.*;

import lombok.*;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.*;

import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.exception.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.repository.*;

@Service
@RequiredArgsConstructor
public class AbsenceService {

    private final AbsenceRepository absenceRepository;

    private final AbsenceTypeRepository absenceTypeRepository;

    private final AbsenceMapper absenceMapper;

    private final ShiftRepository shiftRepository;

    @Transactional
    public List<AbsenceEntity> create(AbsencesCreateModel model) {

        LocalDate startOn = model.getStartOn();
        LocalDate endOn = model.getEndOn();

        if (startOn.isAfter(endOn)) {
            throw ScheduleExceptionFabric.badRequest(
                "Дата начала должна быть <= дате окончания.");
        }

        AbsenceTypeEntity type = absenceTypeRepository.findById(model.getAbsenceTypeId())
            .orElseThrow(() -> ScheduleExceptionFabric.badRequest(
                "Тип отсутствия не найден: " + model.getAbsenceTypeId()
            ));

        List<ShiftEntity> shifts =
            shiftRepository.findEmployeeShiftsInRange(
                model.getEmployeeId(),
                startOn,
                endOn
            );

        if (!shifts.isEmpty()) {
            String dates = shifts.stream()
                .map(ShiftEntity::getScheduledOn)
                .distinct()
                .sorted()
                .map(LocalDate::toString)
                .collect(Collectors.joining(", "));
            throw ScheduleExceptionFabric.conflict(
                "Нельзя создать отсутствие: есть смены в датах: " + dates);
        }

        List<AbsenceEntity> existing =
            absenceRepository.findEmployeeAbsencesInRange(
                model.getEmployeeId(),
                startOn,
                endOn);

        if (!existing.isEmpty()) {
            String dates = existing.stream()
                .map(AbsenceEntity::getAbsentOn)
                .distinct()
                .sorted()
                .map(LocalDate::toString)
                .collect(Collectors.joining(", "));
            throw ScheduleExceptionFabric.conflict(
                "У сотрудника уже есть отсутствие(я) в датах: " + dates);
        }

        List<AbsenceEntity> toSave = new ArrayList<>();
        for (LocalDate d = startOn; !d.isAfter(endOn); d = d.plusDays(1)) {
            AbsenceEntity entity = absenceMapper.toEntity(model, d);
            entity.setDeleted(false);
            entity.setAbsenceType(type);
            toSave.add(entity);
        }

        return absenceRepository.saveAll(toSave).stream()
            .sorted(Comparator.comparing(AbsenceEntity::getAbsentOn))
            .toList();
    }

    @Transactional
    public void delete(List<Long> absenceIds) {

        if (absenceIds == null || absenceIds.isEmpty()) {
            throw ScheduleExceptionFabric.badRequest(
                "Параметр id обязателен и не должен быть пустым.");
        }

        List<AbsenceEntity> entities = absenceRepository.findAllById(absenceIds);

        Set<Long> foundIds = entities.stream()
            .map(AbsenceEntity::getId)
            .collect(Collectors.toSet());

        List<Long> missing = absenceIds.stream()
            .filter(id -> !foundIds.contains(id))
            .toList();

        if (!missing.isEmpty()) {
            throw ScheduleExceptionFabric.absenceNotFound(missing.getFirst());
        }

        entities.stream()
            .filter(AbsenceEntity::isDeleted)
            .findFirst()
            .ifPresent(gone -> {
                throw ScheduleExceptionFabric.absenceGone(gone.getId());
            });

        entities.forEach(a -> a.setDeleted(true));
        absenceRepository.saveAll(entities);
    }

    @Transactional(readOnly = true)
    List<AbsenceEntity> loadActiveAbsencesByIdsOrThrow(List<Long> ids) {
        List<AbsenceEntity> entities = absenceRepository.findAllById(ids);

        Set<Long> foundIds = entities.stream()
            .map(AbsenceEntity::getId)
            .collect(Collectors.toSet());

        List<Long> missing = ids.stream()
            .filter(id -> !foundIds.contains(id))
            .toList();

        if (!missing.isEmpty()) {
            throw ScheduleExceptionFabric.absenceNotFound(missing.getFirst());
        }

        Optional<AbsenceEntity> gone = entities.stream()
            .filter(AbsenceEntity::isDeleted)
            .findFirst();
        if (gone.isPresent()) {
            throw ScheduleExceptionFabric.absenceGone(gone.get().getId());
        }

        return entities;
    }

    public List<AbsenceModel> getAbsencesByEmployeeIdsForPeriod(
        List<Long> employeeIds,
        LocalDate from,
        LocalDate to
    ) {
        return absenceMapper.toModelsList(
            absenceRepository.findEmployeesAbsencesInRange(employeeIds, from, to)
        );
    }

}
