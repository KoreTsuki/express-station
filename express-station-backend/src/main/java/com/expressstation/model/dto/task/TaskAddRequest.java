package com.expressstation.model.dto.task;

import java.io.Serializable;
import lombok.Data;

@Data
public class TaskAddRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private String trackingNo;
    private Long courierId;
    private Integer taskType;
    private String remark;
    private Integer autoAssigned;
}
