package com.expressstation.model.dto.logistics;

import java.io.Serializable;
import lombok.Data;

@Data
public class LogisticsRecordUpdateRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private Integer nodeStatus;
    private String description;
    private String pushContent;
    private String editRemark;
}
