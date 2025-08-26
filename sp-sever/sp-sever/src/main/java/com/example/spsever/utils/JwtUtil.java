package com.example.spsever.utils;

import org.springframework.stereotype.Component;
import io.jsonwebtoken.*;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtil {
    public static final String ACCESS_TOKEN = "access_token";//用于检验用户登录信息是否有效，超出有效期用户需重新获取
    public static final String REFRESH_TOKEN = "refresh_token";//用于检验用户是否能重新获取access_token,超出有效期需重新登陆
    //有效期
    public static final long JWT_Access_Token_TTL = 1000*60*60*24*3;
    public static final long JWT_Refresh_Token_TTL = 1000*60*60*24*10;
    // 密钥，内容是随机字符串，长度必须足够长，只能是大小写英文和数字
    public static final String JWT_KEY = "SDFGjhdsfalshdfHFdsjkdsfds121232131afasdfac";
    public static String getUUID() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }
    //生成token
    public static String createJWT(String subject,String role,String tokenType) {//生成token
        JwtBuilder builder = getJwtBuilder(subject, role,null, getUUID(), tokenType);
        return builder.compact();
    }
    //生成JwtBuilder给createJWT使用
    private static JwtBuilder getJwtBuilder(String subject, String role,Long ttlMillis, String uuid,String tokenType) {
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;
        SecretKey secretKey = generalKey(tokenType);
        long nowMillis = System.currentTimeMillis();
        //System.out.println(nowMillis);
        Date now = new Date(nowMillis);
        if (ttlMillis == null) {
            if(tokenType.equals(ACCESS_TOKEN)) ttlMillis = JwtUtil.JWT_Access_Token_TTL;
            else ttlMillis = JwtUtil.JWT_Refresh_Token_TTL;
        }

        long expMillis = nowMillis + ttlMillis;
        Date expDate = new Date(expMillis);
        return Jwts.builder()
                .setId(uuid)
                .setSubject(subject)
                .claim("role", role)
                .setIssuer("sg")
                .setIssuedAt(now)
                .signWith(signatureAlgorithm, secretKey)
                .setExpiration(expDate);
    }
    //生成SecretKey给getJwtBuilder使用
    public static SecretKey generalKey(String tokenType) {
        SecretKey key = null;
        if(tokenType.equals(ACCESS_TOKEN)) {
            byte[] encodeKey = Base64.getDecoder().decode(JwtUtil.JWT_KEY);
            key=new SecretKeySpec(encodeKey, 0, encodeKey.length, "HmacSHA256");
        }
        else if (tokenType.equals(REFRESH_TOKEN)) {
            byte[] encodeKey = Base64.getDecoder().decode(JwtUtil.JWT_KEY);
            key=new SecretKeySpec(encodeKey, 0, encodeKey.length, "HmacSHA256");
        }
        return key;
    }
    //解析token
    public static Claims parseJWT(String jwt,String tokenType) throws Exception {
        SecretKey secretKey = generalKey(tokenType);
        Claims claims;
        try{
            claims=Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(jwt)
                    .getBody();
        }catch (ExpiredJwtException e){
            claims = e.getClaims();
        }
        return claims;
    }
    //判断token是否有效
    public static Boolean isTokenExpired(String token,String tokenType) throws Exception {
        //不管是否过期，都返回claims对象
        Claims claims = parseJWT(token,tokenType);
        Date expiration = claims.getExpiration();
        //和当前时间进行对比来判断是否过期
        return new Date(System.currentTimeMillis()).after(expiration);
    }

}

