import { http } from './http'
import { DEMO_ACCOUNTS, findRole } from '../config/roles'

/**
 * 登录：优先请求网关 /api/auth/login。
 * 后端尚未实现接口时（网络不通），使用本地演示账号，
 * 使前端可独立演示；后端就绪后无需改代码即自动走真实接口。
 */
export async function login(account, password) {
  try {
    return await http.post('/auth/login', { account, password })
  } catch (err) {
    if (!err.network) throw err

    const demo = DEMO_ACCOUNTS.find(
      (item) => item.account === account.trim() && item.password === password,
    )
    if (!demo) {
      throw new Error('账号或密码错误（当前为本地演示模式）')
    }
    const role = findRole(demo.roleCode)
    return {
      token: `demo-${demo.roleCode}-${Date.now()}`,
      account: demo.account,
      realName: demo.realName,
      roleCode: demo.roleCode,
      roleName: role?.name || demo.roleCode,
      workbench: role?.workbench || '',
      source: 'demo',
    }
  }
}
