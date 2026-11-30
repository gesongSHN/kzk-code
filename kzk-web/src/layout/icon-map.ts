/**
 * 文件作用：菜单图标白名单。
 * 数据库只保存图标名称，前端从白名单中解析组件，避免动态执行任意组件路径。
 */
import {
  House, Setting, User, UserFilled, Avatar, Key, Menu as MenuIcon,
  Lock, Document, List, Operation, Tickets, DataLine, Folder,
  Monitor, Grid, Management, Clock, Bell, Collection
} from '@element-plus/icons-vue'

export const menuIconMap: Record<string, any> = {
  House, Setting, User, UserFilled, Avatar, Key, Menu: MenuIcon,
  Lock, Document, List, Operation, Tickets, DataLine, Folder,
  Monitor, Grid, Management, Clock, Bell, Collection
}

export function resolveMenuIcon(name?: string) {
  return name ? menuIconMap[name] || Folder : Folder
}
