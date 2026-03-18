package plugin.orng.schedule.repository;

import java.time.*;
import java.util.*;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.*;

import plugin.orng.schedule.entity.*;

public interface AbsenceRepository extends JpaRepository<AbsenceEntity, Long> {

    @Query("""
            select a
            from AbsenceEntity a
            join fetch a.absenceType t
            where a.deleted = false
              and a.employeeId = :employeeId
              and a.absentOn between :from and :to
            order by a.absentOn asc
        """)
    List<AbsenceEntity> findEmployeeAbsencesInRange(
        @Param("employeeId") Long employeeId,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to
    );

    @Query("""
        select a
        from AbsenceEntity a
        join fetch a.absenceType t
        where a.deleted = false
          and a.employeeId in :employeeIds
          and a.absentOn between :from and :to
        order by a.absentOn asc
    """)
    List<AbsenceEntity> findEmployeesAbsencesInRange(
        @Param("employeeIds") List<Long> employeeIds,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to
    );

}
