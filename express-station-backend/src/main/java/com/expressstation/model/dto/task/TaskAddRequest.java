package com.expressstation.model.dto.task;

import lombok.Data;
import java.io.Serializable;

@Data
public class TaskAddRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 运单号 */
    private String trackingNo;

    /** 分配的快递员ID */
    private Long courierId;

    /** 任务类型：1-上门收件，2-网点派件 */
    private Integer taskType;

    /** 任务备注 */
    private String remark;
}