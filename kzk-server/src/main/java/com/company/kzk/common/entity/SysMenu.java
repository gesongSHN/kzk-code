package com.company.kzk.common.entity;
import com.baomidou.mybatisplus.annotation.*;import lombok.Data;
@Data @TableName("sys_menu") public class SysMenu {@TableId(type=IdType.AUTO) private Long id;private Long parentId;private String name;private String nameJa;private String nameEn;private String type;private String path;private String component;private String permission;private String icon;private Integer sort;private Integer enabled;private Integer builtIn;}
