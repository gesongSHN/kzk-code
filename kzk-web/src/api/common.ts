import request from './request'
export const api={
  dashboard:()=>request.get('/common/dashboard'),
  users:(params:any)=>request.get('/common/users',{params}),
  roles:()=>request.get('/common/roles'),
  saveRole:(id:number|null,data:any)=>id?request.put(`/common/roles/${id}`,data):request.post('/common/roles',data),
  deleteRole:(id:number)=>request.delete(`/common/roles/${id}`),
  roleMenus:(id:number)=>request.get(`/common/roles/${id}/menus`),
  setRoleMenus:(id:number,menuIds:number[])=>request.put(`/common/roles/${id}/menus`,{menuIds}),
  menus:()=>request.get('/common/menus'),
  saveMenu:(id:number|null,data:any)=>id?request.put(`/common/menus/${id}`,data):request.post('/common/menus',data),
  deleteMenu:(id:number)=>request.delete(`/common/menus/${id}`),
  permissions:()=>request.get('/common/permissions'),
  grantUserRoles:(id:number,roleIds:number[])=>request.put(`/common/users/${id}/roles`,{roleIds})
}
