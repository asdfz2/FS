package com;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.controller.FileController;
import com.controller.MeishijianshangController;
import com.controller.StoreupController;
import com.entity.EIException;
import com.entity.MeishijianshangEntity;
import com.entity.MeishijianshangVoteEntity;
import com.dao.TokenDao;
import com.entity.StoreupEntity;
import com.entity.TokenEntity;
import com.entity.YonghuEntity;
import com.exception.GlobalExceptionHandler;
import com.service.MeishijianshangService;
import com.service.MeishijianshangVoteService;
import com.service.StoreupService;
import com.service.impl.TokenServiceImpl;
import com.utils.LoginGuard;
import com.utils.MPUtil;
import com.utils.Query;
import com.utils.R;
import com.utils.ValidatorUtils;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * P1 加固回归：投票/收藏防重、上传魔数、SQL 标识符守卫、异常映射、参数校验。
 */
class P1HardeningUnitTests {

    private MockHttpServletRequest requestWithUser(long userId) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userId", userId);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setSession(session);
        return request;
    }

    @Test
    void voteRejectsDuplicateWithConflict() {
        MeishijianshangController controller = new MeishijianshangController();
        MeishijianshangService foodService = mock(MeishijianshangService.class);
        MeishijianshangVoteService voteService = mock(MeishijianshangVoteService.class);
        ReflectionTestUtils.setField(controller, "meishijianshangService", foodService);
        ReflectionTestUtils.setField(controller, "voteService", voteService);
        when(foodService.selectById(22L)).thenReturn(new MeishijianshangEntity());
        when(voteService.selectOne(any(EntityWrapper.class))).thenReturn(new MeishijianshangVoteEntity());

        R result = controller.vote("22", "1", requestWithUser(11L));

        assertEquals(409, result.get("code"));
        verify(foodService, never()).incrementVote(any(), any());
    }

    @Test
    void voteIncrementsAtomicallyOnFirstVote() {
        MeishijianshangController controller = new MeishijianshangController();
        MeishijianshangService foodService = mock(MeishijianshangService.class);
        MeishijianshangVoteService voteService = mock(MeishijianshangVoteService.class);
        ReflectionTestUtils.setField(controller, "meishijianshangService", foodService);
        ReflectionTestUtils.setField(controller, "voteService", voteService);
        when(foodService.selectById(22L)).thenReturn(new MeishijianshangEntity());
        when(voteService.selectOne(any(EntityWrapper.class))).thenReturn(null);
        when(voteService.insert(any(MeishijianshangVoteEntity.class))).thenReturn(true);

        R result = controller.vote("22", "1", requestWithUser(11L));

        assertEquals(0, result.get("code"));
        verify(voteService).insert(any(MeishijianshangVoteEntity.class));
        verify(foodService).incrementVote(22L, "thumbsupnum");
    }

    @Test
    void storeupReturnsExistingIdWithoutInsertingDuplicate() {
        StoreupController controller = new StoreupController();
        StoreupService storeupService = mock(StoreupService.class);
        ReflectionTestUtils.setField(controller, "storeupService", storeupService);
        StoreupEntity existing = new StoreupEntity();
        existing.setId(555L);
        when(storeupService.selectOne(any(EntityWrapper.class))).thenReturn(existing);

        StoreupEntity body = new StoreupEntity();
        body.setRefid(22L);
        body.setTablename("meishijianshang");
        R result = controller.save(body, requestWithUser(11L));

        assertEquals(0, result.get("code"));
        assertEquals(555L, result.get("data"));
        verify(storeupService, never()).insert(any(StoreupEntity.class));
    }

    @Test
    void imageMagicMustMatchExtension() {
        byte[] jpeg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0, 0, 0, 0, 0, 0, 0};
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10, 0, 0, 0, 0};
        byte[] webp = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P'};
        assertTrue(matchesMagic("jpg", jpeg));
        assertFalse(matchesMagic("jpg", png));
        assertTrue(matchesMagic("png", png));
        assertTrue(matchesMagic("webp", webp));
        assertFalse(matchesMagic("svg", png));
    }

    private boolean matchesMagic(String ext, byte[] header) {
        try {
            java.lang.reflect.Method m = FileController.class.getDeclaredMethod("matchesImageMagic", String.class, byte[].class);
            m.setAccessible(true);
            return (Boolean) m.invoke(null, ext, header);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    @Test
    void betweenRejectsMaliciousColumnName() {
        Map<String, Object> params = new HashMap<>();
        params.put("id; DROP TABLE users_start", "2026-01-01");
        assertThrows(IllegalArgumentException.class,
            () -> MPUtil.between(new EntityWrapper<Object>(), params));
    }

    @Test
    void queryRejectsMaliciousSortField() {
        Map<String, Object> params = new HashMap<>();
        params.put("sidx", "id; DROP TABLE users");
        params.put("order", "asc");
        assertThrows(IllegalArgumentException.class, () -> new Query<Object>(params));
    }

    @Test
    void globalHandlerMapsEIExceptionToR() {
        R result = new GlobalExceptionHandler().handleEIException(new EIException("参数不合法", 400));
        assertEquals(400, result.get("code"));
        assertEquals("参数不合法", result.get("msg"));
    }

    @Test
    void tokenRenewsSlidingWhenNearExpiryOnly() {
        TokenDao dao = mock(TokenDao.class);
        TokenServiceImpl service = new TokenServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", dao);
        long now = System.currentTimeMillis();

        TokenEntity soon = new TokenEntity();
        soon.setToken("tok-soon");
        soon.setExpiratedtime(new java.util.Date(now + 60 * 60 * 1000L));
        // MP2 的 ServiceImpl.selectOne 底层走 baseMapper.selectList，stub 这一层
        TokenEntity[] current = {soon};
        when(dao.selectList(any())).thenAnswer(inv -> java.util.List.of(current[0]));
        when(dao.updateById(any(TokenEntity.class))).thenReturn(1);

        TokenEntity renewed = service.getTokenEntity("tok-soon");
        assertTrue(renewed.getExpiratedtime().getTime() > now + 6L * 24 * 3600 * 1000);

        TokenEntity plenty = new TokenEntity();
        long plentyExpiry = now + 6L * 24 * 3600 * 1000;
        plenty.setToken("tok-plenty");
        plenty.setExpiratedtime(new java.util.Date(plentyExpiry));
        current[0] = plenty;

        TokenEntity untouched = service.getTokenEntity("tok-plenty");
        assertEquals(plentyExpiry, untouched.getExpiratedtime().getTime());
        verify(dao, org.mockito.Mockito.times(1)).updateById(any(TokenEntity.class));
    }

    @Test
    void loginGuardLocksAfterFiveFailures() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("203.0.113.7");
        String name = "lockout-probe-" + System.nanoTime();
        for (int i = 0; i < 4; i++) {
            LoginGuard.recordFailure(name, request);
        }
        assertFalse(LoginGuard.isLocked(name, request));
        LoginGuard.recordFailure(name, request);
        assertTrue(LoginGuard.isLocked(name, request));
        LoginGuard.recordSuccess(name, request);
        assertFalse(LoginGuard.isLocked(name, request));
    }

    @Test
    void validatorRejectsBlankRequiredFieldsWith400() {
        EIException thrown = assertThrows(EIException.class,
            () -> ValidatorUtils.validateEntity(new YonghuEntity()));
        assertEquals(400, thrown.getCode());
    }
}
