package com.newgrand.domain.model.srt;

import lombok.Data;

/**
 * CGI /api/access/token 与 /api/refresh/token 返回的 data 节点
 */
@Data
public class SrtTokenData {

    private String accessToken;

    private Integer expiresIn;

    private String refreshToken;

    private Integer refreshTokenExpiresIn;

    private Long time;
}