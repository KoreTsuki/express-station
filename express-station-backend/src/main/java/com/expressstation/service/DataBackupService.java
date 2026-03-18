package com.expressstation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.expressstation.model.entity.DataBackup;
import javax.servlet.http.HttpServletRequest;

public interface DataBackupService extends IService<DataBackup> {
    Long createBackup(HttpServletRequest request);
    boolean restoreBackup(Long backupId, HttpServletRequest request);
}
