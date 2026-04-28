package com.zhao.mapper;

import com.zhao.pojo.OperationLogEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志Mapper接口
 */
@Mapper
public interface OperationLogMapper {
    
    /**
     * 插入操作日志
     * @param log 日志对象
     */
    void insert(OperationLogEntity log);
}
