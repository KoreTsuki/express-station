package com.expressstation.model.dto.user;

import com.expressstation.common.PageRequest;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class UserQueryRequest extends PageRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private String userAccount;
    private String realName;
    private String phone;
    private Integer roleType;
    private String branchName;
    private Long areaId;
    private Integer accountStatus;
}
