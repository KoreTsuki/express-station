package com.expressstation.model.dto.logistics;

import java.io.Serializable;
import lombok.Data;

@Data
public class LogisticsRecordAddRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private String trackingNo;
    private Integer nodeStatus;
    private String description;
    private String pushContent;
}
