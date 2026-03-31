import http from '@/api/http'

export const authApi = {
  login: (payload: Record<string, unknown>) => http.post('/api/auth/login', payload),
  register: (payload: Record<string, unknown>) => http.post('/api/auth/register', payload),
}

export const publicApi = {
  health: () => http.get('/api/public/health'),
  announcements: () => http.get('/api/public/announcements'),
}

export const adminApi = {
  dashboard: () => http.get('/api/admin/dashboard'),
  users: (params: Record<string, unknown>) => http.get('/api/admin/users', { params }),
  saveUser: (payload: Record<string, unknown>) => http.post('/api/admin/users', payload),
  deleteUser: (id: number) => http.delete(`/api/admin/users/${id}`),
  memberships: () => http.get('/api/admin/memberships'),
  membershipPlans: () => http.get('/api/admin/memberships/plans'),
  saveMembershipPlan: (payload: Record<string, unknown>) => http.post('/api/admin/memberships/plans', payload),
  membershipRequests: () => http.get('/api/admin/memberships/requests'),
  openMembership: (payload: Record<string, unknown>) => http.post('/api/admin/memberships/open', payload),
  renewMembership: (payload: Record<string, unknown>) => http.post('/api/admin/memberships/renew', payload),
  approveMembershipRequest: (id: number, payload?: Record<string, unknown>) => http.post(`/api/admin/memberships/requests/${id}/approve`, payload || {}),
  rejectMembershipRequest: (id: number, payload?: Record<string, unknown>) => http.post(`/api/admin/memberships/requests/${id}/reject`, payload || {}),
  coaches: () => http.get('/api/admin/coaches'),
  saveCoach: (payload: Record<string, unknown>) => http.post('/api/admin/coaches', payload),
  deleteCoach: (id: number) => http.delete(`/api/admin/coaches/${id}`),
  courses: () => http.get('/api/admin/courses'),
  pendingCourses: () => http.get('/api/admin/courses/pending'),
  saveCourse: (payload: Record<string, unknown>) => http.post('/api/admin/courses', payload),
  deleteCourse: (id: number) => http.delete(`/api/admin/courses/${id}`),
  approveCourse: (id: number, payload?: Record<string, unknown>) => http.post(`/api/admin/courses/${id}/approve`, payload || {}),
  rejectCourse: (id: number, payload?: Record<string, unknown>) => http.post(`/api/admin/courses/${id}/reject`, payload || {}),
  announcements: (params?: Record<string, unknown>) => http.get('/api/admin/announcements', { params }),
  saveAnnouncement: (payload: Record<string, unknown>) => http.post('/api/admin/announcements', payload),
  deleteAnnouncement: (id: number) => http.delete(`/api/admin/announcements/${id}`),
}

export const coachApi = {
  dashboard: () => http.get('/api/coach/dashboard'),
  courses: () => http.get('/api/coach/courses'),
  saveCourse: (payload: Record<string, unknown>) => http.post('/api/coach/courses', payload),
  courseMembers: (courseId: number) => http.get(`/api/coach/courses/${courseId}/members`),
}

export const userApi = {
  courses: () => http.get('/api/user/courses'),
  bookCourse: (courseId: number) => http.post('/api/user/courses/book', { courseId }),
  cancelCourse: (courseId: number) => http.post('/api/user/courses/cancel', { courseId }),
  myBookings: () => http.get('/api/user/courses/my'),
  announcements: () => http.get('/api/user/announcements'),
  profile: () => http.get('/api/user/profile'),
  myMembershipRequests: () => http.get('/api/user/membership-requests/my'),
  membershipPlans: () => http.get('/api/user/membership-requests/plans'),
  createMembershipRequest: (payload: Record<string, unknown>) => http.post('/api/user/membership-requests', payload),
  updateProfile: (payload: Record<string, unknown>) => http.put('/api/user/profile', payload),
  updatePassword: (payload: Record<string, unknown>) => http.put('/api/user/profile/password', payload),
}
