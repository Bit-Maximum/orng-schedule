package plugin.orng.schedule.repository;

import java.time.*;
import java.util.*;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.*;

import plugin.orng.schedule.entity.*;

public interface WorkTimeRepository extends JpaRepository<WorkTimeEntity, Long> {

    @Query("""
            select wt
            from WorkTimeEntity wt
            where wt.employeeId = :employeeId
                and wt.dateOn = :dateOn
                and wt.officeId = :officeId
        """)
    Optional<WorkTimeEntity> findOne(
        @Param("employeeId") Long employeeId,
        @Param("dateOn") LocalDate dateOn,
        @Param("officeId") Long officeId
    );

    @Query("""
            select wt
            from WorkTimeEntity wt
            where wt.employeeId in :employeeIds
                and wt.dateOn between :startDate and :endDate
                and wt.officeId = :officeId
        """)
    List<WorkTimeEntity> findAllByEmployeesInOffice(
        @Param("officeId") Long officeId,
        @Param("employeeIds") List<Long> employeeIds,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    @Query("""
        select wt
        from WorkTimeEntity wt
        where wt.employeeId in :employeeIds
          and wt.officeId in :officeIds
          and wt.dateOn between :startDate and :endDate
    """)
    List<WorkTimeEntity> findAllByEmployeesInOffices(
        @Param("employeeIds") List<Long> employeeIds,
        @Param("officeIds") List<Long> officeIds,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    @Query("""
            select wt
            from WorkTimeEntity wt
            where wt.employeeId in :employeeIds
                and wt.dateOn between :startDate and :endDate
        """)
    List<WorkTimeEntity> findAllByEmployees(
        @Param("employeeIds") List<Long> employeeIds,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

}
