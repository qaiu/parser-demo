package cn.qaiu.demo;

import cn.qaiu.WebClientVertxInit;
import cn.qaiu.entity.FileInfo;
import cn.qaiu.parser.ParserCreate;

public class Main {

    // tool.parseSync() 演示同步解析方法
    public static void demo0() {
        String url = ParserCreate.fromShareUrl("https://www.lanzoui.com/xxx").createTool().parseSync();
        System.out.println("直链地址：" + url);

        // 关闭Vertx实例 释放资源
        WebClientVertxInit.get().close();
    }

    // tool.parse() 演示异步解析方法
    public static void demo1() {
        ParserCreate parserCreate = ParserCreate.fromShareUrl("https://www.lanzoui.com/xxx");
        parserCreate.createTool().parse()
                .onSuccess(res->{
                    System.out.println("直链地址：" + res);
                    // 获取文件信息
                    FileInfo fileInfo = (FileInfo) parserCreate.getShareLinkInfo().getOtherParam().get("fileInfo");
                    System.out.println(fileInfo);

                    // 关闭Vertx实例 释放资源
                    WebClientVertxInit.get().close();
                })
                .onFailure(Throwable::printStackTrace);
    }

    // 解析目录链接
    public static void demo2() {
        ParserCreate.fromShareUrl("https://lanzoui.com/b01bkxv7e")
                .createTool()
                .parseFileList()
                .onSuccess(res->{
                    System.out.println("目录文件列表：");
                    for (FileInfo item : res) {
                        System.out.println(item);
                    }

                    // 关闭Vertx实例 释放资源
                    WebClientVertxInit.get().close();
                });
    }

    // 解析提取码链接
    public static void demo3() {
        // https://wwp.lanzoup.com/i7B0d19hu70f  提取码 : 54bj
        ParserCreate.fromShareUrl("https://wwp.lanzoup.com/i7B0d19hu70f")
                .setShareLinkInfoPwd("54bj")
                .createTool()
                .parse()
                .onSuccess(res -> {
                    System.out.println("直链地址：" + res);

                    // 关闭Vertx实例 释放资源
                    WebClientVertxInit.get().close();
                });
    }


    public static void main(String[] args) {
        String url = ParserCreate.fromShareUrl("https://www.lanzoui.com/xxx").createTool().parseSync();
        System.out.println("直链地址：" + url);

        // 关闭Vertx实例 释放资源
        WebClientVertxInit.get().close();
    }
}