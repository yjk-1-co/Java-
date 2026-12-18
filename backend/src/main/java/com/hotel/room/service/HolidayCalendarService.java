package com.hotel.room.service;

import com.hotel.room.common.PageResult;
import com.hotel.room.entity.HolidayCalendar;

import java.time.LocalDate;

/**
 * 节假日日历服务
 */
public interface HolidayCalendarService {

    PageResult<HolidayCalendar> page(Integer pageNum, Integer pageSize, Integer year, String name);

    HolidayCalendar create(HolidayCalendar calendar);

    HolidayCalendar update(Long id, HolidayCalendar calendar);

    void delete(Long id);

    /** 统计 [start, endExclusive) 区间内的节假日夜间数 */
    int countNights(LocalDate start, LocalDate endExclusive);
}
