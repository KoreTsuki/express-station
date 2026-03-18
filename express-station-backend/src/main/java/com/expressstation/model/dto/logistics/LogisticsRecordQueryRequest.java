package com.expressstation.model.dto.logistics;

import com.expressstation.common.PageRequest;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class LogisticsRecordQueryRequest extends PageRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private String trackingNo;
    private Integer nodeStatus;
    private Long operatorId;
    private Integer pushStatus;
}
