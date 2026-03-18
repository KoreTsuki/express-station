package com.expressstation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.expressstation.common.ErrorCode;
import com.expressstation.exception.BusinessException;
import com.expressstation.mapper.DataBackupMapper;
import com.expressstation.model.entity.DataBackup;
import com.expressstation.model.entity.User;
import com.expressstation.service.DataBackupService;
import com.expressstation.service.UserService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class DataBackupServiceImpl extends ServiceImpl<DataBackupMapper, DataBackup> implements DataBackupService {

    private static final List<String> BACKUP_TABLES = Arrays.asList(
            "user", "waybill", "task", "logistics_record", "inventory",
            "customer_service", "sys_config", "dispatch_area", "operation_log"
    );

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private UserService userService;

    @Override
    public Long createBackup(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Map<String, Object> backupData = new LinkedHashMap<>();
        backupData.put("backupTime", new Date());
        backupData.put("tables", new LinkedHashMap<String, List<Map<String, Object>>>());
        @SuppressWarnings("unchecked")
        Map<String, List<Map<String, Object>>> tableMap = (Map<String, List<Map<String, Object>>>) backupData.get("tables");
        for (String table : BACKUP_TABLES) {
            tableMap.put(table, jdbcTemplate.queryForList("select * from " + table));
        }
        String backupName = "express-station-backup-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".json";
        Path backupDir = Paths.get("backup");
        try {
            Files.createDirectories(backupDir);
            Path filePath = backupDir.resolve(backupName);
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(filePath.toFile(), backupData);
            DataBackup dataBackup = new DataBackup();
            dataBackup.setBackupName(backupName);
            dataBackup.setFilePath(filePath.toAbsolutePath().toString());
            dataBackup.setBackupSize(Files.size(filePath));
            dataBackup.setTableCount(BACKUP_TABLES.size());
            dataBackup.setBackupStatus(0);
            dataBackup.setRemark("manual backup");
            dataBackup.setCreatorId(loginUser.getId());
            this.save(dataBackup);
            return dataBackup.getId();
        } catch (Exception e) {
            log.error("create backup error", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "create backup failed");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean restoreBackup(Long backupId, HttpServletRequest request) {
        userService.getLoginUser(request);
        DataBackup dataBackup = this.getById(backupId);
        if (dataBackup == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "backup not found");
        }
        File file = new File(dataBackup.getFilePath());
        if (!file.exists()) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "backup file not found");
        }
        try {
            Map<String, Object> backupData = objectMapper.readValue(file, new TypeReference<Map<String, Object>>() {});
            @SuppressWarnings("unchecked")
            Map<String, List<Map<String, Object>>> tables = (Map<String, List<Map<String, Object>>>) backupData.get("tables");
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=0");
            List<String> reverseTables = new ArrayList<>(BACKUP_TABLES);
            Collections.reverse(reverseTables);
            for (String table : reverseTables) {
                jdbcTemplate.execute("delete from " + table);
            }
            for (String table : BACKUP_TABLES) {
                List<Map<String, Object>> rows = tables.getOrDefault(table, Collections.emptyList());
                for (Map<String, Object> row : rows) {
                    insertRow(table, row);
                }
            }
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS=1");
            dataBackup.setBackupStatus(1);
            dataBackup.setRestoreTime(new Date());
            return this.updateById(dataBackup);
        } catch (Exception e) {
            log.error("restore backup error", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "restore backup failed");
        }
    }

    private void insertRow(String table, Map<String, Object> row) {
        if (row == null || row.isEmpty()) {
            return;
        }
        List<String> columns = new ArrayList<>(row.keySet());
        String columnSql = columns.stream().collect(Collectors.joining(","));
        String placeholderSql = columns.stream().map(item -> "?").collect(Collectors.joining(","));
        String sql = String.format("insert into %s (%s) values (%s)", table, columnSql, placeholderSql);
        Object[] params = columns.stream().map(row::get).toArray();
        jdbcTemplate.update(sql, params);
    }
}
