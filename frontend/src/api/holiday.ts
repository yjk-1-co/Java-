import request from './request'
import type { PageResult } from '@/types/common'
import type { HolidayCalendar, HolidayDTO, HolidayQuery } from '@/types/holiday'

/** 分页查询节假日日历 */
export function pageHolidays(params: HolidayQuery) {
  return request.get<any, PageResult<HolidayCalendar>>('/holidays', { params })
}

/** 新增节假日日期 */
export function createHoliday(data: HolidayDTO) {
  return request.post<any, HolidayCalendar>('/holidays', data)
}

/** 修改节假日日期 */
export function updateHoliday(id: number, data: HolidayDTO) {
  return request.put<any, HolidayCalendar>(`/holidays/${id}`, data)
}

/** 删除节假日日期 */
export function deleteHoliday(id: number) {
  return request.delete(`/holidays/${id}`)
}
