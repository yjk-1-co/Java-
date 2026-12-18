package com.hotel.room.controller;

import com.hotel.room.common.PageResult;
import com.hotel.room.common.Result;
import com.hotel.room.entity.HolidayCalendar;
import com.hotel.room.service.HolidayCalendarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 节假日日历接口：维护哪一天套用节假日价
 */
@Tag(name = "节假日日历")
@RestController
@RequestMapping("/api/holidays")
@RequiredArgsConstructor
public class HolidayCalendarController {

    private final HolidayCalendarService holidayCalendarService;

    @Operation(summary = "分页查询节假日（可按年份筛选）")
    @GetMapping
    public Result<PageResult<HolidayCalendar>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                                    @RequestParam(required = false) Integer year,
                                                    @RequestParam(required = false) String name) {
        return Result.ok(holidayCalendarService.page(pageNum, pageSize, year, name));
    }

    @Operation(summary = "新增节假日日期")
    @PostMapping
    public Result<HolidayCalendar> create(@RequestBody HolidayCalendar calendar) {
        return Result.ok(holidayCalendarService.create(calendar));
    }

    @Operation(summary = "修改节假日日期")
    @PutMapping("/{id}")
    public Result<HolidayCalendar> update(@PathVariable Long id, @RequestBody HolidayCalendar calendar) {
        return Result.ok(holidayCalendarService.update(id, calendar));
    }

    @Operation(summary = "删除节假日日期")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        holidayCalendarService.delete(id);
        return Result.ok();
    }
}
