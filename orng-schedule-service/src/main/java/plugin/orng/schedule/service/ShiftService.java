package plugin.orng.schedule.service;

import java.time.*;
import java.util.*;
import java.util.stream.*;

import feign.*;
import lombok.*;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.*;

import plugin.orng.notification.*;
import plugin.orng.notification.dto.*;
import plugin.orng.office.dto.*;
import plugin.orng.schedule.client.*;
import plugin.orng.schedule.entity.*;
import plugin.orng.schedule.exception.*;
import plugin.orng.schedule.mapper.*;
import plugin.orng.schedule.model.*;
import plugin.orng.schedule.repository.*;

@Service
@RequiredArgsConstructor
public class ShiftService {

    private final ShiftRepository shiftRepository;

    private final AbsenceRepository absenceRepository;

    private final ShiftMapper shiftMapper;

    private final ScheduleExternalDataService scheduleExternalDataService;

    private final NotificationProducer notificationProducer;

    @Transactional
    public List<ShiftEntity> create(ShiftsCreateModel model) {

        Long officeId = model.getOfficeId();
        Long employeeId = model.getEmployeeId();

        if (!model.getStartAt().isBefore(model.getEndAt())) {
            throw ScheduleExceptionFabric.badRequest(
                "Время начала должно быть раньше времени окончания.");
        }

        LocalDate startOn = model.getStartOn();
        LocalDate endOn = model.getEndOn();

        if (startOn.isAfter(endOn)) {
            throw ScheduleExceptionFabric.badRequest(
                "Дата начала должна быть <= дате окончания.");
        }

        List<WorkingHoursDto> workingHours =
            scheduleExternalDataService.fetchWorkingHoursOrThrow(officeId);
        validateShiftWithinOfficeHoursOrThrow(
            workingHours,
            startOn,
            endOn,
            model.getStartAt(),
            model.getEndAt()
        );

        List<AbsenceEntity> absences =
            absenceRepository.findEmployeeAbsencesInRange(employeeId, startOn, endOn);

        if (!absences.isEmpty()) {
            String dates = absences.stream()
                .map(AbsenceEntity::getAbsentOn)
                .distinct()
                .sorted()
                .map(LocalDate::toString)
                .collect(Collectors.joining(", "));
            throw ScheduleExceptionFabric.conflict(
                "Нельзя создать смену: отсутствие в датах: " + dates);
        }

        List<LocalDate> sameOfficeDays =
            shiftRepository.findEmployeeOfficeShiftDaysInRange(
                employeeId,
                officeId,
                startOn,
                endOn);

        List<LocalDate> overlapDays =
            shiftRepository.findEmployeeOverlappingShiftDaysInRange(
                employeeId,
                startOn,
                endOn,
                model.getStartAt(),
                model.getEndAt()
            );

        if (!sameOfficeDays.isEmpty() || !overlapDays.isEmpty()) {
            List<String> parts = new ArrayList<>();

            if (!sameOfficeDays.isEmpty()) {
                String dates = sameOfficeDays.stream()
                    .distinct()
                    .sorted()
                    .map(LocalDate::toString)
                    .collect(Collectors.joining(", "));
                parts.add("У сотрудника уже есть смена в этом офисе в датах: " + dates);
            }

            if (!overlapDays.isEmpty()) {
                String dates = overlapDays.stream()
                    .distinct()
                    .sorted()
                    .map(LocalDate::toString)
                    .collect(Collectors.joining(", "));
                parts.add("Время пересекается со сменами сотрудника в другом офисе в датах: " + dates);
            }

            throw ScheduleExceptionFabric.conflict(String.join("; ", parts));
        }

        List<ShiftEntity> toSave = new ArrayList<>();
        for (LocalDate d = startOn; !d.isAfter(endOn); d = d.plusDays(1)) {
            ShiftEntity entity = shiftMapper.toEntity(model, d);
            entity.setOfficeId(officeId);
            entity.setDeleted(false);
            toSave.add(entity);
        }

        notificationProducer.notifyEmployeeScheduleUpdated(
            EmployeeNotificationDto.builder()
                .employeeId(employeeId)
                .build()
        );
        return shiftRepository.saveAll(toSave).stream()
            .sorted(Comparator.comparing(ShiftEntity::getScheduledOn)
                .thenComparing(ShiftEntity::getStartAt))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<EmployeeShiftsModel> getShifts(
        Long officeId,
        List<Long> employeeIds,
        LocalDate from,
        LocalDate to
    ) {
        if (from != null && to != null && from.isAfter(to)) {
            throw ScheduleExceptionFabric.badRequest(
                "Дата from должна быть <= дате to.");
        }

        List<Long> normalizedEmployeeIds = (employeeIds == null || employeeIds.isEmpty())
            ? null
            : employeeIds;

        return buildEmployeeShifts(
            shiftRepository.findByFilters(
                officeId,
                normalizedEmployeeIds,
                from,
                to
            )
        );
    }

    @Transactional(readOnly = true)
    public List<Long> getEmployeeIdsByShiftPeriod(
        Long officeId,
        LocalDate from,
        LocalDate to
    ) {
        return shiftRepository.findEmployeeIdsByShiftPeriod(
            officeId,
            from,
            to
        );
    }

    @Transactional(readOnly = true)
    public List<EmployeeShiftsModel> getShiftsByEmployees(
        List<Long> employeeIds,
        LocalDate from,
        LocalDate to
    ) {
        return buildEmployeeShifts(
            shiftRepository.findEmployeesShiftsInRange(
                employeeIds,
                from,
                to
            )
        );
    }

    @Transactional
    public List<ShiftEntity> update(List<Long> shiftIds, ShiftUpdateModel model) {
        List<Long> normalizedIds = normalizeShiftIdsOrThrow(shiftIds);

        if (!model.getStartAt().isBefore(model.getEndAt())) {
            throw ScheduleExceptionFabric.badRequest(
                "Время начала должно быть раньше времени окончания.");
        }

        List<ShiftEntity> entities = loadActiveShiftsByIdsOrThrow(normalizedIds);

        Map<Long, List<WorkingHoursDto>> hoursByOffice = new HashMap<>();
        for (ShiftEntity entity : entities) {
            hoursByOffice.computeIfAbsent(
                entity.getOfficeId(),
                scheduleExternalDataService::fetchWorkingHoursOrThrow);
        }

        List<ShiftEntity> updated = new ArrayList<>(entities.size());
        for (ShiftEntity entity : entities) {
            List<WorkingHoursDto> workingHours = hoursByOffice.getOrDefault(
                entity.getOfficeId(),
                List.of());

            validateShiftWithinOfficeHoursOrThrow(
                workingHours,
                entity.getScheduledOn(),
                entity.getScheduledOn(),
                model.getStartAt(),
                model.getEndAt()
            );

            boolean overlaps = shiftRepository.existsEmployeeOverlappingShiftOnDayExcludingIds(
                entity.getEmployeeId(),
                entity.getScheduledOn(),
                model.getStartAt(),
                model.getEndAt(),
                normalizedIds
            );

            if (overlaps) {
                throw ScheduleExceptionFabric.conflict(
                    "Время пересекается с другой сменой сотрудника на дату " + entity.getScheduledOn());
            }

            shiftMapper.updateEntity(model, entity);
            updated.add(entity);
        }

        notifyEmployeesByShiftEntities(updated);

        return shiftRepository.saveAll(updated).stream()
            .sorted(Comparator.comparing(ShiftEntity::getScheduledOn)
                .thenComparing(ShiftEntity::getStartAt))
            .toList();
    }

    @Transactional
    public void delete(List<Long> shiftIds) {
        List<Long> normalizedIds = normalizeShiftIdsOrThrow(shiftIds);

        List<ShiftEntity> entities = loadActiveShiftsByIdsOrThrow(normalizedIds);

        entities.forEach(e -> e.setDeleted(true));

        notifyEmployeesByShiftEntities(entities);

        shiftRepository.saveAll(entities);
    }

    private void notifyEmployeesByShiftEntities(List<ShiftEntity> entities) {
        List<Long> employeeIds = entities.stream()
            .map(ShiftEntity::getEmployeeId)
            .distinct()
            .toList();

        for (Long employeeId : employeeIds) {
            notificationProducer.notifyEmployeeScheduleUpdated(
                EmployeeNotificationDto.builder()
                    .employeeId(employeeId)
                    .build()
            );
        }
    }

    private List<Long> normalizeShiftIdsOrThrow(List<Long> shiftIds) {
        if (shiftIds == null || shiftIds.isEmpty()) {
            throw ScheduleExceptionFabric.badRequest(
                "Параметр id обязателен и не должен быть пустым.");
        }

        List<Long> normalized = shiftIds.stream()
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        if (normalized.isEmpty()) {
            throw ScheduleExceptionFabric.badRequest(
                "Параметр id обязателен и не должен быть пустым.");
        }

        return normalized;
    }

    @Transactional
    List<ShiftEntity> loadActiveShiftsByIdsOrThrow(List<Long> ids) {
        List<ShiftEntity> entities = shiftRepository.findAllById(ids);

        Set<Long> foundIds = entities.stream()
            .map(ShiftEntity::getId)
            .collect(Collectors.toSet());

        List<Long> missing = ids.stream()
            .filter(id -> !foundIds.contains(id))
            .toList();

        if (!missing.isEmpty()) {
            throw ScheduleExceptionFabric.shiftNotFound(missing.getFirst());
        }

        Optional<ShiftEntity> gone = entities.stream()
            .filter(ShiftEntity::isDeleted)
            .findFirst();
        if (gone.isPresent()) {
            throw ScheduleExceptionFabric.shiftGone(gone.get().getId());
        }

        return entities;
    }

    private void validateShiftWithinOfficeHoursOrThrow(
        List<WorkingHoursDto> workingHours,
        LocalDate startOn,
        LocalDate endOn,
        LocalTime startAt,
        LocalTime endAt
    ) {
        List<WorkingHoursDto> hours =
            workingHours != null
                ? workingHours
                : List.of();

        List<LocalDate> invalidDates = new ArrayList<>();

        for (LocalDate d = startOn; !d.isAfter(endOn); d = d.plusDays(1)) {
            int dayOfWeek = d.getDayOfWeek().getValue();

            List<WorkingHoursDto> dayIntervals = hours.stream()
                .filter(h -> h.getDayOfWeek() == dayOfWeek)
                .toList();

            if (dayIntervals.isEmpty()) {
                invalidDates.add(d);
                continue;
            }

            boolean fitsAnyInterval = dayIntervals.stream().anyMatch(h ->
                !startAt.isBefore(h.getStartsOn()) && !endAt.isAfter(h.getEndsOn())
            );

            if (!fitsAnyInterval) {
                invalidDates.add(d);
            }
        }

        if (!invalidDates.isEmpty()) {
            String dates = invalidDates.stream()
                .distinct()
                .sorted()
                .map(LocalDate::toString)
                .collect(Collectors.joining(", "));

            throw ScheduleExceptionFabric.badRequest(
                "Смена выходит за рабочие часы офиса в датах: " + dates
            );
        }
    }

    public List<ShiftModel> getUpdatedAfter(Long employeeId, ZonedDateTime changedAfter) {
        return shiftMapper.toShiftModelsList(
            shiftRepository.findUpdatedAfterForEmployee(employeeId, changedAfter)
        );
    }

    private List<EmployeeShiftsModel> buildEmployeeShifts(List<ShiftEntity> shifts) {
        Map<Long, List<ShiftEntity>> grouped = shifts.stream()
            .collect(Collectors.groupingBy(
                ShiftEntity::getEmployeeId,
                LinkedHashMap::new,
                Collectors.toList()
            ));

        return grouped.entrySet().stream()
            .map(e -> new EmployeeShiftsModel(e.getKey(), e.getValue()))
            .toList();
    }

}
