package com.controller;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Map;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Date;
import java.util.List;
import javax.servlet.http.HttpServletRequest;

import com.utils.ValidatorUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.annotation.IgnoreAuth;
import com.annotation.RequireAdmin;

import com.entity.YonghuEntity;
import com.entity.view.YonghuView;

import com.service.YonghuService;
import com.service.TokenService;
import com.utils.PageUtils;
import com.utils.R;
import com.utils.SqlIdentifierGuard;
import com.utils.MPUtil;
import com.utils.CommonUtil;
import com.utils.LoginGuard;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;


/**
 * 用户
 * 后端接口
 * @author 
 * @email 
 * @date 2021-03-12 20:57:00
 */
@RestController
@RequestMapping("/yonghu")
public class YonghuController {
    @Autowired
    private YonghuService yonghuService;
    
	@Autowired
	private TokenService tokenService;
	
	private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();
	
	/**
	 * 登录
	 */
	@IgnoreAuth
	@RequestMapping(value = "/login", method = org.springframework.web.bind.annotation.RequestMethod.POST)
	public R login(@RequestBody java.util.Map<String, Object> body, HttpServletRequest request) {
		// 凭据只走请求体，禁止再走 URL query（会进浏览器历史与服务端日志）
		String username = body == null ? null : (body.get("username") == null ? null : body.get("username").toString());
		String password = body == null ? null : (body.get("password") == null ? null : body.get("password").toString());
		if (LoginGuard.isLocked(username, request)) {
			return R.error(429, "登录失败次数过多，请15分钟后再试");
		}
		YonghuEntity user = username == null ? null
				: yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("yonghuming", username));
		if(user==null || password==null || !ENCODER.matches(password, user.getMima())) {
			LoginGuard.recordFailure(username, request);
			return R.error("账号或密码不正确");
		}
		LoginGuard.recordSuccess(username, request);
		
