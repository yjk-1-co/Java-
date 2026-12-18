/** 节假日日历记录 */
export interface HolidayCalendar {
  id: number
  holidayDate: string
  name: string
  status: number
  createTime?: string
}

/** 节假日查询参数 */
export interface HolidayQuery {
  pageNum: number
  pageSize: number
  year?: number
  name?: string
}

/** 节假日保存参数 */
export interface HolidayDTO {
  holidayDate: string
  name?: string
  status?: number
}
