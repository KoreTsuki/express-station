package com.expressstation.model.dto.logistics;

import lombok.Data;
import java.io.Serializable;

/**
 * 手动添加物流轨迹请求
 */
@Data
public class LogisticsRecordAddRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 运单号 */
    private String trackingNo;

    /** 节点状态代码 (1-已揽收, 2-已到站, 3-派件中, 4-已签收, 5-异常等) */
    private Integer nodeStatus;

    /** 轨迹描述 (例：【XX网点】已收入，操作员：张三) */
    private String description;
}