package plugin.orng.schedule.service.permission;

import java.util.*;

import org.springframework.security.core.authority.*;

public record SchedulePermissionContext(
    PermissionAction action,
    Long officeId,
    List<Long> employeeIds,
    List<SimpleGrantedAuthority> authorities
) {

    public boolean hasAuthority(String authority) {
        return authorities != null
               && authorities.stream().anyMatch(
            a -> authority.equals(a.getAuthority())
        );
    }

}
