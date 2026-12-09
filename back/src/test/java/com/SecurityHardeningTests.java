package com;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import com.entity.ConfigEntity;
import com.entity.TokenEntity;
import com.service.ConfigService;
import com.service.TokenService;
import com.utils.PageUtils;
import com.utils.SqlIdentifierGuard;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 安全加固回归测试：验证鉴权与 SQL 标识符校验确实生效。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityHardeningTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TokenService tokenService;

    @MockBean
    private ConfigService configService;

    @Test
    void adminEndpointRejectsAnonymous() throws Exception {
        mockMvc.perform(post("/meishijianshang/review")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    void adminEndpointRejectsNormalUser() throws Exception {
        TokenEntity token = new TokenEntity();
        token.setRole("用户");
        token.setUserid(1L);
        token.setExpiratedtime(new Date(System.currentTimeMillis() + 3_600_000));
        when(tokenService.getTokenEntity("normal-token")).thenReturn(token);

        mockMvc.perform(post("/meishijianshang/review")
                .header("Token", "normal-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    void defaultuserResetPassRejectsNormalUser() throws Exception {
        TokenEntity token = new TokenEntity();
        token.setRole("用户");
        token.setUserid(11L);
        token.setExpiratedtime(new Date(System.currentTimeMillis() + 3_600_000));
        when(tokenService.getTokenEntity("normal-token")).thenReturn(token);

        mockMvc.perform(post("/defaultuser/resetPass")
                        .header("Token", "normal-token")
                        .param("username", "someone"))
            .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    void configListFiltersSecretRowsForAnonymous() throws Exception {
        ConfigEntity banner = new ConfigEntity();
        banner.setName("banner1");
        banner.setValue("/api/upload/banner1.jpg");
        ConfigEntity secret = new ConfigEntity();
        secret.setName("APIKey");
        secret.setValue("should-not-leak");
        List<ConfigEntity> rows = new java.util.ArrayList<>(Arrays.asList(banner, secret));
        when(configService.queryPage(org.mockito.ArgumentMatchers.anyMap()))
            .thenReturn(new PageUtils(rows, 2, 10, 1));

        mockMvc.perform(get("/config/list"))
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.total").value(2))
            .andExpect(jsonPath("$.data.list.length()").value(1))
            .andExpect(jsonPath("$.data.list[0].name").value("banner1"));
    }

    @Test
    void configDetailRejectsSecretRowForAnonymous() throws Exception {
        ConfigEntity secret = new ConfigEntity();
        secret.setName("APIKey");
        secret.setValue("should-not-leak");
        when(configService.selectById("9")).thenReturn(secret);

        mockMvc.perform(get("/config/detail/9"))
            .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    void sqlIdentifierGuardRejectsInjection() {
        assertThrows(IllegalArgumentException.class,
            () -> SqlIdentifierGuard.requireSafeIdentifier("id; DROP TABLE users", "排序字段"));
        assertThrows(IllegalArgumentException.class,
            () -> SqlIdentifierGuard.requireAllowedTable("users WHERE 1=1"));
        assertThrows(IllegalArgumentException.class,
            () -> SqlIdentifierGuard.requireAllowedTable("information_schema"));
    }

    @Test
    void sqlIdentifierGuardAcceptsBusinessIdentifiers() {
        assertEquals("meishijianshang", SqlIdentifierGuard.requireAllowedTable("meishijianshang"));
        assertEquals("clicknum", SqlIdentifierGuard.requireSafeIdentifier("clicknum", "排序字段"));
    }
}
