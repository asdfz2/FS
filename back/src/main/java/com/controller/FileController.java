package com.controller;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import org.apache.commons.io.FileUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ResourceUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.entity.EIException;
import com.utils.R;

/**
 * 上传文件映射表
 */
@RestController
@RequestMapping("file")
@SuppressWarnings({"unchecked","rawtypes"})
public class FileController{
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FileController.class);

	// 前台与后台均只上传图片；白名单只留图片，svg（可携带脚本）与文档/压缩包一律不收
	private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(Arrays.asList(
	        "jpg", "jpeg", "png", "gif", "bmp", "webp"
	));

	// 按魔数核对真实内容与扩展名是否一致（包内可见，供单测）
	static boolean matchesImageMagic(String ext, byte[] header) {
		if (header == null || header.length < 4) {
			return false;
		}
		switch (ext) {
			case "jpg":
			case "jpeg":
				return (header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF;
			case "png":
				return header.length >= 8
						&& (header[0] & 0xFF) == 0x89 && header[1] == 'P' && header[2] == 'N' && header[3] == 'G';
			case "gif":
				return header[0] == 'G' && header[1] == 'I' && header[2] == 'F' && header[3] == '8';
			case "bmp":
				return header[0] == 'B' && header[1] == 'M';
			case "webp":
				return header.length >= 12
						&& header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
						&& header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P';
			default:
				return false;
		}
	}
	
	/**
	 * 上传文件
	 */
	@RequestMapping("/upload")
	public R upload(@RequestParam("file") MultipartFile file) throws Exception {
		if (file.isEmpty()) {
			throw new EIException("上传文件不能为空");
		}
		String originalName = file.getOriginalFilename();
		if (originalName == null || !originalName.contains(".")) {
			return R.error("文件名不合法");
		}
		String fileExt = originalName.substring(originalName.lastIndexOf(".")+1).toLowerCase();
		if (!ALLOWED_EXTENSIONS.contains(fileExt)) {
			return R.error("不支持的文件类型: " + fileExt);
		}
		// 扩展名可伪造：再按魔数核对真实内容
		byte[] header = new byte[12];
		int read;
		try (java.io.InputStream in = file.getInputStream()) {
			read = in.read(header);
		}
		if (read < 4 || !matchesImageMagic(fileExt, header)) {
			return R.error("文件内容与类型不符");
		}
		File path = new File(ResourceUtils.getURL("classpath:static").getPath());
		if(!path.exists()) {
		    path = new File("");
		}
		File upload = new File(path.getAbsolutePath(),"/upload/");
		if(!upload.exists()) {
		    upload.mkdirs();
		}
		String fileName = new Date().getTime()+"."+fileExt;
		File dest = new File(upload.getAbsolutePath()+"/"+fileName);
		file.transferTo(dest);
		return R.ok().put("file", fileName);
	}
	
	/**
	 * 下载文件
	 */
	@RequestMapping("/download")
	public ResponseEntity<byte[]> download(@RequestParam String fileName) {
		try {
			// 先按简单文件名做白名单校验，彻底拒绝 ../、绝对路径、URL 编码穿越
			if (fileName == null || !fileName.matches("^[A-Za-z0-9._-]{1,255}$")
					|| ".".equals(fileName) || "..".equals(fileName)) {
				return new ResponseEntity<byte[]>(HttpStatus.BAD_REQUEST);
			}
			File path = new File(ResourceUtils.getURL("classpath:static").getPath());
			if (!path.exists()) {
			    path = new File("");
			}
			File upload = new File(path.getAbsolutePath(), "/upload/");
			File file = new File(upload, fileName);

			// 双保险：规范化后的绝对路径必须仍落在 upload 目录内
			String uploadCanonical = upload.getCanonicalPath();
			String fileCanonical = file.getCanonicalPath();
			if (!fileCanonical.startsWith(uploadCanonical + File.separator)) {
				return new ResponseEntity<byte[]>(HttpStatus.BAD_REQUEST);
			}
			if (file.exists() && file.isFile()) {
				HttpHeaders headers = new HttpHeaders();
			    headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
			    headers.setContentDispositionFormData("attachment", fileName);
			    return new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers, HttpStatus.OK);
			}
		} catch (IOException e) {
			log.warn("操作失败", e);
		}
		return new ResponseEntity<byte[]>(HttpStatus.NOT_FOUND);
	}
	
}
