<template>
  <div class="course-list">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>课程列表</span>
              <el-button type="primary" @click="showCreateDialog = true">发布课程</el-button>
            </div>
          </template>
          <el-table :data="courses" stripe>
            <el-table-column prop="id" label="课程编号" width="100" />
            <el-table-column prop="name" label="课程名称" width="150" />
            <el-table-column prop="teacher" label="教师" width="100" />
            <el-table-column prop="classroom" label="教室" width="100" />
            <el-table-column prop="credits" label="学分" width="80" />
            <el-table-column label="上课时间" width="180">
              <template #default="{ row }">
                {{ row.dayOfWeek }} 第{{ row.startPeriod }}-{{ row.endPeriod }}节
              </template>
            </el-table-column>
            <el-table-column label="报名情况" width="200">
              <template #default="{ row }">
                <div>已选: {{ row.enrolledCount }}/{{ row.capacity }}人</div>
                <el-progress :percentage="(row.enrolledCount / row.capacity) * 100" :show-text="false" />
                <div v-if="row.waitingCount > 0" style="font-size: 12px; color: #e6a23c; margin-top: 4px">
                  候补: {{ row.waitingCount }}人
                </div>
                <div v-if="currentStudent && currentStudent.waitingCourses.includes(row.id)" style="font-size: 12px; color: #67c23a; margin-top: 4px">
                  我的候补排名: {{ getWaitingPosition(row) }}
                </div>
                <div v-if="row.gradePriority?.length > 0 || row.majorPriority?.length > 0" style="font-size: 12px; color: #f56c6c; margin-top: 4px">
                  ⭐ 已设置优先级规则
                </div>
              </template>
            </el-table-column>
            <el-table-column label="选课状态" width="120">
              <template #default="{ row }">
                <el-tag v-if="currentStudent && currentStudent.enrolledCourses.includes(row.id)" type="success" size="small">
                  已选
                </el-tag>
                <el-tag v-else-if="currentStudent && currentStudent.waitingCourses.includes(row.id)" type="warning" size="small">
                  候补中
                </el-tag>
                <el-tag v-else-if="row.locked" type="info" size="small">
                  已锁定
                </el-tag>
                <el-tag v-else-if="row.enrolledCount >= row.capacity" type="warning" size="small">
                  已满员
                </el-tag>
                <el-tag v-else type="success" size="small">
                  可选
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="300">
              <template #default="{ row }">
                <el-button
                  size="small"
                  :type="row.locked ? 'info' : 'primary'"
                  @click="selectCourse(row)"
                  :disabled="row.locked"
                >
                  {{ row.locked ? '已锁定' : '选课' }}
                </el-button>
                <el-button size="small" @click="toggleLock(row)">
                  {{ row.locked ? '解锁' : '锁定' }}
                </el-button>
                <el-button size="small" type="warning" @click="openPriorityDialog(row)">
                  优先级
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>选择学生</span>
          </template>
          <el-select v-model="currentStudentId" placeholder="请选择学生" style="width: 100%">
            <el-option
              v-for="student in students"
              :key="student.id"
              :label="student.name + '(' + student.id + ')'"
              :value="student.id"
            />
          </el-select>
          <el-divider />
          <div v-if="currentStudent">
            <p><strong>姓名：</strong>{{ currentStudent.name }}</p>
            <p><strong>专业：</strong>{{ currentStudent.major }}</p>
            <p><strong>年级：</strong>{{ currentStudent.grade }}</p>
            <p><strong>学分上限：</strong>{{ currentStudent.maxCredits }}</p>
            <p><strong>已选学分：</strong>{{ getEnrolledCredits() }}</p>
          </div>
          <el-divider />
          <el-button type="success" @click="showStudentDialog = true" style="width: 100%">
            添加学生
          </el-button>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="showCreateDialog" title="发布课程" width="550" @close="resetCourseForm">
      <el-form :model="newCourse" :rules="courseRules" ref="courseFormRef" label-width="100px">
        <el-form-item label="课程名称" prop="name">
          <el-input v-model="newCourse.name" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="教师" prop="teacher">
          <el-input v-model="newCourse.teacher" placeholder="请输入教师姓名" />
        </el-form-item>
        <el-form-item label="教室" prop="classroom">
          <el-input v-model="newCourse.classroom" placeholder="请输入教室" />
        </el-form-item>
        <el-form-item label="容量" prop="capacity">
          <el-input-number v-model="newCourse.capacity" :min="1" :max="200" />
        </el-form-item>
        <el-form-item label="学分" prop="credits">
          <el-input-number v-model="newCourse.credits" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="上课时间" prop="dayOfWeek">
          <el-col :span="10">
            <el-select v-model="newCourse.dayOfWeek" placeholder="选择星期" style="width: 100%">
              <el-option label="周一" value="周一" />
              <el-option label="周二" value="周二" />
              <el-option label="周三" value="周三" />
              <el-option label="周四" value="周四" />
              <el-option label="周五" value="周五" />
            </el-select>
          </el-col>
          <el-col :span="7" style="padding: 0 10px">
            <el-input-number v-model="newCourse.startPeriod" :min="1" :max="12" placeholder="开始节次" style="width: 100%" />
          </el-col>
          <el-col :span="7">
            <el-input-number v-model="newCourse.endPeriod" :min="1" :max="12" placeholder="结束节次" style="width: 100%" />
          </el-col>
        </el-form-item>
        <el-divider content-position="left">优先级设置（可选）</el-divider>
        <el-form-item label="年级优先级">
          <el-select
            v-model="newCourse.gradePriority"
            multiple
            placeholder="选择优先年级（按顺序排列）"
            style="width: 100%"
          >
            <el-option label="2021级" :value="2021" />
            <el-option label="2022级" :value="2022" />
            <el-option label="2023级" :value="2023" />
            <el-option label="2024级" :value="2024" />
          </el-select>
          <div style="font-size: 12px; color: #909399; margin-top: 5px">
            提示：拖动选项可调整优先级顺序，排在前面的年级候补时优先
          </div>
        </el-form-item>
        <el-form-item label="专业优先级">
          <el-select
            v-model="newCourse.majorPriority"
            multiple
            placeholder="选择优先专业（按顺序排列）"
            style="width: 100%"
          >
            <el-option label="计算机科学" value="计算机科学" />
            <el-option label="软件工程" value="软件工程" />
            <el-option label="电子工程" value="电子工程" />
            <el-option label="机械工程" value="机械工程" />
            <el-option label="数学" value="数学" />
            <el-option label="物理" value="物理" />
          </el-select>
          <div style="font-size: 12px; color: #909399; margin-top: 5px">
            提示：拖动选项可调整优先级顺序，排在前面的专业候补时优先
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="createCourse">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showPriorityDialog" title="设置课程优先级" width="500">
      <el-form :model="editingCourse" label-width="100px">
        <el-form-item label="课程名称">
          <span>{{ editingCourse.name }}</span>
        </el-form-item>
        <el-form-item label="年级优先级">
          <el-select
            v-model="editingCourse.gradePriority"
            multiple
            placeholder="选择优先年级（按顺序排列）"
            style="width: 100%"
          >
            <el-option label="2021级" :value="2021" />
            <el-option label="2022级" :value="2022" />
            <el-option label="2023级" :value="2023" />
            <el-option label="2024级" :value="2024" />
          </el-select>
          <div style="font-size: 12px; color: #909399; margin-top: 5px">
            提示：拖动选项可调整优先级顺序，排在前面的年级候补时优先
          </div>
        </el-form-item>
        <el-form-item label="专业优先级">
          <el-select
            v-model="editingCourse.majorPriority"
            multiple
            placeholder="选择优先专业（按顺序排列）"
            style="width: 100%"
          >
            <el-option label="计算机科学" value="计算机科学" />
            <el-option label="软件工程" value="软件工程" />
            <el-option label="电子工程" value="电子工程" />
            <el-option label="机械工程" value="机械工程" />
            <el-option label="数学" value="数学" />
            <el-option label="物理" value="物理" />
          </el-select>
          <div style="font-size: 12px; color: #909399; margin-top: 5px">
            提示：拖动选项可调整优先级顺序，排在前面的专业候补时优先
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPriorityDialog = false">取消</el-button>
        <el-button type="primary" @click="savePriority">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showStudentDialog" title="添加学生" width="400">
      <el-form :model="newStudent" label-width="80px">
        <el-form-item label="姓名">
          <el-input v-model="newStudent.name" />
        </el-form-item>
        <el-form-item label="专业">
          <el-input v-model="newStudent.major" />
        </el-form-item>
        <el-form-item label="年级">
          <el-input-number v-model="newStudent.grade" :min="2000" :max="2100" />
        </el-form-item>
        <el-form-item label="学分上限">
          <el-input-number v-model="newStudent.maxCredits" :min="10" :max="50" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showStudentDialog = false">取消</el-button>
        <el-button type="primary" @click="createStudent">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import api from '../api'
