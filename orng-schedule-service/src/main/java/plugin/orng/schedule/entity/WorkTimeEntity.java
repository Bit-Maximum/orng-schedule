package plugin.orng.schedule.entity;

import java.time.*;
import java.util.*;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.proxy.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "work_times")
public class WorkTimeEntity extends BaseEntity {

    @Column(nullable = false)
    private Long employeeId;

    @Column(nullable = false)
    private Long officeId;

    @Column(nullable = false)
    private LocalDate dateOn;

    @Column(nullable = false)
    private Integer workedMinutes;

    @Override
    public final boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null) {
            return false;
        }
        Class<?> objectEffectiveClass = o instanceof HibernateProxy proxy
            ? proxy.getHibernateLazyInitializer().getPersistentClass()
            : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy proxy
            ? proxy.getHibernateLazyInitializer().getPersistentClass()
            : this.getClass();

        if (thisEffectiveClass != objectEffectiveClass) {
            return false;
        }
        WorkTimeEntity that = (WorkTimeEntity) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy proxy
            ? hashCode(proxy)
            : getClass().hashCode();
    }

    private int hashCode(HibernateProxy proxy) {
        return proxy.getHibernateLazyInitializer()
            .getPersistentClass()
            .hashCode();
    }

}
