package com.ai.tourism.mapper;

import com.ai.tourism.entity.ApiCallLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ApiCallLogMapper extends BaseMapper<ApiCallLog> {

    @Select("SELECT api_path as apiPath, COUNT(*) as callCount FROM api_call_log GROUP BY api_path ORDER BY callCount DESC LIMIT 10")
    List<Map<String, Object>> getPopularApis();
}