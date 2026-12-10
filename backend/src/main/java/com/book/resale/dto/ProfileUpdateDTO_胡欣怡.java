package com.book.resale.dto;

import com.book.resale.common.ValidationRules_胡欣怡;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 修改个人信息的入参。
 * <p>
 * 字段全部选填，只更新传了的。字段规则与注册共用 ValidationRules_胡欣怡 一份，
 * 两处引用同一组常量，不存在注册能过、改资料却被拦的情况。
 * <p>
 * 三处刻意的取舍：
 * 1. 不含用户 id。身份从 token 取，请求体里就算写了 id 也不会被读取，
 * 从入参层面断掉「改别人资料」这条路，比在业务里校验 id 更彻底。
 * 2. 不含 username。登录名是唯一索引，也是 token 载荷的一部分，
 * 改名会让已签发的 token 与库里的记录对不上。真要支持改名得单独做一套失效逻辑。
 * 3. 不含 password。改密码要校验旧密码，属于另一条链路，混进这个接口会让
 * 一次普通的昵称修改也带上密码泄露的风险。
 * <p>
 * 清空语义：选填字段传空串表示清空，落库为空串而不是 NULL，
 * 这样不必依赖更新策略的特殊处理。不传或传 null 表示不修改。
 */
@Schema(description = "修改个人信息请求，字段全部选填")
public class ProfileUpdateDTO_胡欣怡 {

    @Schema(description = "昵称，最长 50 个字符。传空或空白字符串视为不修改", example = "小胡")
    @Size(max = ValidationRules_胡欣怡.NICKNAME_MAX, message = "昵称最长 50 个字符")
    private String nickname;

    @Schema(description = "手机号，11 位大陆号，全局唯一。不传表示不修改，不能传空串", example = "13800138002")
    @Pattern(regexp = ValidationRules_胡欣怡.PHONE_REGEX,
            message = ValidationRules_胡欣怡.PHONE_MESSAGE)
    private String phone;

    @Schema(description = "邮箱，传空串表示清空", example = "buyer01@example.com")
    @Pattern(regexp = ValidationRules_胡欣怡.EMAIL_OPTIONAL_REGEX,
            message = ValidationRules_胡欣怡.EMAIL_MESSAGE)
    private String email;

    @Schema(description = "所在学校，最长 100 个字符，传空串表示清空", example = "南京大学")
    @Size(max = ValidationRules_胡欣怡.SCHOOL_MAX, message = "学校名称最长 100 个字符")
    private String school;

    @Schema(description = "性别：0 未知 1 男 2 女", example = "2")
    @Min(value = 0, message = "性别只能是 0 未知、1 男、2 女")
    @Max(value = 2, message = "性别只能是 0 未知、1 男、2 女")
    private Integer gender;

    @Schema(description = "头像地址，最长 255 个字符，传空串表示清空", example = "/uploads/avatar/01.png")
    @Size(max = ValidationRules_胡欣怡.AVATAR_URL_MAX, message = "头像地址最长 255 个字符")
    private String avatarUrl;

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSchool() {
        return school;
    }

    public void setSchool(String school) {
        this.school = school;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    @Override
    public String toString() {
        return "ProfileUpdateDTO_胡欣怡{nickname='" + nickname + "', phone='" + phone
                + "', email='" + email + "', school='" + school + "', gender=" + gender + "}";
    }
}
