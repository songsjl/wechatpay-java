package com.wechat.pay.java.core.auth;

import static java.util.Objects.requireNonNull;

import com.wechat.pay.java.core.http.HttpHeaders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** 微信支付 GetMchMedia 返回验证器，仅限用于 /v3/aggracct-bc/wb-channel/account/mch_media 接口。 */
public final class WechatPay2GetMchMediaForWeBankValidator implements Validator {

  private static final Logger logger =
      LoggerFactory.getLogger(WechatPay2GetMchMediaForWeBankValidator.class);

  /** 需排除出签名源的字段名 */
  private static final String MEDIA_CONTENT_FIELD = "media_content";

  private final Validator validator;

  public WechatPay2GetMchMediaForWeBankValidator(Validator validator) {
    this.validator = requireNonNull(validator);
  }

  @Override
  public <T> boolean validate(HttpHeaders responseHeaders, String responseBody) {
    String signBody = eraseJsonStringFieldValue(responseBody, MEDIA_CONTENT_FIELD);
    logger.debug("Erase field[{}] from response body before verifying", MEDIA_CONTENT_FIELD);
    return validator.validate(responseHeaders, signBody);
  }

  @Override
  public <T> String getSerialNumber() {
    return validator.getSerialNumber();
  }

  /**
   * 将 JSON body 中指定字符串字段的值置空。
   *
   * <p>保留字段名和首尾引号；兼容标准 JSON 字符串转义；未找到字段时原样返回。
   *
   * @param body 原始应答报文主体
   * @param field 需要置空取值的字段名
   * @return 该字段值被置空后的报文主体
   */
  private static String eraseJsonStringFieldValue(String body, String field) {
    if (body == null) {
      return null;
    }
    String key = "\"" + field + "\"";
    int keyPos = body.indexOf(key);
    if (keyPos < 0) {
      return body;
    }
    int colonPos = body.indexOf(':', keyPos + key.length());
    if (colonPos < 0) {
      return body;
    }
    int valueBegin = body.indexOf('"', colonPos + 1);
    if (valueBegin < 0) {
      return body;
    }
    int valueEnd = valueBegin + 1;
    while (valueEnd < body.length()) {
      char c = body.charAt(valueEnd);
      if (c == '\\') {
        valueEnd += 2; // 跳过转义序列
        continue;
      }
      if (c == '"') {
        break;
      }
      valueEnd++;
    }
    if (valueEnd >= body.length()) {
      return body;
    }
    return body.substring(0, valueBegin + 1) + body.substring(valueEnd);
  }
}
