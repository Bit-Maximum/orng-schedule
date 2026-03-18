package plugin.orng.schedule.exception;

import lombok.experimental.*;
import org.springframework.http.*;

import plugin.orng.errors.*;

@UtilityClass
public final class ScheduleExceptionFabric {

    public static OrngException badRequest(String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        pd.setTitle("Bad request");
        return new OrngException(HttpStatus.BAD_REQUEST, pd);
    }

    public static OrngException forbidden(String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, detail);
        pd.setTitle("Forbidden");
        return new OrngException(HttpStatus.FORBIDDEN, pd);
    }

    public static OrngException employeeNotFound(Long employeeId) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
            HttpStatus.NOT_FOUND,
            "Сотрудник с ID " + employeeId + " не найден."
        );
        pd.setTitle("Not found");
        return new OrngException(HttpStatus.NOT_FOUND, pd);
    }

    public static OrngException shiftNotFound(Long shiftId) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
            HttpStatus.NOT_FOUND,
            "Смена с ID " + shiftId + " не найдена."
        );
        pd.setTitle("Not found");
        return new OrngException(HttpStatus.NOT_FOUND, pd);
    }

    public static OrngException absenceNotFound(Long absenceId) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
            HttpStatus.NOT_FOUND,
            "Отсутствие с ID " + absenceId + " не найдена."
        );
        pd.setTitle("Not found");
        return new OrngException(HttpStatus.NOT_FOUND, pd);
    }

    public static OrngException conflict(String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, detail);
        pd.setTitle("Conflict");
        return new OrngException(HttpStatus.CONFLICT, pd);
    }

    public static OrngException shiftGone(Long shiftId) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
            HttpStatus.GONE,
            "Смена с ID " + shiftId + " уже удалена."
        );
        pd.setTitle("Gone");
        return new OrngException(HttpStatus.GONE, pd);
    }

    public static OrngException absenceGone(Long absenceId) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
            HttpStatus.GONE,
            "Отсутствие с ID " + absenceId + " уже удалена."
        );
        pd.setTitle("Gone");
        return new OrngException(HttpStatus.GONE, pd);
    }

    public static OrngException upstreamService(String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, detail);
        pd.setTitle("Upstream Service Error");
        return new OrngException(HttpStatus.BAD_GATEWAY, pd);
    }

}
