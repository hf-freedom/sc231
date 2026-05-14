import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 5000
})

export default {
  getCourses() {
    return api.get('/courses')
  },
  createCourse(course) {
    return api.post('/courses', course)
  },
  lockCourse(id) {
    return api.post(`/courses/${id}/lock`)
  },
  unlockCourse(id) {
    return api.post(`/courses/${id}/unlock`)
  },
  getStatistics() {
    return api.get('/courses/statistics')
  },
  getStudents() {
    return api.get('/students')
  },
  createStudent(student) {
    return api.post('/students', student)
  },
  selectCourse(studentId, courseId) {
    return api.post(`/students/${studentId}/select/${courseId}`)
  },
  dropCourse(studentId, courseId) {
    return api.post(`/students/${studentId}/drop/${courseId}`)
  },
  removeFromWaiting(studentId, courseId) {
    return api.post(`/students/${studentId}/remove-waiting/${courseId}`)
  },
  getRecords() {
    return api.get('/students/records')
  }
}
