package com.hotel.room.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.room.common.BusinessException;
import com.hotel.room.common.PageResult;
import com.hotel.room.entity.HolidayCalendar;
import com.hotel.room.mapper.HolidayCalendarMapper;
import com.hotel.room.service.HolidayCalendarService;
import com.hotel.room.util.BizValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * 节假日日历服务实现
 */
@Service
@RequiredArgsConstructor
public class HolidayCalendarServiceImpl implements HolidayCalendarService {

    private final HolidayCalendarMapper holidayCalendarMapper;

    @Override
    public PageResult<HolidayCalendar> page(Integer pageNum, Integer pageSize, Integer year, String name) {
        LambdaQueryWrapper<HolidayCalendar> wrapper = new LambdaQueryWrapper<>();
        if (year != null) {
            wrapper.ge(HolidayCalendar::getHolidayDate, LocalDate.of(year, 1, 1))
                    .le(HolidayCalendar::getHolidayDate, LocalDate.of(year, 12, 31));
        }
        wrapper.like(name != null && !name.isBlank(), HolidayCalendar::getName, name);
        wrapper.orderByAsc(HolidayCalendar::getHolidayDate);
        Page<HolidayCalendar> page = holidayCalendarMapper.selectPage(
                new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : pageSize), wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public HolidayCalendar create(HolidayCalendar calendar) {
        BizValidator.notNull(calendar.getHolidayDate(), "节假日日期不能为空");
        BizValidator.requireTrue(countByDate(calendar.getHolidayDate(), null) == 0, "该日期已在节假日日历中");
        calendar.setId(null);
        calendar.setName(calendar.getName() == null || calendar.getName().isBlank() ? "节假日" : calendar.getName().trim());
        calendar.setStatus(calendar.getStatus() == null ? 1 : calendar.getStatus());
        holidayCalendarMapper.insert(calendar);
        return calendar;
    }

    @Override
    public HolidayCalendar update(Long id, HolidayCalendar calendar) {
        HolidayCalendar exist = holidayCalendarMapper.selectById(id);
        BizValidator.notNull(exist, "节假日记录不存在");
        BizValidator.notNull(calendar.getHolidayDate(), "节假日日期不能为空");
        BizValidator.requireTrue(countByDate(calendar.getHolidayDate(), id) == 0, "该日期已在节假日日历中");
        exist.setHolidayDate(calendar.getHolidayDate());
        if (calendar.getName() != null && !calendar.getName().isBlank()) {
            exist.setName(calendar.getName().trim());
        }
        if (calendar.getStatus() != null) {
            exist.setStatus(calendar.getStatus());
        }
        holidayCalendarMapper.updateById(exist);
        return exist;
    }

    @Override
    public void delete(Long id) {
        if (holidayCalendarMapper.deleteById(id) == 0) {
            throw new BusinessException("节假日记录不存在");
        }
    }

    @Override
    public int countNights(LocalDate start, LocalDate endExclusive) {
        if (start == null || endExclusive == null || !start.isBefore(endExclusive)) {
            return 0;
        }
        return holidayCalendarMapper.selectDatesBetween(start, endExclusive).size();
    }

    /** 同一日期是否已存在（excludeId 用于修改时排除自身） */
    private long countByDate(LocalDate date, Long excludeId) {
        LambdaQueryWrapper<HolidayCalendar> wrapper = new LambdaQueryWrapper<HolidayCalendar>()
                .eq(HolidayCalendar::getHolidayDate, date)
                .ne(excludeId != null, HolidayCalendar::getId, excludeId);
        Long count = holidayCalendarMapper.selectCount(wrapper);
        return count == null ? 0 : count;
    }
}
