package com.expressstation.model.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;
import lombok.Data;

/**
 * 系统参数配置
 * @TableName sys_config
 */
@TableName(value ="sys_config")
@Data
public class SysConfig {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 参数键名(如：BASE_FREIGHT_FEE)
     */
    private String configKey;

    /**
     * 参数键值(如：10.00)
     */
    private String configValue;

    /**
     * 参数名称(如：基础首重运费)
     */
    private String configName;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 是否删除
     */
    @TableLogic
private Integer isDelete;
}