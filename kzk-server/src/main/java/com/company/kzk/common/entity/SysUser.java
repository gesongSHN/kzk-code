package com.company.kzk.common.entity;
import com.baomidou.mybatisplus.annotation.*;import lombok.Data;
@Data @TableName("sys_user") public class SysUser {@TableId(type=IdType.AUTO) private Long id;private String externalUserId;private String displayName;private String email;private Integer status;}
