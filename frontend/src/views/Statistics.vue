<template>
  <div class="statistics">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>课程统计信息</span>
          </template>
          <el-table :data="statistics" stripe>
            <el-table-column prop="courseId" label="课程编号" width="100" />
            <el-table-column prop="courseName" label="课程名称" width="150" />
            <el-table-column prop="enrolledCount" label="报名人数" width="100" />
            <el-table-column prop="waitingCount" label="候补人数" width="100" />
            <el-table-column prop="dropCount" label="退课人数" width="100" />
            <el-table-column label="年级分布" min-width="200">
              <template #default="{ row }">
                <el-tag v-for="(count, grade) in row.gradeDistribution" :key="grade" style="margin: 2px">
                  {{ grade}}级: {{ count }}人
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="专业分布" min-width="200">
              <template #default="{ row }">
                <el-tag v-for="(count, major) in row.majorDistribution" :key="major" style="margin: 2px" type="success">
                  {{ major }}: {{ count }}人
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'Statistics',
  data() {
    return {
      statistics: []
    }
  },
  mounted() {
    this.loadStatistics()
  },
  methods: {
    async loadStatistics() {
      const res = await api.getStatistics()
      this.statistics = res.data
    }
  }
}
</script>

<style scoped>
</style>
