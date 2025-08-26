package com.zuo.town.core.character.tool;

import com.zuo.town.core.character.CharacterThreadLocal;
import com.zuo.town.core.character.ICharacter;
import com.zuo.town.core.character.ILog;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色日志工具类
 * 提供日志查看和管理功能
 */
@Component
public class LogTool {
    
    public record LogQueryReq(
            @ToolParam(description = "要查询的日志数量，默认10条")
            int count
    ) {
        public LogQueryReq() {
            this(10);
        }
    }
    
    public record LogResponse(
            @ToolParam(description = "日志列表")
            List<String> logs,
            @ToolParam(description = "日志总数")
            int totalCount
    ) {}
    
    /**
     * 获取最近的日志记录
     */
    @Tool(description = "获取我的最近日志记录")
    public LogResponse getRecentLogs(LogQueryReq req) {
        ICharacter character = CharacterThreadLocal.get();
        
        int count = Math.max(1, Math.min(50, req.count)); // 限制在1-50条之间
        List<ILog> recentLogs = character.getRecentLogs(count);
        
        List<String> logStrings = recentLogs.stream()
                .map(ILog::toString)
                .collect(Collectors.toList());
                
        int totalCount = character.getCharacterLogs().size();
        
        // 记录查询日志
        character.addLog(String.format("查询了最近的%d条日志记录", count));
        
        return new LogResponse(logStrings, totalCount);
    }
    
    /**
     * 获取所有日志记录
     */
    @Tool(description = "获取我的所有日志记录")
    public LogResponse getAllLogs() {
        ICharacter character = CharacterThreadLocal.get();
        
        List<ILog> allLogs = character.getCharacterLogs();
        List<String> logStrings = allLogs.stream()
                .map(ILog::toString)
                .collect(Collectors.toList());
                
        // 记录查询日志
        character.addLog("查询了所有日志记录");
        
        return new LogResponse(logStrings, allLogs.size());
    }
    
    /**
     * 清空日志记录
     */
    @Tool(description = "清空我的所有日志记录")
    public String clearLogs() {
        ICharacter character = CharacterThreadLocal.get();
        
        int clearedCount = character.getCharacterLogs().size();
        character.clearLogs();
        
        return String.format("已清空%d条日志记录", clearedCount);
    }
}