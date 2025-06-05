package com.newgrand.utils.fujiaCRM;

import com.alibaba.fastjson.JSONObject;
import okhttp3.*;
import java.io.IOException;

public class FujiaUtil {

    public static JSONObject requestCRM(JSONObject data, String url) {
        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        MediaType mediaType = MediaType.parse("application/json");
        RequestBody body = RequestBody.create(mediaType, JSONObject.toJSONString(data));
        Request request = new Request.Builder()
                .url(url)
                .method("POST", body)
                .addHeader("Content-Type", "application/json")
                .build();
        try {
            Response response = client.newCall(request).execute();
            String rawResponse = response.body().string();

            return JSONObject.parseObject(rawResponse);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


}
