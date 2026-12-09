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

import com.entity.DefaultuserEntity;
import com.entity.view.DefaultuserView;

import com.service.DefaultuserService;
import com.service.TokenService;
import com.utils.PageUtils;
import com.utils.R;
import com.utils.SqlIdentifierGuard;
import com.utils.MPUtil;
import com.utils.CommonUtil;
import com.utils.LoginGuard;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;


/**
 * 注册用户
 * 后端接口
 * @author 
 * @email 
 * @date 2021-03-12 20:57:00
 */
@RestController
@RequestMapping("/defaultuser")
public class DefaultuserController {
    @Autowired
    private DefaultuserService defaultuserService;
    
	@Autowired
	private TokenService tokenService;
	
	private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

	// 读接口一律不回密码哈希（实体 getter 仍可供登录/更新逻辑使用）
	private static void stripMima(Object item) {
		if (item instanceof DefaultuserEntity) {
			((DefaultuserEntity) item).setMima(null);
		}
	}

	private static void stripMimaFromPage(PageUtils page) {
		if (page != null && page.getList() != null) {
			page.getList().forEach(DefaultuserController::stripMima);
		}
	}

	/**
	 * 登录
	 */
	@IgnoreAuth
	@RequestMapping(value = "/login", method = org.springframework.web.bind.annotation.RequestMethod.POST)
	public R login(@RequestBody Map<String, Object> body, HttpServletRequest request) {
		// 凭据只走请求体，禁止再走 URL query（会进浏览器历史与服务端日志）
		String username = body == null ? null : (body.get("username") == null ? null : body.get("username").toString());
		String password = body == null ? null : (body.get("password") == null ? null : body.get("password").toString());
		if (LoginGuard.isLocked(username, request)) {
			return R.error(429, "登录失败次数过多，请15分钟后再试");
		}
		DefaultuserEntity user = username == null ? null
				: defaultuserService.selectOne(new EntityWrapper<DefaultuserEntity>().eq("username", username));
		if(user==null || password==null || !ENCODER.matches(password, user.getMima())) {
			LoginGuard.recordFailure(username, request);
			return R.error("账号或密码不正确");
		}
		LoginGuard.recordSuccess(username, request);
		
		String token = tokenService.generateToken(user.getId(), username,"defaultuser",  "注册用户" );
		return R.ok().put("token", token).put("role", "注册用户");
	}
	
	/**
     * 注册
     */
	@IgnoreAuth
    @RequestMapping("/register")
    public R register(@RequestBody DefaultuserEntity defaultuser){
    	ValidatorUtils.validateEntity(defaultuser);
    	DefaultuserEntity user = defaultuserService.selectOne(new EntityWrapper<DefaultuserEntity>().eq("username", defaultuser.getUsername()));
		if(user!=null) {
			return R.error("注册用户已存在");
		}
		Long uId = new Date().getTime();
		defaultuser.setId(uId);
		defaultuser.setMima(ENCODER.encode(defaultuser.getMima()));
        defaultuserService.insert(defaultuser);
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
        DefaultuserEntity user = defaultuserService.selectById(id);
        if (user != null) {
            user.setMima(null);
        }
        return R.ok().put("data", user);
    }
    
    /**
     * 密码重置
     */
	@RequireAdmin
	@RequestMapping(value = "/resetPass")
    public R resetPass(String username, HttpServletRequest request){
    	DefaultuserEntity user = defaultuserService.selectOne(new EntityWrapper<DefaultuserEntity>().eq("username", username));
    	if(user==null) {
    		return R.error("账号不存在");
    	}
        String newPass = CommonUtil.getRandomString(12);
        user.setMima(ENCODER.encode(newPass));
        defaultuserService.updateById(user);
        return R.ok("密码已重置").put("newPassword", newPass);
    }


