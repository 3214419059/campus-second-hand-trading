package com.campus.secondhand.common.enums;


/**
 * @author myl
 * 错误信息枚举类
 */
public enum ErrorMsg {

    ACCOUNT_EXIT("用户已存在"),
    ACCOUNT_LEN("手机号长度不符合要求"),
    ACCOUNT_Ban("账号已被封禁"),
    ACCOUNT_NOT_EXIT("用户不存在"),
    PASSWORD_IS_NOT_SAME("密码不一致"),
    PASSWORD_RESET_ERROR("修改密码失败"),
    EMAIL_SEND_ERROR("邮件发送失败 请重试"),
    PARAM_ERROR("参数错误"),
    SYSTEM_ERROR("系统错误"),
    REGISTER_ERROR("注册失败"),
    FILE_TYPE_ERROR("文件类型错误，仅支持 jpg/jpeg/png/gif/webp 图片"),
    FILE_UPLOAD_ERROR("文件上传失败"),
    FILE_OSS_NOT_CONFIGURED("阿里云 OSS 尚未配置，请在 application-dev.yml 中填写 aliyun.oss 参数"),
    FILE_NOT_EXIT("文件不存在"),
    FILE_DOWNLOAD_ERROR("文件下载异常"),
    FILE_SIZE_ERROR("图片大小超出限制"),
    OPERAT_FREQUENCY("操作频繁 稍后重试"),
    MISSING_PARAMETER("缺少参数"),
    COOKIE_ERROR("请重新登录"),
    TOKEN_INVALID("登录已失效，请重新登录"),
    FORBIDDEN("无权限访问"),
    EMAIL_LOGIN_ERROR("登录失败 账号或密码错误"),
    JSON_READ_ERROR("json参数解析错误"),
    FORM_NUMBER_ERROR("表单id错误"),
    REPEAT_COMMIT_ERROR("请勿重复提交"),
    COMMIT_FAIL_ERROR("提交失败"),
    FAVORITE_EXIT("收藏已存在"),
    VERIFY_CODE_ERROR("验证码错误或已过期"),
    EMAIL_FORMAT_ERROR("请使用有效的校园邮箱（如 .edu.cn）"),
    CAMPUS_AUTH_REQUIRED("请先完成本校师生实名认证后再进行交易"),
    CREDIT_SCORE_TOO_LOW("您的校园信用分过低，暂不可发布商品"),
    SENSITIVE_WORD_HIT("内容包含违规敏感词，请修改后重试"),
    REVIEW_NOT_ALLOWED("当前订单不可评价或已完成评价"),
    REPORT_ERROR("举报提交失败"),
    CHAT_ERROR("消息发送失败"),
    ORDER_STATUS_ERROR("当前订单状态不支持此操作"),
    WANTED_ERROR("求购信息操作失败");

    private String msg;

    ErrorMsg(String msg) {
        this.msg = msg;
    }

    public String getMsg() {
        return msg;
    }
}
