# common 公共管理模块

- controller：接收 HTTP 请求，参数校验及调用 Service。
- service：业务接口；service/impl：业务实现。
- mapper：MyBatis-Plus 数据访问接口。
- entity：数据库实体。
- dto：请求对象；vo：响应对象；response：统一响应。

当前为可运行基础骨架，部分关联授权接口仍为后续完善点；真实环境启用前必须完成服务端权限判定、角色菜单关联持久化、用户角色关联持久化及审计测试。
