package com.expressstation.model.dto.task;

import com.expressstation.common.PageRequest;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class TaskQueryRequest extends PageRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private String trackingNo;
    private Long courierId;
    private Integer taskType;
    private Integer status;
    private Integer problemStatus;
    private Boolean onlyTimeout;
}
