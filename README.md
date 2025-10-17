## netdisk-fast-download Parser模块调用示例
parser模块内置支持netdisk-fast-download开源版所有网盘解析功能，
提供一个现成的可用的天翼云解析器调用示例，展示如何在项目中集成并使用 Parser 模块进行网盘链接解析。

## 依赖（Maven Central）
- Maven（无需额外仓库配置）：
```xml
<dependency>
  <groupId>cn.qaiu</groupId>
  <artifactId>parser</artifactId>
  <version>10.1.17</version>
</dependency>
```
- Gradle Groovy DSL：
```groovy
dependencies {
  implementation 'cn.qaiu:parser:10.1.17'
}
```
- Gradle Kotlin DSL：
```kotlin
dependencies {
  implementation("cn.qaiu:parser:10.1.17")
}
```
## 代码调用示例java：
```java
public static void main(String[] args) {
    String url = ParserCreate.fromShareUrl("https://www.lanzoui.com/xxx").createTool().parseSync();
    System.out.println("直链地址：" + url);
    // 关闭Vertx实例 释放资源
    WebClientVertxInit.get().close();
}
// 打印 直链地址：https://c1026.dmpdmp.com/9c699fxxx...
```


## 代码调用示例Kotlin：
```kotlin
fun main() {
    val url = ParserCreate.fromShareUrl("https://www.lanzoui.com/xxx").createTool().parseSync()
    println("直链地址：$url")
    // 关闭Vertx实例 释放资源
    WebClientVertxInit.get().close()
}
// 打印 直链地址：https://c1026.dmpdmp.com/9c699fxxx...
```