		String token = tokenService.generateToken(user.getId(), username,"yonghu",  "用户" );
		return R.ok().put("token", token).put("role", "用户");
	}
	
	/**
     * 注册
     */
	@IgnoreAuth
    @RequestMapping("/register")
    public R register(@RequestBody YonghuEntity yonghu){
    	ValidatorUtils.validateEntity(yonghu);
    	YonghuEntity user = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("yonghuming", yonghu.getYonghuming()));
		if(user!=null) {
			return R.error("注册用户已存在");
		}
		Long uId = new Date().getTime();
		yonghu.setId(uId);
		yonghu.setMima(ENCODER.encode(yonghu.getMima()));
        yonghuService.insert(yonghu);
        return R.ok();
    }
	
	/**
	 * 退出
	 */
	@RequestMapping("/logout")
	public R logout(HttpServletRequest request) {
		tokenService.invalidateToken(request.getHeader("Token"));
		request.getSession().invalidate();
		return R.ok("退出成功");
	}
	
	/**
     * 获取用户的session用户信息
     */
    @RequestMapping("/session")
    public R getCurrUser(HttpServletRequest request){
    	Long id = (Long)request.getSession().getAttribute("userId");
        YonghuEntity user = yonghuService.selectById(id);
        if (user != null) {
            // session 接口只回展示所需字段，密码哈希与身份证号不外发
            user.setMima(null);
            user.setShenfenzheng(null);
        }
        return R.ok().put("data", user);
    }
    
    /**
     * 密码重置
     */
	@RequestMapping(value = "/resetPass")
    @RequireAdmin
    public R resetPass(String username, HttpServletRequest request){
    	YonghuEntity user = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("yonghuming", username));
    	if(user==null) {
    		return R.error("账号不存在");
    	}
        String newPass = CommonUtil.getRandomString(12);
        user.setMima(ENCODER.encode(newPass));
        yonghuService.updateById(user);
        return R.ok("密码已重置").put("newPassword", newPass);
    }


    /**
     * 后端列表
     */
    @RequestMapping("/page")
    @RequireAdmin
    public R page(@RequestParam Map<String, Object> params,YonghuEntity yonghu,
		HttpServletRequest request){
        EntityWrapper<YonghuEntity> ew = new EntityWrapper<YonghuEntity>();
		PageUtils page = yonghuService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yonghu), params), params));

        return R.ok().put("data", page);
    }
    
    /**
     * 前端列表
     */
    @RequestMapping("/list")
    @RequireAdmin
    public R list(@RequestParam Map<String, Object> params,YonghuEntity yonghu, HttpServletRequest request){
        EntityWrapper<YonghuEntity> ew = new EntityWrapper<YonghuEntity>();
		PageUtils page = yonghuService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yonghu), params), params));
        return R.ok().put("data", page);
    }

	/**
     * 列表
     */
    @RequestMapping("/lists")
    @RequireAdmin
    public R list( YonghuEntity yonghu){
       	EntityWrapper<YonghuEntity> ew = new EntityWrapper<YonghuEntity>();
      	ew.allEq(MPUtil.allEQMapPre( yonghu, "yonghu")); 
        return R.ok().put("data", yonghuService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    @RequireAdmin
    public R query(YonghuEntity yonghu){
        EntityWrapper< YonghuEntity> ew = new EntityWrapper< YonghuEntity>();
 		ew.allEq(MPUtil.allEQMapPre( yonghu, "yonghu")); 
		YonghuView yonghuView =  yonghuService.selectView(ew);
		return R.ok("查询用户成功").put("data", yonghuView);
    }
	
    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    @RequireAdmin
    public R info(@PathVariable("id") Long id){
        YonghuEntity yonghu = yonghuService.selectById(id);
        return R.ok().put("data", yonghu);
    }

    /**
     * 前端详情
     */
    @RequestMapping("/detail/{id}")
    @RequireAdmin
    public R detail(@PathVariable("id") Long id){
        YonghuEntity yonghu = yonghuService.selectById(id);
        return R.ok().put("data", yonghu);
    }
    



    /**
	     * 后端保存
	     */
	    @RequestMapping("/save")
	    @RequireAdmin
	    public R save(@RequestBody YonghuEntity yonghu, HttpServletRequest request){
	    	ValidatorUtils.validateEntity(yonghu);
	    	yonghu.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
	    	YonghuEntity user = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("yonghuming", yonghu.getYonghuming()));
			if(user!=null) {
				return R.error("用户已存在");
			}
			yonghu.setId(new Date().getTime());
			if(yonghu.getMima() != null && !yonghu.getMima().isEmpty()) {
				yonghu.setMima(ENCODER.encode(yonghu.getMima()));
			}
	        yonghuService.insert(yonghu);
	        return R.ok();
	    }
	    
	    /**
	     * 前端保存
	     */
	    @RequestMapping("/add")
	    @RequireAdmin
	    public R add(@RequestBody YonghuEntity yonghu, HttpServletRequest request){
	    	ValidatorUtils.validateEntity(yonghu);
	    	yonghu.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
	    	YonghuEntity user = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("yonghuming", yonghu.getYonghuming()));
			if(user!=null) {
				return R.error("用户已存在");
			}
			yonghu.setId(new Date().getTime());
			if(yonghu.getMima() != null && !yonghu.getMima().isEmpty()) {
				yonghu.setMima(ENCODER.encode(yonghu.getMima()));
			}
	        yonghuService.insert(yonghu);
	        return R.ok();
	    }
	
	    /**
	     * 修改
	     */
	    @RequestMapping("/update")
	    public R update(@RequestBody YonghuEntity yonghu, HttpServletRequest request){
	        //ValidatorUtils.validateEntity(yonghu);
	        String role = (String)request.getSession().getAttribute("role");
	        if(!"管理员".equals(role)) {
	            Object sessionTableName = request.getSession().getAttribute("tableName");
	            Object sessionUserId = request.getSession().getAttribute("userId");
	            if(!"yonghu".equals(sessionTableName)
	                    || sessionUserId == null
	                    || yonghu.getId() == null
	                    || ((Long)sessionUserId).longValue() != yonghu.getId().longValue()) {
	                return R.error(403, "只能修改自己的资料");
	            }
	        }
	        if(yonghu.getMima() != null && !yonghu.getMima().isEmpty()) {
	        	yonghu.setMima(ENCODER.encode(yonghu.getMima()));
	        }
	        yonghuService.updateById(yonghu);//全部更新
	        return R.ok();
	    }
    

    /**
     * 删除
     */
    @RequestMapping("/delete")
    @RequireAdmin
    public R delete(@RequestBody Long[] ids){
        yonghuService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
    /**
     * 提醒接口
     */
	@RequestMapping("/remind/{columnName}/{type}")
	@RequireAdmin
	public R remindCount(@PathVariable("columnName") String columnName, HttpServletRequest request, 
						 @PathVariable("type") String type,@RequestParam Map<String, Object> map) {
		SqlIdentifierGuard.requireSafeIdentifier(columnName, "提醒列名");
		map.put("column", columnName);
		map.put("type", type);
		
		if(type.equals("2")) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			Calendar c = Calendar.getInstance();
			Date remindStartDate = null;
			Date remindEndDate = null;
			if(map.get("remindstart")!=null) {
				Integer remindStart = Integer.parseInt(map.get("remindstart").toString());
				c.setTime(new Date()); 
				c.add(Calendar.DAY_OF_MONTH,remindStart);
				remindStartDate = c.getTime();
				map.put("remindstart", sdf.format(remindStartDate));
			}
			if(map.get("remindend")!=null) {
				Integer remindEnd = Integer.parseInt(map.get("remindend").toString());
				c.setTime(new Date());
				c.add(Calendar.DAY_OF_MONTH,remindEnd);
				remindEndDate = c.getTime();
				map.put("remindend", sdf.format(remindEndDate));
			}
		}
		
		Wrapper<YonghuEntity> wrapper = new EntityWrapper<YonghuEntity>();
		if(map.get("remindstart")!=null) {
			wrapper.ge(columnName, map.get("remindstart"));
		}
		if(map.get("remindend")!=null) {
			wrapper.le(columnName, map.get("remindend"));
		}


		int count = yonghuService.selectCount(wrapper);
		return R.ok().put("count", count);
	}
	


}
