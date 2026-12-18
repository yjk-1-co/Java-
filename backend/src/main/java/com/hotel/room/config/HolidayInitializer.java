package com.hotel.room.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotel.room.entity.HolidayCalendar;
import com.hotel.room.mapper.HolidayCalendarMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 节假日自动补齐：启动时把公历固定节日（元旦、国庆）补进日历，缺哪年补哪年。
 * 价格不落库修改，结算时按日期实时匹配，因此节假日自动生效、过后自动恢复平日价。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HolidayInitializer implements ApplicationRunner {

    private final HolidayCalendarMapper holidayCalendarMapper;

    @Override
    public void run(ApplicationArguments args) {
        try {
            int currentYear = LocalDate.now().getYear();
            for (int i = 0; i < 3; i++) {
                int year = currentYear + i;
                ensure(LocalDate.of(year, 1, 1), "元旦");
                for (int day = 1; day <= 3; day++) {
                    ensure(LocalDate.of(year, 10, day), "国庆节");
                }
            }
        } catch (Exception e) {
            log.warn("节假日自动补齐跳过（请确认已执行 07_holiday_price.sql）: {}", e.getMessage());
        }
    }

    private void ensure(LocalDate date, String name) {
        Long count = holidayCalendarMapper.selectCount(
                new LambdaQueryWrapper<HolidayCalendar>().eq(HolidayCalendar::getHolidayDate, date));
        if (count == null || count == 0) {
            HolidayCalendar calendar = new HolidayCalendar();
            calendar.setHolidayDate(date);
            calendar.setName(name);
            calendar.setStatus(1);
            holidayCalendarMapper.insert(calendar);
        }
    }
}
