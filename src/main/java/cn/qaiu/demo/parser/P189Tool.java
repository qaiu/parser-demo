package cn.qaiu.demo.parser;

import cn.qaiu.entity.FileInfo;
import cn.qaiu.entity.ShareLinkInfo;
import cn.qaiu.parser.PanBase;
import cn.qaiu.util.HeaderUtils;
import io.vertx.core.Future;
import io.vertx.core.MultiMap;
import io.vertx.core.http.HttpHeaders;
import io.vertx.core.json.JsonObject;
import io.vertx.uritemplate.UriTemplate;

import java.util.Map;

/**
 * 天翼云盘
 * <p>
 * 需要请求API的UA和请求下载链接的UA保持一致，安卓Chrome需要访问电脑版才能下载
 */
public class P189Tool extends PanBase {
    private static final String API_URL_PREFIX = "https://cloud.189.cn/api/open/";

    private static final String FIRST_REQUEST_URL = API_URL_PREFIX +
            "share/getShareInfoByCodeV2.action?noCache={r}&shareCode={shareCode}";

    private static final String SECOND_REQUEST_URL = API_URL_PREFIX +
            "file/getFileDownloadUrl.action?noCache={r}&fileId={fileId}&dt=1&shareId={shareId}";

    // https://cloud.189.cn/api/portal/v2/getUserBriefInfo.action?noCache=0.5223299580790935
    private static final String GET_SESSION_KEY_URL = "https://cloud.189.cn/api/portal/v2/getUserBriefInfo.action?noCache={r}";

    private final MultiMap header = HeaderUtils.parseHeaders("""
                accept: application/json;charset=UTF-8
                accept-language: zh-CN,zh;q=0.9,en;q=0.8,en-GB;q=0.7,en-US;q=0.6
                browser-id: db0265941856c5f704ba34dc831e49a6
                cache-control: no-cache
                dnt: 1
                pragma: no-cache
                priority: u=1, i
                referer: https://cloud.189.cn/
                sec-ch-ua: "Microsoft Edge";v="131", "Chromium";v="131", "Not_A Brand";v="24"
                sec-ch-ua-mobile: ?0
                sec-ch-ua-platform: "Windows"
                sec-fetch-dest: empty
                sec-fetch-mode: cors
                sec-fetch-site: same-origin
                sign-type: 1
                user-agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36 Edg/131.0.0.0
                """);

    public P189Tool(ShareLinkInfo shareLinkInfo) {
        super(shareLinkInfo);
        if (shareLinkInfo.getOtherParam().containsKey("auths")) {
            MultiMap auths = (MultiMap) shareLinkInfo.getOtherParam().get("auths");
            header.set(HttpHeaders.COOKIE, auths.get("cookie"));
        } else {
            throw new RuntimeException("需要配置认证信息");
        }
    }

    public Future<String> parse() {
        // 请求 GET_SESSION_KEY_URL
        // 获取sessionKey
        client.getAbs(UriTemplate.of(GET_SESSION_KEY_URL))
                .putHeaders(header)
                .setTemplateParam("r", Double.toString(Math.random()))
                .send().onSuccess(res0 -> {
                    JsonObject resJson0 = asJson(res0);
                    if (resJson0.getInteger("res_code") != 0) {
                        fail(GET_SESSION_KEY_URL + " 解析错误: " + resJson0);
                        return;
                    }
                    if (resJson0.getString("sessionKey") == null) {
                        fail("没有sessionKey字段，可能是文件已失效或链接错误或登录已失效");
                        return;
                    }
                    header.set("sessionKey", resJson0.getString("sessionKey"));

                    // 第一次请求 获取文件信息
                    client.getAbs(UriTemplate.of(FIRST_REQUEST_URL))
                            .putHeaders(header)
                            .setTemplateParam("r", Double.toString(Math.random()))
                            .setTemplateParam("shareCode", shareLinkInfo.getShareKey())
                            .send().onSuccess(res -> {
                                JsonObject resJson = asJson(res);
                                if (resJson.getInteger("res_code") != 0) {
                                    fail(FIRST_REQUEST_URL + " 解析错误: " + resJson);
                                    return;
                                }
                                if (resJson.getBoolean("isFolder")) {
                                    fail("文件夹不支持下载");
                                    return;
                                }
                                if (!resJson.containsKey("shareId")) {
                                    fail("没有shareId字段，可能是文件已失效或链接错误或登录已失效");
                                    return;
                                }

                                setFileInfo(resJson);
                                String fileId = resJson.getString("fileId");
                                String shareId = resJson.getLong("shareId").toString();

                                // 第二次请求
                                client.getAbs(UriTemplate.of(SECOND_REQUEST_URL))
                                        .setTemplateParam("r", Double.toString(Math.random()))
                                        .setTemplateParam("fileId", fileId)
                                        .setTemplateParam("shareId", shareId)
                                        .putHeaders(header)
                                        .putHeader("User-Agent", shareLinkInfo.getOtherParam().get("UA").toString())
                                        .send().onSuccess(res2 -> {
                                            JsonObject resJson2 = asJson(res2);
                                            String fileDownloadUrl = resJson2.getString("fileDownloadUrl");
                                            if(fileDownloadUrl == null || fileDownloadUrl.isEmpty()) {
                                                // key为空或null时的处理逻辑
                                                // System.out.println("");
                                                fail("下载链接获取失败：" + resJson2);
                                            } else {
                                                fileDownloadUrl += "&filename=" + ((FileInfo)shareLinkInfo.getOtherParam().get("fileInfo")).getFileName();
                                                promise.complete(fileDownloadUrl);
                                            }
                                        }).onFailure(handleFail(SECOND_REQUEST_URL));


                            }).onFailure(handleFail(FIRST_REQUEST_URL));

                }).onFailure(handleFail(GET_SESSION_KEY_URL));


        return promise.future();
    }


    private void setFileInfo(JsonObject json) {
        /*

        {
          "res_code": 0,
          "res_message": "成功",
          "accessCode": "pta3",
          "creator": {
            "iconURL": "",
            "oper": true,
            "ownerAccount": "156****6400@189.cn",
            "superVip": 0,
            "vip": 0
          },
          "expireTime": 0,
          "expireType": 0,
          "fileCreateDate": "2025-01-07 16:43:40",
          "fileId": "825101174736822035",
          "fileLastOpTime": "2025-01-07 16:43:40",
          "fileName": "Screenrecorder-2024-12-19-13-11-58-242.mp4",
          "fileSize": 6620546,
          "fileType": "mp4",
          "isFolder": false,
          "mediaType": 3,
          "needAccessCode": 1,
          "reviewStatus": 1,
          "shareDate": 1736239420000,
          "shareId": 12343114277918,
          "shareMode": 1,
          "shareType": 1

         */
        FileInfo fileInfo = new FileInfo()
                .setFileId(json.getString("fileId"))
                .setFileName(json.getString("fileName"))
                .setSize(json.getLong("fileSize"))
                .setFileType(json.getString("fileType"))
                .setCreateTime(json.getString("fileCreateDate"))
                .setCreateBy(json.getJsonObject("creator").getString("ownerAccount"))
                .setUpdateTime(json.getString("fileCreateDate"))
                .setExtParameters(Map.of("shareDate", json.getString("shareDate")));
        shareLinkInfo.getOtherParam().put("fileInfo", fileInfo);
    }
}
