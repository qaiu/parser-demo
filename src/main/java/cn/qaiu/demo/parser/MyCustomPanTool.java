package cn.qaiu.demo.parser;

import cn.qaiu.entity.ShareLinkInfo;
import cn.qaiu.parser.IPanTool;
import io.vertx.core.Future;
import io.vertx.core.Promise;

/**
 * 独立的自定义解析器实现
 * 避免内部类可能导致的实例化问题
 *
 * @author <a href="https://qaiu.top">QAIU</a>
 * Create at 2025/10/17
 */
public class MyCustomPanTool implements IPanTool {
    private final ShareLinkInfo shareLinkInfo;
    
    /**
     * 必须有这个构造器！
     */
    public MyCustomPanTool(ShareLinkInfo shareLinkInfo) {
        this.shareLinkInfo = shareLinkInfo;
    }
    
    @Override
    public Future<String> parse() {
        Promise<String> promise = Promise.promise();
        
        try {
            // 实现你的解析逻辑
            String shareKey = shareLinkInfo.getShareKey();
            String sharePassword = shareLinkInfo.getSharePassword();
            
            // TODO: 调用你的网盘API
            String downloadUrl = "https://mypan.com/download/" + shareKey;
            if (sharePassword != null && !sharePassword.isEmpty()) {
                downloadUrl += "?pwd=" + sharePassword;
            }
            
            promise.complete(downloadUrl);
        } catch (Exception e) {
            promise.fail(e);
        }
        
        return promise.future();
    }
}
