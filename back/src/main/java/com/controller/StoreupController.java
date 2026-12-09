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

import com.entity.StoreupEntity;
import com.entity.view.StoreupView;

import com.service.StoreupService;
import com.service.TokenService;
import com.utils.PageUtils;
import com.utils.R;
import com.utils.SqlIdentifierGuard;
import com.utils.MPUtil;
import com.utils.CommonUtil;


/**
 * 收藏表
 * 后端接口
 * @author 
 * @email 
 * @date 2021-03-12 20:57:00
 */
@RestController
@RequestMapping("/storeup")
public class StoreupController {
    @Autowired
    private StoreupService storeupService;
    


    /**
     * 后端列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,StoreupEntity storeup,
		HttpServletRequest request){
    	if(!request.getSession().getAttribute("role").toString().equals("管理员")) {
    		storeup.setUserid((Long)request.getSession().getAttribute("userId"));
    	}
        EntityWrapper<StoreupEntity> ew = new EntityWrapper<StoreupEntity>();
		PageUtils page = storeupService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, storeup), params), params));

        return R.ok().put("data", page);
    }
    
    /**
     * 前端列表
     */
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,StoreupEntity storeup, HttpServletRequest request){
    	if(!request.getSession().getAttribute("role").toString().equals("管理员")) {
    		storeup.setUserid((Long)request.getSession().getAttribute("userId"));
    	}
        EntityWrapper<StoreupEntity> ew = new EntityWrapper<StoreupEntity>();
		PageUtils page = storeupService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, storeup), params), params));
        return R.ok().put("data", page);
    }

	/**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( StoreupEntity storeup){
       	EntityWrapper<StoreupEntity> ew = new EntityWrapper<StoreupEntity>();
      	ew.allEq(MPUtil.allEQMapPre( storeup, "storeup")); 
        return R.ok().put("data", storeupService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(StoreupEntity storeup){
        EntityWrapper< StoreupEntity> ew = new EntityWrapper< StoreupEntity>();
 		ew.allEq(MPUtil.allEQMapPre( storeup, "storeup")); 
		StoreupView storeupView =  storeupService.selectView(ew);
		return R.ok("查询收藏表成功").put("data", storeupView);
    }
	
    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id, HttpServletRequest request){
        StoreupEntity record = storeupService.selectById(id);
        Object currentUserId = request.getSession().getAttribute("userId");
        boolean isAdmin = "管理员".equals(request.getSession().getAttribute("role"));
        if(!isAdmin && (currentUserId == null || record == null
                || record.getUserid() == null || !currentUserId.equals(record.getUserid()))) {
            return R.error(403, "无权访问此收藏记录");
        }
        return R.ok().put("data", record);
    }

    /**
     * 前端详情
     */
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id, HttpServletRequest request){
        StoreupEntity record = storeupService.selectById(id);
        Object currentUserId = request.getSession().getAttribute("userId");
        boolean isAdmin = "管理员".equals(request.getSession().getAttribute("role"));
        if(!isAdmin && (currentUserId == null || record == null
                || record.getUserid() == null || !currentUserId.equals(record.getUserid()))) {
            return R.error(403, "无权访问此收藏记录");
        }
        return R.ok().put("data", record);
    }
    



    /**
     * 后端保存
     */
    @RequestMapping("/save")
    public R save(@RequestBody StoreupEntity storeup, HttpServletRequest request){
    	//ValidatorUtils.validateEntity(storeup);
    	storeup.setUserid((Long)request.getSession().getAttribute("userId"));
        return insertStoreupOnce(storeup);
    }
    
    /**
     * 前端保存
     */
    @RequestMapping("/add")
    public R add(@RequestBody StoreupEntity storeup, HttpServletRequest request){
    	//ValidatorUtils.validateEntity(storeup);
    	storeup.setUserid((Long)request.getSession().getAttribute("userId"));
        return insertStoreupOnce(storeup);
    }

    // 收藏防重：先按 (userid, refid, tablename) 查存，命中直接幂等返回原 id；
    // 并发下由唯一键兜底，DuplicateKey 后回查原记录返回其 id（前端取消收藏要用这个 id）
    private R insertStoreupOnce(StoreupEntity storeup) {
        ValidatorUtils.validateEntity(storeup);
        StoreupEntity existing = storeupService.selectOne(new EntityWrapper<StoreupEntity>()
                .eq("userid", storeup.getUserid())
                .eq("refid", storeup.getRefid())
                .eq("tablename", storeup.getTablename()));
        if (existing != null) {
            return R.ok().put("data", existing.getId());
        }
        storeup.setId(new Date().getTime() + new Double(Math.floor(Math.random() * 1000)).longValue());
        try {
            storeupService.insert(storeup);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            StoreupEntity raced = storeupService.selectOne(new EntityWrapper<StoreupEntity>()
                    .eq("userid", storeup.getUserid())
                    .eq("refid", storeup.getRefid())
                    .eq("tablename", storeup.getTablename()));
            if (raced != null) {
                return R.ok().put("data", raced.getId());
            }
            throw e;
        }
        return R.ok().put("data", storeup.getId());
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    public R update(@RequestBody StoreupEntity storeup, HttpServletRequest request){
        StoreupEntity record = storeupService.selectById(storeup.getId());
        Object currentUserId = request.getSession().getAttribute("userId");
        boolean isAdmin = "管理员".equals(request.getSession().getAttribute("role"));
        if(!isAdmin && (currentUserId == null || record == null
                || record.getUserid() == null || !currentUserId.equals(record.getUserid()))) {
            return R.error(403, "无权访问此收藏记录");
        }
        storeupService.updateById(storeup);
        return R.ok();
    }
    

    /**
     * 删除
     */
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids, HttpServletRequest request){
        Object currentUserId = request.getSession().getAttribute("userId");
        boolean isAdmin = "管理员".equals(request.getSession().getAttribute("role"));
        if(!isAdmin) {
            for(Long id : ids) {
                StoreupEntity record = storeupService.selectById(id);
                if(currentUserId == null || record == null || record.getUserid() == null
                        || !currentUserId.equals(record.getUserid())) {
                    return R.error(403, "无权删除此收藏记录");
                }
            }
        }
        storeupService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
    /**
     * 提醒接口
     */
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
		
		Wrapper<StoreupEntity> wrapper = new EntityWrapper<StoreupEntity>();
		if(map.get("remindstart")!=null) {
			wrapper.ge(columnName, map.get("remindstart"));
		}
		if(map.get("remindend")!=null) {
			wrapper.le(columnName, map.get("remindend"));
		}
		if(!request.getSession().getAttribute("role").toString().equals("管理员")) {
    		wrapper.eq("userid", (Long)request.getSession().getAttribute("userId"));
    	}


		int count = storeupService.selectCount(wrapper);
		return R.ok().put("count", count);
	}
	


}
