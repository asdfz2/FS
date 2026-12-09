<template>
  <div>
    <!-- 上传文件组件 -->
    <el-upload
      ref="upload"
      :action="getActionUrl"
      list-type="picture-card"
      :multiple="multiple"
      :limit="limit"
      :headers="myHeaders"
      :file-list="fileList"
      :on-exceed="handleExceed"
      :on-preview="handleUploadPreview"
      :on-remove="handleRemove"
      :on-success="handleUploadSuccess"
      :on-error="handleUploadErr"
      :before-upload="handleBeforeUpload"
    >
      <i class="el-icon-plus"></i>
      <template #tip>
        <div class="el-upload__tip" style="color:#838fa1;">{{tip}}</div>
      </template>
    </el-upload>
    <el-dialog :visible="dialogVisible" @update:visible="dialogVisible = $event" append-to-body>
      <img width="100%" :src="dialogImageUrl" alt>
    </el-dialog>
  </div>
</template>
<script>
import storage from "@/utils/storage";
import { resolveApiUrl } from "@/utils/api-base";
import { resolveUploadUrl } from "@/utils/utils";
export default {
  data() {
    return {
      // 查看大图
      dialogVisible: false,
      // 查看大图
      dialogImageUrl: "",
      // 组件渲染图片的数组字段，有特殊格式要求
      fileList: [],
      fileUrlList: [],
      myHeaders:{}
    };
  },
  props: ["tip", "action", "limit", "multiple", "fileUrls"],
  mounted() {
    this.init();
    this.myHeaders= {
      'Token':storage.get("Token")
    }
  },
  watch: {
    fileUrls: function() {
      //   console.log("new: %s, old: %s", val, oldVal);
      this.init();
    }
  },
  computed: {
    // 计算属性的 getter
    getActionUrl: function() {
      return resolveApiUrl(`/api/${this.action}`);
    }
  },
  methods: {
    // 初始化
    init() {
      //   console.log(this.fileUrls);
      if (this.fileUrls) {
        this.fileUrlList = this.fileUrls.split(",");
        let fileArray = [];
        this.fileUrlList.forEach(function(item, index) {
          var url = item;
          var name = index;
          var file = {
            name: name,
            url: url
          };
          fileArray.push(file);
        });
        this.setFileList(fileArray);
      }
    },
    handleBeforeUpload(file) {
      const allowed = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
      if (file.type && !allowed.includes(file.type)) {
        this.$message.error('只支持 JPG / PNG / GIF / WebP 图片')
        return false
      }
      if (file.size > 5 * 1024 * 1024) {
        this.$message.error('图片大小不能超过 5MB')
        return false
      }
      return true
    },
    // 上传文件成功后执行
    handleUploadSuccess(res, ...args) {
      const fileList = args[1]
      if (res && res.code === 0) {
        fileList[fileList.length - 1]["url"] =
          resolveUploadUrl(`upload/${res.file}`);
        this.setFileList(fileList);
        this.$emit("change", this.fileUrlList.join(","));
      } else {
        this.$message.error(res.msg);
      }
    },
    // 图片上传失败
    handleUploadErr() {
      this.$message.error("文件上传失败");
    },
    // 移除图片
    handleRemove(...args) {
      const fileList = args[1]
      this.setFileList(fileList);
      this.$emit("change", this.fileUrlList.join(","));
    },
    // 查看大图
    handleUploadPreview(file) {
      this.dialogImageUrl = file.url;
      this.dialogVisible = true;
    },
    // 限制图片数量
    handleExceed() {
      this.$message.warning(`最多上传${this.limit}张图片`);
    },
    // 重新对fileList进行赋值
    setFileList(fileList) {
      var fileArray = [];
      var fileUrlArray = [];
      // 后端静态资源映射不接受 URL query 里的 token；
      // 把 token 拼进图片 URL 会泄露到浏览器历史、代理日志和 Referer，直接去掉。
      fileList.forEach(function(item) {
        var url = item.url.split("?")[0];
        var name = item.name;
        var file = {
          name: name,
          url: url
        };
        fileArray.push(file);
        fileUrlArray.push(url);
      });
      this.fileList = fileArray;
      this.fileUrlList = fileUrlArray;
    }
  }
};
</script>
<style lang="scss" scoped>
</style>
