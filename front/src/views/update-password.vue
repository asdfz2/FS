<template>
  <FormPage
    eyebrow="ACCOUNT"
    title="修改密码"
    lead="定期更换密码可以让账号更安全。"
    :submitting="submitting"
    submit-text="保存"
    @submit="onUpdateHandler"
    @cancel="goBack"
  >
    <el-form class="pwd-form" ref="ruleForm" :rules="rules" :model="ruleForm" label-width="100px">
      <el-form-item label="原密码" prop="password">
        <el-input
          v-model="ruleForm.password"
          type="password"
          show-password
          autocomplete="current-password"
          placeholder="请输入当前密码"
        ></el-input>
      </el-form-item>
      <el-form-item label="新密码" prop="newpassword">
        <el-input
          v-model="ruleForm.newpassword"
          type="password"
          show-password
          autocomplete="new-password"
          placeholder="请输入新密码"
        ></el-input>
      </el-form-item>
      <el-form-item label="确认密码" prop="repassword">
        <el-input
          v-model="ruleForm.repassword"
          type="password"
          show-password
          autocomplete="new-password"
          placeholder="请再次输入新密码"
        ></el-input>
      </el-form-item>
    </el-form>
  </FormPage>
</template>
<script>
import FormPage from '@/components/ui/FormPage.vue'
export default {
  components: { FormPage },
  data() {
    return {
      submitting: false,
      ruleForm: {},
      user: {},
      rules: {
        password: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
        newpassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }],
        repassword: [{ required: true, message: '请再次输入新密码', trigger: 'blur' }],
      },
    }
  },
  mounted() {
    this.$http({
      url: `${this.$storage.get('sessionTable')}/session`,
      method: 'get',
    }).then(({ data }) => {
      if (data && data.code === 0) {
        this.user = data.data
      } else {
        this.$message.error(data.msg)
      }
    })
  },
  methods: {
    goBack() {
      this.$router.go(-1)
    },
    async onUpdateHandler() {
      const valid = await new Promise((resolve) => this.$refs['ruleForm'].validate(resolve))
      if (!valid) return
      if (this.ruleForm.newpassword !== this.ruleForm.repassword) {
        this.$message.error('两次密码输入不一致')
        return
      }
      this.submitting = true
      try {
        const sessionTable = this.$storage.get('sessionTable')
        const username = encodeURIComponent(this.user.yonghuming || this.user.username || '')
        const password = encodeURIComponent(this.ruleForm.password)
        // 原密码交给后端用 BCrypt 校验；前端拿明文和哈希做 !== 比较永远不相等
        const { data: auth } = await this.$http({
          url: `${sessionTable}/login?username=${username}&password=${password}`,
          method: 'post',
        })
        if (!auth || auth.code !== 0) {
          this.$message.error(auth ? auth.msg : '原密码错误')
          return
        }
        // 只提交 id + 新密码，避免把整个用户对象（含 role 等字段）回写
        const { data } = await this.$http({
          url: `${sessionTable}/update`,
          method: 'post',
          data: { id: this.user.id, mima: this.ruleForm.newpassword },
        })
        if (data && data.code === 0) {
          this.$message.success('修改成功，下次登录生效')
        } else {
          this.$message.error(data ? data.msg : '修改失败')
        }
      } catch {
        this.$message.error('服务暂时不可用')
      } finally {
        this.submitting = false
      }
    },
  },
}
</script>
<style lang="scss" scoped>
.pwd-form {
  background: transparent;
  border: 0;
  padding: 0;
  :deep(.el-form-item) {
    max-width: 480px;
  }
}
</style>
