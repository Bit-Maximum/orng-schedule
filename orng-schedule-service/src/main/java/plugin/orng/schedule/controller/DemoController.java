package plugin.orng.schedule.controller;

import lombok.*;
import org.springframework.web.bind.annotation.*;

import plugin.orng.notification.*;
import plugin.orng.notification.dto.*;

@RestController
@RequiredArgsConstructor
public class DemoController {

    private final NotificationProducer notificationProducer;

    @GetMapping("/send/schedule/{employeeId}")
    public void senf(@PathVariable Long employeeId) {
        notificationProducer.notifyEmployeeScheduleUpdated(
            EmployeeNotificationDto.builder()
                .employeeId(employeeId)
                .build()
        );
    }

    @GetMapping("/send/region/{regionId}")
    public void send(@PathVariable Long regionId) {
        notificationProducer.notifyRegionApplicationCreated(
            RegionApplicationNotificationDto.builder()
                .regionId(regionId)
                .build()
        );
    }

}
