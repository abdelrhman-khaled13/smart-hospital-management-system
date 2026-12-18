
package service.dto;

import java.time.LocalDate;


public record DailyCount(LocalDate date, int appointments, int completed) {
}
