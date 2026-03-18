package com.expressstation.model.dto.task;

import java.io.Serializable;
import lombok.Data;

@Data
public class TaskCompleteRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private Integer status;
    private String remark;
    private String proofUrl;
    private String proofRemark;
    private String problemType;
    private String problemDescription;
}
