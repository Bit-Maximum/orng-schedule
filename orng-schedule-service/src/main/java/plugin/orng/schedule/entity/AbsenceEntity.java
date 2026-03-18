package plugin.orng.schedule.entity;

import java.time.*;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Entity
@Table(name = "absences")
public class AbsenceEntity extends BaseEntity {

    @Column(nullable = false)
    private Long employeeId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "absence_type_id", nullable = false)
    private AbsenceTypeEntity absenceType;

    @Column(nullable = false)
    private LocalDate absentOn;

    @Column(name = "is_deleted", nullable = false)
    private boolean deleted;

}
