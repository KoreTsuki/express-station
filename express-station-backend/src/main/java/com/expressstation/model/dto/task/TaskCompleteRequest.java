package com.expressstation.model.dto.task;

import lombok.Data;
import java.io.Serializable;

@Data
public class TaskCompleteRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 任务ID */
    private Long id;

    /** 任务状态：1-已完成，2-异常 */
    private Integer status;

    /** 备注/异常原因说明 */
    private String remark;
}