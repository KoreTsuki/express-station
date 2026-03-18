package com.expressstation.model.dto.task;

import java.io.Serializable;
import lombok.Data;

@Data
public class TaskProblemHandleRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private Integer problemStatus;
    private String problemHandleRemark;
}
