/**
 * 文件作用：定义侧边栏使用的菜单数据结构及工具函数。
 * 后端返回 sys_menu 平级记录；前端在这里转换成树，供递归菜单组件使用。
 */
export interface MenuNode {
  id: number
  parentId: number | null
  name: string
  nameJa?: string
  nameEn?: string
  type: 'DIRECTORY' | 'MENU' | 'BUTTON' | string
  path?: string
  component?: string
  permission?: string
  icon?: string
  sort?: number
  enabled?: number | boolean
  children: MenuNode[]
}

/** 将后端平级菜单转换为树形结构，兼容 parentId 为 null/0 的根节点。 */
export function buildMenuTree(rows: any[]): MenuNode[] {
  const nodes = new Map<number, MenuNode>()

  rows
    .filter(row => row.type !== 'BUTTON' && row.enabled !== 0 && row.enabled !== false)
    .forEach(row => nodes.set(Number(row.id), {
      ...row,
      id: Number(row.id),
      parentId: row.parentId == null ? 0 : Number(row.parentId),
      children: []
    }))

  const roots: MenuNode[] = []
  nodes.forEach(node => {
    const parent = node.parentId ? nodes.get(node.parentId) : undefined
    if (parent && parent.id !== node.id) parent.children.push(node)
    else roots.push(node)
  })

  const sortDeep = (items: MenuNode[]) => {
    items.sort((a, b) => (a.sort ?? 0) - (b.sort ?? 0) || a.id - b.id)
    items.forEach(item => sortDeep(item.children))
  }
  sortDeep(roots)
  return roots
}

/** 按路由路径找出菜单节点，用于自动展开父级目录。 */
export function findMenuAncestors(tree: MenuNode[], path: string): string[] {
  const result: string[] = []
  const visit = (items: MenuNode[], parents: string[]): boolean => {
    for (const item of items) {
      const key = item.type === 'DIRECTORY' ? `dir-${item.id}` : item.path || ''
      const next = [...parents, key]
      if (item.path === path) {
        result.push(...parents)
        return true
      }
      if (visit(item.children, next)) return true
    }
    return false
  }
  visit(tree, [])
  return result
}