import { ElMessage } from 'element-plus'

export default {
  name: 'CourseList',
  data() {
    const validateTimeRange = (rule, value, callback) => {
      if (this.newCourse.startPeriod > this.newCourse.endPeriod) {
        callback(new Error('结束节次必须大于等于开始节次'))
      } else {
        callback()
      }
    }
    return {
      courses: [],
      students: [],
      currentStudentId: null,
      showCreateDialog: false,
      showStudentDialog: false,
      showPriorityDialog: false,
      courseFormRef: null,
      editingCourse: {
        id: '',
        name: '',
        gradePriority: [],
        majorPriority: []
      },
      courseRules: {
        name: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
        teacher: [{ required: true, message: '请输入教师姓名', trigger: 'blur' }],
        classroom: [{ required: true, message: '请输入教室', trigger: 'blur' }],
        dayOfWeek: [{ required: true, message: '请选择星期', trigger: 'change' }]
      },
      newCourse: {
        name: '',
        teacher: '',
        classroom: '',
        capacity: 30,
        credits: 3,
        dayOfWeek: '周一',
        startPeriod: 1,
        endPeriod: 2,
        gradePriority: [],
        majorPriority: []
      },
      newStudent: {
        name: '',
        major: '',
        grade: 2024,
        maxCredits: 25
      }
    }
  },
  computed: {
    currentStudent() {
      return this.students.find(s => s.id === this.currentStudentId)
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
    getEnrolledCredits() {
      if (!this.currentStudent) return 0
      return this.currentStudent.enrolledCourses.reduce((sum, cid) => {
        const course = this.courses.find(c => c.id === cid)
        return sum + (course ? course.credits : 0)
      }, 0)
    },
    async createCourse() {
      if (!this.courseFormRef) return
      try {
        await this.courseFormRef.validate()
        if (this.newCourse.startPeriod > this.newCourse.endPeriod) {
          ElMessage.error('结束节次必须大于等于开始节次')
          return
        }
        await api.createCourse(this.newCourse)
        ElMessage.success('课程发布成功')
        this.showCreateDialog = false
        this.loadCourses()
        this.resetCourseForm()
      } catch (e) {
        if (e !== false) {
          const errorMsg = e.response?.data?.message || e.message || '创建失败'
          ElMessage.error(errorMsg)
        }
      }
    },
    resetCourseForm() {
      this.newCourse = {
        name: '',
        teacher: '',
        classroom: '',
        capacity: 30,
        credits: 3,
        dayOfWeek: '周一',
        startPeriod: 1,
        endPeriod: 2,
        gradePriority: [],
        majorPriority: []
      }
      if (this.courseFormRef) {
        this.courseFormRef.resetFields()
      }
    },
    async createStudent() {
      await api.createStudent(this.newStudent)
      ElMessage.success('学生添加成功')
      this.showStudentDialog = false
      this.loadStudents()
      this.newStudent = {
        name: '',
        major: '',
        grade: 2024,
        maxCredits: 25
      }
    },
    getWaitingPosition(course) {
      if (!this.currentStudent || !course.waitingList) return '-'
      const index = course.waitingList.indexOf(this.currentStudentId)
      return index >= 0 ? index + 1 : '-'
    },
    openPriorityDialog(course) {
      this.editingCourse = {
        id: course.id,
        name: course.name,
        gradePriority: [...(course.gradePriority || [])],
        majorPriority: [...(course.majorPriority || [])]
      }
      this.showPriorityDialog = true
    },
    savePriority() {
      const course = this.courses.find(c => c.id === this.editingCourse.id)
      if (course) {
        course.gradePriority = [...this.editingCourse.gradePriority]
        course.majorPriority = [...this.editingCourse.majorPriority]
      }
      this.showPriorityDialog = false
      ElMessage.success('优先级设置已保存')
    },
    async selectCourse(course) {
      if (!this.currentStudentId) {
        ElMessage.warning('请先选择学生')
        return
      }
      const res = await api.selectCourse(this.currentStudentId, course.id)
      if (res.data.success) {
        ElMessage.success(res.data.message)
        this.loadCourses()
        this.loadStudents()
      } else {
        ElMessage.error(res.data.message)
      }
    },
    async toggleLock(course) {
      if (course.locked) {
        await api.unlockCourse(course.id)
        ElMessage.success('课程已解锁')
      } else {
        await api.lockCourse(course.id)
        ElMessage.success('课程已锁定')
      }
      this.loadCourses()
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
</style>
