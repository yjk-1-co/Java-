<template>
  <PageContainer title="节假日日历">
    <template #extra>
      <el-button type="primary" :icon="Plus" @click="openForm()">新增日期</el-button>
    </template>

    <el-alert
      type="info"
      :closable="false"
      show-icon
      title="节假日按日期自动套用：落在日历中的夜晚按房型“节假日价”结算，其余夜晚按平日价；改价只影响之后入住的订单。"
      style="margin-bottom: 12px"
    />

    <SearchForm :model="query" @search="load" @reset="onReset">
      <el-form-item label="年份">
        <el-select v-model="query.year" placeholder="全部" style="width: 140px">
          <el-option v-for="y in yearOptions" :key="y" :value="y" :label="`${y} 年`" />
        </el-select>
      </el-form-item>
      <el-form-item label="名称">
        <el-input v-model="query.name" placeholder="如：元旦" clearable style="width: 160px" />
      </el-form-item>
    </SearchForm>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="holidayDate" label="日期" width="140" />
      <el-table-column prop="name" label="名称" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '生效' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openForm(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      class="pager"
      background
      layout="total, sizes, prev, pager, next"
      :total="total"
      v-model:current-page="query.pageNum"
      v-model:page-size="query.pageSize"
      :page-sizes="[10, 20, 50]"
      @change="load"
    />

    <el-dialog v-model="formVisible" :title="editingRow ? '编辑节假日' : '新增节假日'" width="480px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="日期" prop="holidayDate">
          <el-date-picker v-model="form.holidayDate" type="date" value-format="YYYY-MM-DD" placeholder="选择节假日当天" style="width: 100%" />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="如：元旦 / 春节 / 国庆节" maxlength="30" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="生效" inactive-text="停用" />
        </el-form-item>
        <el-form-item label="提示">
          <span class="muted">连续假期请逐天新增，每一晚单独生效</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </PageContainer>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import PageContainer from '@/components/PageContainer.vue'
import SearchForm from '@/components/SearchForm.vue'
import { createHoliday, deleteHoliday, pageHolidays, updateHoliday } from '@/api/holiday'
import type { HolidayCalendar, HolidayDTO, HolidayQuery } from '@/types/holiday'

/** 节假日日历页：哪一天套用节假日价 */
const thisYear = new Date().getFullYear()
const yearOptions = [thisYear - 1, thisYear, thisYear + 1, thisYear + 2]

const loading = ref(false)
const list = ref<HolidayCalendar[]>([])
const total = ref(0)
const query = reactive<HolidayQuery>({ pageNum: 1, pageSize: 10, year: thisYear })

const formVisible = ref(false)
const submitting = ref(false)
const editingRow = ref<HolidayCalendar | null>(null)
const formRef = ref<FormInstance>()
const form = reactive<HolidayDTO>({ holidayDate: '', name: '', status: 1 })

const rules: FormRules = {
  holidayDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const res = await pageHolidays({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      year: query.year,
      name: query.name
    })
    list.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function onReset() {
  query.year = thisYear
  query.name = undefined
  query.pageNum = 1
  load()
}

function openForm(row?: HolidayCalendar) {
  editingRow.value = row || null
  form.holidayDate = row?.holidayDate || ''
  form.name = row?.name || ''
  form.status = row?.status ?? 1
  formVisible.value = true
}

async function submit() {
  await formRef.value?.validate()
  submitting.value = true
  try {
    if (editingRow.value) {
      await updateHoliday(editingRow.value.id, { ...form })
      ElMessage.success('修改成功')
    } else {
      await createHoliday({ ...form })
      ElMessage.success('新增成功')
    }
    formVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row: HolidayCalendar) {
  await ElMessageBox.confirm(`确定删除「${row.holidayDate} ${row.name}」吗？`, '提示', { type: 'warning' })
  await deleteHoliday(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>

<style scoped>
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
.muted {
  color: #909399;
  font-size: 12px;
}
</style>
