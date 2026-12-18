<template>
  <el-dialog v-model="visible" title="办理退房" width="600px" destroy-on-close>
    <el-descriptions v-if="record" v-loading="loadingPreview" :column="2" border>
      <el-descriptions-item label="旅客">{{ record.guestName }}（{{ genderMap[record.gender] }}）</el-descriptions-item>
      <el-descriptions-item label="房间/床位">{{ record.roomNo }} - {{ record.bedNo }} 号床</el-descriptions-item>
      <el-descriptions-item label="房型">{{ record.typeName }}</el-descriptions-item>
      <el-descriptions-item label="入住日期">{{ record.checkInDate }}</el-descriptions-item>
      <el-descriptions-item label="退房日期">
        <el-date-picker v-model="checkOutDate" type="date" value-format="YYYY-MM-DD"
          :disabled-date="disabledDate" />
      </el-descriptions-item>
      <el-descriptions-item label="计费夜数">
        <span class="money">{{ preview?.days ?? 0 }} 晚</span>
      </el-descriptions-item>
      <el-descriptions-item label="平日单价">
        {{ formatMoney(preview?.normalPrice ?? record.dailyPriceSnapshot) }} / 天
        <span class="muted">× {{ preview?.normalNights ?? 0 }} 晚</span>
      </el-descriptions-item>
      <el-descriptions-item label="节假日单价">
        {{ preview && preview.holidayPrice !== preview.normalPrice ? formatMoney(preview.holidayPrice) + ' / 天' : '同平日价' }}
        <span class="muted">× {{ preview?.holidayNights ?? 0 }} 晚</span>
      </el-descriptions-item>
      <el-descriptions-item label="总金额" :span="2">
        <span class="money">{{ formatMoney(preview?.totalAmount ?? 0) }}</span>
      </el-descriptions-item>
    </el-descriptions>
    <el-alert type="info" :closable="false" class="tip"
      title="结算规则：按夜计价，落在节假日日历中的夜晚按节假日价、其余按平日价；住一晚算一天，不足一天按一天" />
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="submit">确认退房并生成账单</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { checkOut, previewCheckOut } from '@/api/checkIn'
import type { CheckInRecordVO, CheckOutPreview } from '@/types/checkIn'
import { formatMoney, genderMap } from '@/utils/format'

/** 退房弹窗：展示结算明细，确认后生成账单 */
const props = defineProps<{ visible: boolean; record?: CheckInRecordVO | null }>()
const emit = defineEmits<{ (e: 'update:visible', v: boolean): void; (e: 'success'): void }>()

const visible = ref(props.visible)
watch(visible, (v) => emit('update:visible', v))

const submitting = ref(false)
const loadingPreview = ref(false)
const preview = ref<CheckOutPreview | null>(null)
const checkOutDate = ref(dayjs().format('YYYY-MM-DD'))

watch(
  () => props.visible,
  (v) => {
    visible.value = v
    if (v && props.record) {
      // 默认今天，且不早于入住日期
      const today = dayjs().format('YYYY-MM-DD')
      checkOutDate.value = dayjs(today).isBefore(dayjs(props.record.checkInDate)) ? props.record.checkInDate : today
      loadPreview()
    }
  }
)

watch(checkOutDate, () => {
  if (visible.value) loadPreview()
})

/** 金额由后端按节假日日历试算，避免前端与结算口径不一致 */
async function loadPreview() {
  if (!props.record) return
  loadingPreview.value = true
  try {
    preview.value = await previewCheckOut(props.record.recordId, checkOutDate.value)
  } finally {
    loadingPreview.value = false
  }
}

/** 日期不可选：早于入住日期、晚于今天 */
function disabledDate(d: Date) {
  if (!props.record) return false
  return dayjs(d).isBefore(dayjs(props.record.checkInDate), 'day') || dayjs(d).isAfter(dayjs(), 'day')
}

async function submit() {
  if (!props.record) return
  submitting.value = true
  try {
    const bill = await checkOut(props.record.recordId, { checkOutDate: checkOutDate.value })
    ElMessage.success(`退房成功，已生成账单 ${bill.billNo}，金额 ${formatMoney(bill.totalAmount)}`)
    emit('success')
    visible.value = false
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.money {
  font-weight: 600;
  color: #f56c6c;
}
.muted {
  margin-left: 6px;
  font-size: 12px;
  color: #909399;
}
.tip {
  margin-top: 12px;
}
</style>
