
package com.controller;

import com.annotation.RequireAdmin;


import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.annotation.IgnoreAuth;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.ConfigEntity;
import com.service.ConfigService;
import com.utils.PageUtils;
import com.utils.R;
import com.utils.ValidatorUtils;

/**
 * 登录相关
 */
@RequestMapping("config")
@RestController
public class ConfigController{

	// 存放在 config 表里的敏感键名：公开列表/详情对非管理员一律剔除
	private static final Set<String> SECRET_CONFIG_NAMES = new HashSet<>(Arrays.asList(
			"baidu_ditu_ak", "APIKey", "SecretKey", "AppID"));

	@Autowired
	private ConfigService configService;

	private boolean isAdmin(HttpServletRequest request) {
		return request != null && request.getSession(false) != null
				&& "管理员".equals(request.getSession(false).getAttribute("role"));
	}

	private void filterSecrets(PageUtils page, HttpServletRequest request) {
		if (page == null || page.getList() == null || isAdmin(request)) {
			return;
		}
		page.getList().removeIf(item -> item instanceof ConfigEntity
				&& SECRET_CONFIG_NAMES.contains(((ConfigEntity) item).getName()));
	}

	/**
     * 列表
     */
    @RequireAdmin
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,ConfigEntity config){
        EntityWrapper<ConfigEntity> ew = new EntityWrapper<ConfigEntity>();
    	PageUtils page = configService.queryPage(params);
        return R.ok().put("data", page);
    }
    
	/**
     * 列表
     */
    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,ConfigEntity config,HttpServletRequest request){
        EntityWrapper<ConfigEntity> ew = new EntityWrapper<ConfigEntity>();
    	PageUtils page = configService.queryPage(params);
        // 首页轮播图等功能需要匿名读配置，但密钥行只能给管理员看
        filterSecrets(page, request);
        return R.ok().put("data", page);
    }

    /**
     * 信息
     */
    @RequireAdmin
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") String id){
        ConfigEntity config = configService.selectById(id);
        return R.ok().put("data", config);
    }
    
    /**
     * 详情
     */
    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") String id,HttpServletRequest request){
        ConfigEntity config = configService.selectById(id);
        if (config != null && !isAdmin(request) && SECRET_CONFIG_NAMES.contains(config.getName())) {
            return R.error(403, "无权查看该配置");
        }
        return R.ok().put("data", config);
    }
    
    /**
     * 根据name获取信息
     */
    @RequireAdmin
    @RequestMapping("/info")
    public R infoByName(@RequestParam String name){
        ConfigEntity config = configService.selectOne(new EntityWrapper<ConfigEntity>().eq("name", name));
        return R.ok().put("data", config);
    }
    
    /**
     * 保存
     */
    @RequireAdmin
    @PostMapping("/save")
    public R save(@RequestBody ConfigEntity config){
    	ValidatorUtils.validateEntity(config);
    	configService.insert(config);
        return R.ok();
    }

    /**
     * 修改
     */
    @RequireAdmin
    @RequestMapping("/update")
    public R update(@RequestBody ConfigEntity config){
//        ValidatorUtils.validateEntity(config);
        configService.updateById(config);//全部更新
        return R.ok();
    }

    /**
     * 删除
     */
    @RequireAdmin
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids){
    	configService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
}
