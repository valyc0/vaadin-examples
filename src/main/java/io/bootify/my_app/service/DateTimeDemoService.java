package io.bootify.my_app.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class DateTimeDemoService {

    private static final Logger LOG = LoggerFactory.getLogger(DateTimeDemoService.class);

    /** Riceve il valore di un DateTimePicker (null se manca data O ora). */
    public String receiveDateTime(LocalDateTime value) {
        LOG.info("[SERVICE] DateTimePicker -> {}", value);
        return "DateTimePicker -> " + value;
    }

    /** Riceve data + ora opzionale: se l'ora manca usa 00:00. */
    public String receiveDateAndOptionalTime(LocalDate date, LocalTime time) {
        LocalDateTime result = date == null ? null
                : (time == null ? date.atStartOfDay() : date.atTime(time));
        LOG.info("[SERVICE] DatePicker={} TimePicker={} -> LocalDateTime={}", date, time, result);
        return "date=" + date + ", time=" + time + " -> " + result;
    }
}
