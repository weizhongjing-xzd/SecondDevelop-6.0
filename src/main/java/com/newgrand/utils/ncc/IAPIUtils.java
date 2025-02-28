package com.newgrand.utils.ncc;

public interface IAPIUtils {
    String getToken() throws Exception;

    void init(String var1, String var2, String var3, String var4, String var5, String var6, String var7, String var8);

    void setApiUrl(String var1);

    String getAPIRetrun(String var1, String var2) throws Exception;
}
