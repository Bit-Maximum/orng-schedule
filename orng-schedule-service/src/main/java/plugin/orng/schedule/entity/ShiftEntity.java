package plugin.orng.schedule.entity;

import java.time.*;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Entity
@Table(name = "shifts")
public class ShiftEntity extends BaseEntity {

    @Column(nullable = false)
    private Long officeId;

    @Column(nullable = false)
    private Long employeeId;

    @Column(nullable = false)
    private LocalDate scheduledOn;

    @Column(nullable = false)
    private LocalTime startAt;

    @Column(nullable = false)
    private LocalTime endAt;

    @Column(name = "is_deleted", nullable = false)
    private boolean deleted;

}
