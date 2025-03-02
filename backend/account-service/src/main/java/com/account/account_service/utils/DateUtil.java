package com.account.account_service.utils;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Date;

public class DateUtil {
    private static final ZoneId ZONE_BANGKOK = ZoneId.of("Asia/Bangkok");

    public static Date getCurrentGMT7Date() {
        return Date.from(ZonedDateTime.now(ZONE_BANGKOK).toInstant());
    }

    public static Date convertToGMT7Date(Date date) {
        if (date == null) return null;
        return Date.from(date.toInstant()
                           .atZone(ZONE_BANGKOK)
                           .toInstant());
    }
}