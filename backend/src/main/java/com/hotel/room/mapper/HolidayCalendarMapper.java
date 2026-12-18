package com.hotel.room.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.room.entity.HolidayCalendar;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 节假日日历 Mapper
 */
public interface HolidayCalendarMapper extends BaseMapper<HolidayCalendar> {

    /** 查询区间内生效的节假日日期，左闭右开 */
    @Select("SELECT holiday_date FROM holiday_calendar " +
            "WHERE status = 1 AND holiday_date >= #{start} AND holiday_date < #{end} " +
            "ORDER BY holiday_date")
    List<LocalDate> selectDatesBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
