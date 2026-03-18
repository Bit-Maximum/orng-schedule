package plugin.orng.schedule.repository;

import java.time.*;
import java.util.*;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.*;

import plugin.orng.schedule.entity.*;

public interface ShiftRepository extends JpaRepository<ShiftEntity, Long> {

    @Query("""
            select s from ShiftEntity s
            where s.deleted = false
              and s.scheduledOn between :from and :to
              and s.employeeId = :employeeId
            order by s.scheduledOn asc, s.startAt asc
        """)
    List<ShiftEntity> findEmployeeShiftsInRange(
        @Param("employeeId") Long employeeId,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to
    );

    @Query("""
            select s
            from ShiftEntity s
            where s.deleted = false
              and s.scheduledOn between :from and :to
              and s.employeeId in :employeeIds
        """)
    List<ShiftEntity> findEmployeesShiftsInRange(
        @Param("employeeIds") List<Long> employeeIds,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to
    );

    @Query("""
            select distinct s.employeeId
            from ShiftEntity s
            where s.deleted = false
              and s.scheduledOn between :from and :to
              and s.officeId = :officeId
            order by s.employeeId asc
        """)
    List<Long> findOfficeEmployeeIdsWithShiftsInRange(
        @Param("officeId") Long officeId,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to
    );

    @Query("""
            select distinct s.employeeId
            from ShiftEntity s
            where s.deleted = false
              and s.scheduledOn between :from and :to
              and s.officeId in :officeIds
            order by s.employeeId asc
        """)
    List<Long> findEmployeeIdsWithShiftsInOfficesRange(
        @Param("officeIds") List<Long> officeIds,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to
    );

    @Query("""
            select s from ShiftEntity s
            where s.deleted = false
              and s.scheduledOn between :from and :to
              and s.employeeId in :employeeIds
              and s.officeId = :officeId
            order by s.employeeId asc, s.scheduledOn asc, s.startAt asc
        """)
    List<ShiftEntity> findOfficeShiftsByEmployeesInRange(
        @Param("officeId") Long officeId,
        @Param("employeeIds") List<Long> employeeIds,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to
    );

    @Query("""
            select s from ShiftEntity s
            where s.deleted = false
              and s.scheduledOn between :from and :to
              and s.employeeId in :employeeIds
              and s.officeId in :officeIds
            order by s.employeeId asc, s.scheduledOn asc, s.startAt asc
        """)
    List<ShiftEntity> findRegionShiftsByEmployeesInRange(
        @Param("officeIds") List<Long> officeIds,
        @Param("employeeIds") List<Long> employeeIds,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to
    );

    @Query("""
            select distinct s.scheduledOn
            from ShiftEntity s
            where s.deleted = false
              and s.scheduledOn between :from and :to
              and s.employeeId = :employeeId
              and s.officeId = :officeId
            order by s.scheduledOn asc
        """)
    List<LocalDate> findEmployeeOfficeShiftDaysInRange(
        @Param("employeeId") Long employeeId,
        @Param("officeId") Long officeId,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to
    );

    @Query("""
            select distinct s.scheduledOn
            from ShiftEntity s
            where s.deleted = false
              and s.scheduledOn between :from and :to
              and s.employeeId = :employeeId
              and :startAt < s.endAt
              and :endAt > s.startAt
            order by s.scheduledOn asc
        """)
    List<LocalDate> findEmployeeOverlappingShiftDaysInRange(
        @Param("employeeId") Long employeeId,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to,
        @Param("startAt") LocalTime startAt,
        @Param("endAt") LocalTime endAt
    );

    @Query("""
            select s
            from ShiftEntity s
            where s.deleted = false
              and s.scheduledOn >= coalesce(:from, s.scheduledOn)
              and s.scheduledOn <= coalesce(:to, s.scheduledOn)
              and (:employeeIds is null or s.employeeId in :employeeIds)
              and (:officeId is null or s.officeId = :officeId)
            order by s.employeeId asc, s.scheduledOn asc, s.startAt asc
        """)
    List<ShiftEntity> findByFilters(
        @Param("officeId") Long officeId,
        @Param("employeeIds") List<Long> employeeIds,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to
    );

    @Query("""
            select distinct s.employeeId
            from ShiftEntity s
            where s.deleted = false
              and s.scheduledOn between :from and :to
              and s.officeId = :officeId
        """)
    List<Long> findEmployeeIdsByShiftPeriod(
        @Param("officeId") Long officeId,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to
    );

    @Query("""
            select (count(s) > 0)
            from ShiftEntity s
            where s.deleted = false
              and s.scheduledOn = :scheduledOn
              and s.employeeId = :employeeId
              and :startAt < s.endAt
              and :endAt > s.startAt
              and s.id not in :excludeIds
        """)
    boolean existsEmployeeOverlappingShiftOnDayExcludingIds(
        @Param("employeeId") Long employeeId,
        @Param("scheduledOn") LocalDate scheduledOn,
        @Param("startAt") LocalTime startAt,
        @Param("endAt") LocalTime endAt,
        @Param("excludeIds") List<Long> excludeIds
    );

    @Query("""
            select s
            from ShiftEntity s
            where s.employeeId = :employeeId
              and s.updatedAt > :changedAfter
        """)
    List<ShiftEntity> findUpdatedAfterForEmployee(
        @Param("employeeId") Long employeeId,
        @Param("changedAfter") ZonedDateTime changedAfter
    );

}
