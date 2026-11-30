package com.company.kzk.common.entity;
import com.baomidou.mybatisplus.annotation.*;import lombok.Data;
@Data @TableName("sys_role") public class SysRole {@TableId(type=IdType.AUTO) private Long id;private String name;private String code;private String description;private Integer enabled;private Integer builtIn;}
