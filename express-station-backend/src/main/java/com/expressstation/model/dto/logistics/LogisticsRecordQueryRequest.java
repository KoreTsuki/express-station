package com.expressstation.model.dto.logistics;

import com.expressstation.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;

/**
 * 物流轨迹查询请求
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class LogisticsRecordQueryRequest extends PageRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 运单号 (最主要的查询条件) */
    private String trackingNo;

    /** 节点状态 */
    private Integer nodeStatus;
    
    /** 操作员ID */
    private Long operatorId;
}