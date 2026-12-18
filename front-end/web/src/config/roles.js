/** 角色编码与现有微服务 / MVP 保持一致 */
export const ROLES = [
  { code: 'FARMER', name: '种植户', workbench: '生产工作台', icon: 'Sunny' },
  { code: 'ENTERPRISE', name: '企业', workbench: '生产工作台', icon: 'OfficeBuilding' },
  { code: 'BUYER', name: '采购商', workbench: '交易工作台', icon: 'ShoppingCart' },
  { code: 'CONSUMER', name: '消费者', workbench: '交易工作台', icon: 'ShoppingBag' },
  { code: 'EXPERT', name: '专家', workbench: '服务工作台', icon: 'Reading' },
  { code: 'REGULATOR', name: '政府监管', workbench: '治理工作台', icon: 'DataAnalysis' },
  { code: 'ADMIN', name: '管理员', workbench: '治理工作台', icon: 'Setting' },
]

/** 后端未就绪时的本地演示账号；真实接口返回数据后自动忽略此配置 */
export const DEMO_ACCOUNTS = [
  { account: 'farmer1', password: '123456', realName: '黄石英', roleCode: 'FARMER' },
  { account: 'enterprise1', password: '123456', realName: '埔芝源合作社', roleCode: 'ENTERPRISE' },
  { account: 'buyer1', password: '123456', realName: '广泓采购', roleCode: 'BUYER' },
  { account: 'consumer1', password: '123456', realName: '梁女士', roleCode: 'CONSUMER' },
  { account: 'expert1', password: '123456', realName: '陈教授', roleCode: 'EXPERT' },
  { account: 'regulator1', password: '123456', realName: '镇监管办', roleCode: 'REGULATOR' },
  { account: 'admin', password: 'admin123', realName: '系统管理员', roleCode: 'ADMIN' },
]

export function findRole(code) {
  return ROLES.find((role) => role.code === code) || null
}
