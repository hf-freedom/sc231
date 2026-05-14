<template>
  <div class="my-courses">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>我的选课</span>
              <el-select v-model="currentStudentId" placeholder="选择学生" style="width: 200px">
                <el-option
                  v-for="student in students"
                  :key="student.id"
                  :label="student.name + '(' + student.id + ')'"
                  :value="student.id"
                />
              </el-select>
            </div>
          </template>
          
          <h3>已选课程</h3>
          <el-table :data="enrolledCourses" stripe empty-text="暂无已选课程">
            <el-table-column prop="id" label="课程编号" width="100" />
            <el-table-column prop="name" label="课程名称" width="150" />
            <el-table-column prop="teacher" label="教师" width="100" />
            <el-table-column prop="credits" label="学分" width="80" />
            <el-table-column label="上课时间" width="180">
              <template #default="{ row }">
                {{ row.dayOfWeek }} 第{{ row.startPeriod }}-{{ row.endPeriod }}节
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.locked ? 'warning' : 'success'" size="small">
                  {{ row.locked ? '已锁定' : '正常' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="140">
              <template #default="{ row }">
                <el-button
                  size="small"
                  :type="row.locked ? 'info' : 'danger'"
                  @click="dropCourse(row)"
                  :disabled="row.locked"
                >
                  {{ row.locked ? '已锁定' : '退课' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-divider />
          
          <h3>候补队列</h3>
          <el-table :data="waitingCourses" stripe empty-text="暂无候补课程">
            <el-table-column prop="id" label="课程编号" width="100" />
            <el-table-column prop="name" label="课程名称" width="150" />
            <el-table-column prop="teacher" label="教师" width="100" />
            <el-table-column prop="credits" label="学分" width="80" />
            <el-table-column label="当前报名" width="120">
              <template #default="{ row }">
                {{ row.enrolledCount }}/{{ row.capacity }}人
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.locked ? 'warning' : 'success'" size="small">
                  {{ row.locked ? '已锁定' : '候补中' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="140">
              <template #default="{ row }">
                <el-button
                  size="small"
                  :type="row.locked ? 'info' : ''"
                  @click="removeFromWaiting(row)"
                  :disabled="row.locked"
                >
                  {{ row.locked ? '已锁定' : '取消候补' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="showSupplementDialog" title="候补补位结果" width="500px">
      <div v-if="supplementResults.length > 0">
        <el-alert title="退课成功，候补队列已处理" type="success" :closable="false" style="margin-bottom: 15px" />
        <el-table :data="supplementResults" stripe>
          <el-table-column prop="studentId" label="学号" width="100" />
          <el-table-column prop="studentName" label="姓名" width="120" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'SUCCESS' ? 'success' : 'warning'" size="small">
                {{ row.status === 'SUCCESS' ? '补位成功' : '已跳过' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="reason" label="说明" />
        </el-table>
      </div>
      <div v-else>
        <el-alert title="退课成功，暂无候补学生需要补位" type="info" :closable="false" />
      </div>
      <template #footer>
        <el-button type="primary" @click="showSupplementDialog = false">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import api from '../api'
import { ElMessage } from 'element-plus'

export default {
  name: 'MyCourses',
  data() {
    return {
      courses: [],
      students: [],
      currentStudentId: null,
      showSupplementDialog: false,
      supplementResults: []
    }
  },
  computed: {
    currentStudent() {
      return this.students.find(s => s.id === this.currentStudentId)
    },
    enrolledCourses() {
      if (!this.currentStudent) return []
      return this.currentStudent.enrolledCourses.map(id => this.courses.find(c => c.id === id)).filter(Boolean)
    },
    waitingCourses() {
      if (!this.currentStudent) return []
      return this.currentStudent.waitingCourses.map(id => this.courses.find(c => c.id === id)).filter(Boolean)
    }
  },
  mounted() {
    this.loadCourses()
    this.loadStudents()
  },
  methods: {
    async loadCourses() {
      const res = await api.getCourses()
      this.courses = res.data
    },
    async loadStudents() {
      const res = await api.getStudents()
      this.students = res.data
      if (this.students.length > 0 && !this.currentStudentId) {
        this.currentStudentId = this.students[0].id
      }
    },
    async dropCourse(course) {
      const res = await api.dropCourse(this.currentStudentId, course.id)
      if (res.data.success) {
        this.supplementResults = res.data.supplementResults || []
        this.showSupplementDialog = true
        this.loadCourses()
        this.loadStudents()
      } else {
        ElMessage.error(res.data.message)
      }
    },
    async removeFromWaiting(course) {
      const res = await api.removeFromWaiting(this.currentStudentId, course.id)
      if (res.data.success) {
        ElMessage.success('已取消候补')
        this.loadCourses()
        this.loadStudents()
      } else {
        ElMessage.error(res.data.message)
      }
    }
  }
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
h3 {
  margin: 10px 0;
  color: #409EFF;
}
</style>
