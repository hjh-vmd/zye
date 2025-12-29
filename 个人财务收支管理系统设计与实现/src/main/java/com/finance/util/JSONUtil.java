package com.finance.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * JSON工具类（简化版，不依赖第三方库）
 */
public class JSONUtil {
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 对象转JSON字符串（简化实现）
     */
    public static String toJSON(Object obj) {
        if (obj == null) {
            return "null";
        }
        
        if (obj instanceof String) {
            return "\"" + escape((String) obj) + "\"";
        }
        
        if (obj instanceof Number || obj instanceof Boolean) {
            return obj.toString();
        }
        
        if (obj instanceof Date) {
            return "\"" + dateFormat.format((Date) obj) + "\"";
        }
        
        if (obj instanceof List) {
            StringBuilder sb = new StringBuilder("[");
            List<?> list = (List<?>) obj;
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(toJSON(list.get(i)));
            }
            sb.append("]");
            return sb.toString();
        }
        
        if (obj instanceof Map) {
            StringBuilder sb = new StringBuilder("{");
            Map<?, ?> map = (Map<?, ?>) obj;
            boolean first = true;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!first) sb.append(",");
                first = false;
                sb.append("\"").append(entry.getKey()).append("\":");
                sb.append(toJSON(entry.getValue()));
            }
            sb.append("}");
            return sb.toString();
        }
        
        // 对于其他对象，使用反射简单处理（这里简化处理）
        return "\"" + obj.toString() + "\"";
    }
    
    /**
     * 转义JSON字符串
     */
    private static String escape(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
    
    /**
     * 创建成功响应JSON
     */
    public static String success(Object data) {
        return "{\"code\":200,\"message\":\"success\",\"data\":" + toJSON(data) + "}";
    }
    
    /**
     * 创建失败响应JSON
     */
    public static String error(String message) {
        return "{\"code\":500,\"message\":\"" + escape(message) + "\",\"data\":null}";
    }
    
    /**
     * 创建失败响应JSON（带错误码）
     */
    public static String error(int code, String message) {
        return "{\"code\":" + code + ",\"message\":\"" + escape(message) + "\",\"data\":null}";
    }
}

