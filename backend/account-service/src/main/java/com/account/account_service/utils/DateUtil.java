package com.account.account_service.utils;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Date;

public class DateUtil {
    public static Date convertToTimeZone(ZoneId zoneId, Date date) {
        if (date == null) return null;
        return Date.from(date.toInstant()
                           .atZone(zoneId)
                           .toInstant());
    }

    public static Date getCurrentByTimeZone(ZoneId zoneId) {
        return Date.from(ZonedDateTime.now(zoneId).toInstant());
    }
}