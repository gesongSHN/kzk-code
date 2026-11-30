package com.company.kzk.common.controller;

import java.util.*;
import java.util.stream.*;

import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.company.kzk.common.mapper.*;
import com.company.kzk.common.entity.*;
import com.company.kzk.common.response.ApiResult;

@RestController
@RequestMapping("/api/common")
public class CommonController {
    private final RoleMapper roles;
    private final MenuMapper menus;
    private final UserMapper users;
    private final JdbcTemplate jdbc;

    public CommonController(RoleMapper r, MenuMapper m, UserMapper u, JdbcTemplate jdbc) {
        roles = r;
        menus = m;
        users = u;
        this.jdbc = jdbc;
    }

    @GetMapping("/dashboard")
    public ApiResult<?> dashboard() {
        return ApiResult.ok(Map.of("users", users.selectCount(null), "roles", roles.selectCount(null), "menus", menus.selectCount(null)));
    }

    @GetMapping("/users")
    public ApiResult<?> users() {
        return ApiResult.ok(users.selectList(new QueryWrapper<SysUser>().orderByAsc("id")).stream().map(u -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", u.getId());
            m.put("externalUserId", u.getExternalUserId());
            m.put("displayName", u.getDisplayName());
            m.put("status", u.getStatus() == 1 ? "启用" : "停用");
            List<Long> ids = jdbc.queryForList("SELECT role_id FROM sys_user_role WHERE user_id=?", Long.class, u.getId());
            m.put("roleIds", ids);
            m.put("roleNames", ids.isEmpty() ? List.of() : jdbc.queryForList("SELECT name FROM sys_role WHERE id IN (" + String.join(",", ids.stream().map(x -> "?").toList()) + ")", String.class, ids.toArray()));
            return m;
        }).toList());
    }

    @GetMapping("/roles")
    public ApiResult<?> roles() {
        return ApiResult.ok(roles.selectList(new QueryWrapper<SysRole>().orderByAsc("id")));
    }

    @PostMapping("/roles")
    public ApiResult<?> addRole(@RequestBody SysRole r) {
        r.setBuiltIn(0);
        roles.insert(r);
        return ApiResult.ok(r);
    }

    @PutMapping("/roles/{id}")
    public ApiResult<?> updateRole(@PathVariable Long id, @RequestBody SysRole r) {
        SysRole old = roles.selectById(id);
        if (old == null || old.getBuiltIn() == 1) throw new IllegalArgumentException("内置角色不可修改");
        r.setId(id);
        r.setBuiltIn(0);
        roles.updateById(r);
        return ApiResult.ok(r);
    }

    @DeleteMapping("/roles/{id}")
    public ApiResult<?> deleteRole(@PathVariable Long id) {
        SysRole old = roles.selectById(id);
        if (old == null || old.getBuiltIn() == 1) throw new IllegalArgumentException("内置角色不可删除");
        roles.deleteById(id);
        return ApiResult.ok();
    }

    @GetMapping("/menus")
    public ApiResult<?> menus() {
        return ApiResult.ok(menus.selectList(new QueryWrapper<SysMenu>().orderByAsc("sort", "id")));
    }

    @PostMapping("/menus")
    public ApiResult<?> addMenu(@RequestBody SysMenu m) {
        m.setBuiltIn(0);
        menus.insert(m);
        return ApiResult.ok(m);
    }

    @PutMapping("/menus/{id}")
    public ApiResult<?> updateMenu(@PathVariable Long id, @RequestBody SysMenu m) {
        SysMenu old = menus.selectById(id);
        if (old == null || old.getBuiltIn() == 1) throw new IllegalArgumentException("内置菜单不可修改");
        m.setId(id);
        m.setBuiltIn(0);
        menus.updateById(m);
        return ApiResult.ok(m);
    }

    @DeleteMapping("/menus/{id}")
    public ApiResult<?> deleteMenu(@PathVariable Long id) {
        SysMenu old = menus.selectById(id);
        if (old == null || old.getBuiltIn() == 1) throw new IllegalArgumentException("内置菜单不可删除");
        menus.deleteById(id);
        return ApiResult.ok();
    }

    @GetMapping("/permissions")
    public ApiResult<?> permissions() {
        return ApiResult.ok(menus.selectList(new QueryWrapper<SysMenu>().isNotNull("permission").orderByAsc("id")));
    }

    @GetMapping("/roles/{id}/menus")
    public ApiResult<?> roleMenus(@PathVariable Long id) {
        return ApiResult.ok(jdbc.queryForList("SELECT menu_id FROM sys_role_menu WHERE role_id=?", Long.class, id));
    }

    @PutMapping("/roles/{id}/menus")
    @Transactional
    public ApiResult<?> setRoleMenus(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        jdbc.update("DELETE FROM sys_role_menu WHERE role_id=?", id);
        for (Long menuId : body.getOrDefault("menuIds", List.of()))
            jdbc.update("INSERT INTO sys_role_menu(role_id,menu_id) VALUES(?,?)", id, menuId);
        return ApiResult.ok();
    }

    @PutMapping("/users/{id}/roles")
    @Transactional
    public ApiResult<?> setUserRoles(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        jdbc.update("DELETE FROM sys_user_role WHERE user_id=?", id);
        for (Long roleId : body.getOrDefault("roleIds", List.of()))
            jdbc.update("INSERT INTO sys_user_role(user_id,role_id) VALUES(?,?)", id, roleId);
        return ApiResult.ok();
    }
}
