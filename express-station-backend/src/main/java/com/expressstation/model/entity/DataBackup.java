package com.expressstation.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

@TableName(value = "data_backup")
@Data
public class DataBackup {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String backupName;
    private String filePath;
    private Long backupSize;
    private Integer tableCount;
    private Integer backupStatus;
    private String remark;
    private Long creatorId;
    private Date restoreTime;
    private Date createTime;
    private Date updateTime;

    @TableLogic
    private Integer isDelete;
}