    /**
     * 后端列表
     */
    @RequireAdmin
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,DefaultuserEntity defaultuser,
		HttpServletRequest request){
        EntityWrapper<DefaultuserEntity> ew = new EntityWrapper<DefaultuserEntity>();
		PageUtils page = defaultuserService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, defaultuser), params), params));
		stripMimaFromPage(page);

        return R.ok().put("data", page);
    }
    
    /**
     * 前端列表
     */
    @RequireAdmin
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,DefaultuserEntity defaultuser, HttpServletRequest request){
        EntityWrapper<DefaultuserEntity> ew = new EntityWrapper<DefaultuserEntity>();
		PageUtils page = defaultuserService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, defaultuser), params), params));
		stripMimaFromPage(page);
        return R.ok().put("data", page);
    }

	/**
     * 列表
     */
    @RequireAdmin
    @RequestMapping("/lists")
    public R list( DefaultuserEntity defaultuser){
       	EntityWrapper<DefaultuserEntity> ew = new EntityWrapper<DefaultuserEntity>();
      	ew.allEq(MPUtil.allEQMapPre( defaultuser, "defaultuser"));
        java.util.List<DefaultuserView> views = defaultuserService.selectListView(ew);
        views.forEach(DefaultuserController::stripMima);
        return R.ok().put("data", views);
    }

	 /**
     * 查询
     */
    @RequireAdmin
    @RequestMapping("/query")
    public R query(DefaultuserEntity defaultuser){
        EntityWrapper< DefaultuserEntity> ew = new EntityWrapper< DefaultuserEntity>();
 		ew.allEq(MPUtil.allEQMapPre( defaultuser, "defaultuser")); 
		DefaultuserView defaultuserView =  defaultuserService.selectView(ew);
		stripMima(defaultuserView);
		return R.ok("查询注册用户成功").put("data", defaultuserView);
    }
	
    /**
     * 后端详情
     */
    @RequireAdmin
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        DefaultuserEntity defaultuser = defaultuserService.selectById(id);
        if (defaultuser != null) {
            defaultuser.setMima(null);
        }
        return R.ok().put("data", defaultuser);
    }

    /**
     * 前端详情
     */
    @RequireAdmin
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        DefaultuserEntity defaultuser = defaultuserService.selectById(id);
        if (defaultuser != null) {
            defaultuser.setMima(null);
        }
        return R.ok().put("data", defaultuser);
    }
    



    /**
	     * 后端保存
	     */
	    @RequireAdmin
	    @RequestMapping("/save")
	    public R save(@RequestBody DefaultuserEntity defaultuser, HttpServletRequest request){
	    	ValidatorUtils.validateEntity(defaultuser);
	    	defaultuser.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
	    	DefaultuserEntity user = defaultuserService.selectOne(new EntityWrapper<DefaultuserEntity>().eq("username", defaultuser.getUsername()));
			if(user!=null) {
				return R.error("用户已存在");
			}
			defaultuser.setId(new Date().getTime());
			if(defaultuser.getMima() != null && !defaultuser.getMima().isEmpty()) {
				defaultuser.setMima(ENCODER.encode(defaultuser.getMima()));
			}
	        defaultuserService.insert(defaultuser);
	        return R.ok();
	    }
	    
	    /**
	     * 前端保存
	     */
	    @RequireAdmin
	    @RequestMapping("/add")
	    public R add(@RequestBody DefaultuserEntity defaultuser, HttpServletRequest request){
	    	ValidatorUtils.validateEntity(defaultuser);
	    	defaultuser.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
	    	DefaultuserEntity user = defaultuserService.selectOne(new EntityWrapper<DefaultuserEntity>().eq("username", defaultuser.getUsername()));
			if(user!=null) {
				return R.error("用户已存在");
			}
			defaultuser.setId(new Date().getTime());
			if(defaultuser.getMima() != null && !defaultuser.getMima().isEmpty()) {
				defaultuser.setMima(ENCODER.encode(defaultuser.getMima()));
			}
	        defaultuserService.insert(defaultuser);
	        return R.ok();
	    }
	
	    /**
	     * 修改
	     */
	    @RequestMapping("/update")
	    public R update(@RequestBody DefaultuserEntity defaultuser, HttpServletRequest request){
        String role = (String)request.getSession().getAttribute("role");
        if(!"管理员".equals(role)) {
            Object sessionTable = request.getSession().getAttribute("tableName");
            Object sessionUserId = request.getSession().getAttribute("userId");
            if(!"defaultuser".equals(sessionTable)
                    || sessionUserId == null
                    || defaultuser.getId() == null
                    || ((Long)sessionUserId).longValue() != defaultuser.getId().longValue()) {
                return R.error(403, "只能修改自己的资料");
            }
        }
	        //ValidatorUtils.validateEntity(defaultuser);
	        if(defaultuser.getMima() != null && !defaultuser.getMima().isEmpty()) {
	        	defaultuser.setMima(ENCODER.encode(defaultuser.getMima()));
	        }
	        defaultuserService.updateById(defaultuser);//全部更新
	        return R.ok();
	    }
    

    /**
     * 删除
     */
    @RequireAdmin
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids){
        defaultuserService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
    /**
     * 提醒接口
     */
	@RequireAdmin
	@RequestMapping("/remind/{columnName}/{type}")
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
		
		Wrapper<DefaultuserEntity> wrapper = new EntityWrapper<DefaultuserEntity>();
		if(map.get("remindstart")!=null) {
			wrapper.ge(columnName, map.get("remindstart"));
		}
		if(map.get("remindend")!=null) {
			wrapper.le(columnName, map.get("remindend"));
		}


		int count = defaultuserService.selectCount(wrapper);
		return R.ok().put("count", count);
	}
	


}
