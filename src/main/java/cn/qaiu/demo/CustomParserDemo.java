package cn.qaiu.demo;

import cn.qaiu.WebClientVertxInit;
import cn.qaiu.demo.entity.AuthInfo;
import cn.qaiu.demo.parser.P189Tool;
import cn.qaiu.entity.ShareLinkInfo;
import cn.qaiu.parser.CustomParserConfig;
import cn.qaiu.parser.CustomParserRegistry;
import cn.qaiu.parser.IPanTool;
import cn.qaiu.parser.ParserCreate;

import java.util.Map;
import java.util.regex.Pattern;

public class CustomParserDemo {

    public static void main(String[] args) {
        // 1. 注册自定义解析器
        registerParser();

        // 2. 使用自定义解析器
        useParser();

        // 3. 查询注册状态
        checkRegistry();

        // 4. 注销解析器（可选）
         CustomParserRegistry.unregister("mypan");

         // 5. 关闭Vertx实例 释放资源
        WebClientVertxInit.get().close();
    }

    private static void registerParser() {
        CustomParserConfig config = CustomParserConfig.builder()
                .type("p189")
                .displayName("天翼云盘")
                .toolClass(P189Tool.class)
                .matchPattern(Pattern.compile("https://cloud\\.189\\.cn/((t/)|(web/share\\?code=))(?<KEY>.+)(\\s.*)?(（访问码：(?<PWD>\\w+)）)?"))
                .standardUrlTemplate("https://cloud.189.cn/web/share?code={shareKey}（访问码：{pwd}）")
                .panDomain("https://cloud.189.cn")
                .build();

        try {
            CustomParserRegistry.register(config);
            System.out.println("✓ 解析器注册成功");
        } catch (IllegalArgumentException e) {
            System.err.println("✗ 注册失败: " + e.getMessage());
        }
    }

    private static void useParser() {
        try {
            ParserCreate parser = ParserCreate.fromShareUrl("https://cloud.189.cn/t/eEVveif6ZrUv")
                    .setShareLinkInfoPwd("8kto");
            // 设置认证信息
            AuthInfo authInfo = new AuthInfo();
            // 输入PC端cookie
            authInfo.setCookie("xxxxxx");
            ShareLinkInfo info = parser.getShareLinkInfo();
            Map<String, Object> otherParam = info.getOtherParam();
            otherParam.put("auths",authInfo.toMultiMap());
            otherParam.put("UA", "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 Edg/141.0.0.0");

            // 检查是否为自定义解析器
            if (parser.isCustomParser()) {
                System.out.println("✓ 这是一个自定义解析器");
                System.out.println("  配置: " + parser.getCustomParserConfig());
            }

            // 创建工具并解析
            IPanTool tool = parser.createTool();
            String url = tool.parseSync();
            System.out.println("✓ 下载链接: " + url);

        } catch (Exception e) {
            System.err.println("✗ 解析失败: " + e.getMessage());
        }
    }

    private static void checkRegistry() {
        System.out.println("\n已注册的自定义解析器:");
        System.out.println("  数量: " + CustomParserRegistry.size());

        if (CustomParserRegistry.contains("mypan")) {
            CustomParserConfig config = CustomParserRegistry.get("mypan");
            System.out.println("  - " + config.getType() + ": " + config.getDisplayName());
        }
    }
}
