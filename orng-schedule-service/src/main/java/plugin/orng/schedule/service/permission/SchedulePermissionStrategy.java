package plugin.orng.schedule.service.permission;

public interface SchedulePermissionStrategy {

    boolean supports(SchedulePermissionContext ctx);

    void check(SchedulePermissionContext ctx);

}
