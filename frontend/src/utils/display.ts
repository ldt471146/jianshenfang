export function getMembershipStatusLabel(status?: string | null) {
  if (status === 'ACTIVE') return '有效会员'
  if (status === 'EXPIRED') return '已过期'
  if (status === 'NONE' || !status) return '未开通'
  return status
}

export function getMembershipTypeLabel(type?: string | null) {
  if (type === 'WEEK') return '周卡'
  if (type === 'MONTH') return '月卡'
  if (type === 'QUARTER') return '季卡'
  if (type === 'YEAR') return '年卡'
  if (!type) return '普通用户'
  return type
}

export function getBookingStatusLabel(status?: string | null) {
  if (status === 'BOOKED') return '已预约'
  if (status === 'CANCELLED') return '已取消'
  return status || '--'
}

export function getApprovalStatusLabel(status?: string | null) {
  if (status === 'APPROVED') return '已通过'
  if (status === 'REJECTED') return '已驳回'
  if (status === 'PENDING') return '待审批'
  return status || '--'
}

export function getCourseChargeTypeLabel(type?: string | null) {
  if (type === 'FREE') return '免费课程'
  if (type === 'PAID') return '付费课程'
  return type || '--'
}
