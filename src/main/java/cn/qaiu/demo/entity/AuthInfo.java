package cn.qaiu.demo.entity;

import io.vertx.core.MultiMap;
import io.vertx.core.json.JsonObject;

public class AuthInfo {
    private String accessToken;
    private String cookie;
    private String username;
    private String password;

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getCookie() {
        return cookie;
    }

    public void setCookie(String cookie) {
        this.cookie = cookie;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.put("accessToken", accessToken);
        json.put("cookie", cookie);
        json.put("username", username);
        json.put("password", password);
        return json;
    }

    public MultiMap toMultiMap() {
        MultiMap map = MultiMap.caseInsensitiveMultiMap();
        if (accessToken != null) {
            map.add("accessToken", accessToken);
        }
        if (cookie != null) {
            map.add("cookie", cookie);
        }
        if (username != null) {
            map.add("username", username);
        }
        if (password != null) {
            map.add("password", password);
        }
        return map;
    }
}
