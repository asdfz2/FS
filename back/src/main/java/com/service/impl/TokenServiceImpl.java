
package com.service.impl;


import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.dao.TokenDao;
import com.entity.TokenEntity;
import com.entity.TokenEntity;
import com.service.TokenService;
import com.utils.CommonUtil;
import com.utils.PageUtils;
import com.utils.Query;


/**
 * token
 */
@Service("tokenService")
public class TokenServiceImpl extends ServiceImpl<TokenDao, TokenEntity> implements TokenService {

	@Override
	public PageUtils queryPage(Map<String, Object> params) {
		Page<TokenEntity> page = this.selectPage(
                new Query<TokenEntity>(params).getPage(),
                new EntityWrapper<TokenEntity>()
        );
        return new PageUtils(page);
	}

	@Override
	public List<TokenEntity> selectListView(Wrapper<TokenEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public PageUtils queryPage(Map<String, Object> params,
			Wrapper<TokenEntity> wrapper) {
		 Page<TokenEntity> page =new Query<TokenEntity>(params).getPage();
	        page.setRecords(baseMapper.selectListView(page,wrapper));
	    	PageUtils pageUtil = new PageUtils(page);
	    	return pageUtil;
	}

	/** 登录态总有效期 7 天；活跃用户通过滑动续期保持登录，闲置满 7 天仍需重新登录 */
	private static final int TOKEN_TTL_DAYS = 7;
	private static final long RENEW_THRESHOLD_MILLIS = 24L * 60 * 60 * 1000;

	@Override
	public String generateToken(Long userid,String username, String tableName, String role) {
		TokenEntity tokenEntity = this.selectOne(new EntityWrapper<TokenEntity>().eq("userid", userid).eq("role", role));
		String token = CommonUtil.getRandomString(32);
		Calendar cal = Calendar.getInstance();
    	cal.setTime(new Date());
    	cal.add(Calendar.DAY_OF_MONTH, TOKEN_TTL_DAYS);
		if(tokenEntity!=null) {
			tokenEntity.setToken(token);
			tokenEntity.setExpiratedtime(cal.getTime());
			this.updateById(tokenEntity);
		} else {
			this.insert(new TokenEntity(userid,username, tableName, role, token, cal.getTime()));
		}
		return token;
	}

	@Override
	public TokenEntity getTokenEntity(String token) {
		TokenEntity tokenEntity = this.selectOne(new EntityWrapper<TokenEntity>().eq("token", token));
		long now = System.currentTimeMillis();
		if(tokenEntity == null || tokenEntity.getExpiratedtime().getTime() < now) {
			return null;
		}
		// 滑动续期：剩余不足 1 天时顺延到满 7 天，避免每个请求都写库
		if (tokenEntity.getExpiratedtime().getTime() - now < RENEW_THRESHOLD_MILLIS) {
			Calendar cal = Calendar.getInstance();
			cal.setTime(new Date(now));
			cal.add(Calendar.DAY_OF_MONTH, TOKEN_TTL_DAYS);
			tokenEntity.setExpiratedtime(cal.getTime());
			this.updateById(tokenEntity);
		}
		return tokenEntity;
	}

	@Override
	public void invalidateToken(String token) {
		if (StringUtils.isBlank(token)) {
			return;
		}
		this.delete(new EntityWrapper<TokenEntity>().eq("token", token));
	}
}
