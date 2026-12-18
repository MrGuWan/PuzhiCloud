/** 角色编码与 base-service 的 sys_role 种子数据保持一致 */
export const ROLES = [
  { code: 'FARMER', name: '种植户', workbench: '生产工作台', icon: 'Sunny' },
  { code: 'ENTERPRISE', name: '企业', workbench: '生产工作台', icon: 'OfficeBuilding' },
  { code: 'BUYER', name: '采购商', workbench: '交易工作台', icon: 'ShoppingCart' },
  { code: 'CONSUMER', name: '消费者', workbench: '交易工作台', icon: 'ShoppingBag' },
  { code: 'EXPERT', name: '专家', workbench: '服务工作台', icon: 'Reading' },
  { code: 'REGULATOR', name: '政府监管', workbench: '治理工作台', icon: 'DataAnalysis' },
  { code: 'ADMIN', name: '管理员', workbench: '治理工作台', icon: 'Setting' },
]

/** 与后端 AuthService.ALLOWED_REGISTER 一致：监管/管理员不允许自助注册 */
export const REGISTER_ROLES = ['FARMER', 'ENTERPRISE', 'BUYER', 'CONSUMER', 'EXPERT']

export function findRole(code) {
  return ROLES.find((role) => role.code === code) || null
}
