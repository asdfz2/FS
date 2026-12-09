package com.service.impl;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.dao.MeishijianshangVoteDao;
import com.entity.MeishijianshangVoteEntity;
import com.service.MeishijianshangVoteService;

@Service("meishijianshangVoteService")
public class MeishijianshangVoteServiceImpl extends ServiceImpl<MeishijianshangVoteDao, MeishijianshangVoteEntity>
		implements MeishijianshangVoteService {
}
