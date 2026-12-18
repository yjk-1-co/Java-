package com.hotel.room.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 节假日日历实体：决定哪一天套用节假日价
 */
@Data
@TableName("holiday_calendar")
public class HolidayCalendar {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 节假日日期 */
    private LocalDate holidayDate;

    /** 节假日名称，如：元旦 */
    private String name;

    /** 状态：1-生效 0-停用 */
    private Integer status;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
