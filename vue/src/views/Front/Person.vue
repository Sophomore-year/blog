<template>
    <div style="margin-left: 20%;margin-right: 20%;">
        <el-tabs v-model="activeName" class="demo-tabs">
            <el-tab-pane label="个人资料" name="个人资料">
                <!-- 个人资料 -->
                <div class="card">
                    <div style="margin: 10px 0px; text-align: right;">
                        <el-button type="primary" @click="openPasswordDialog">修改密码</el-button>
                    </div>
                    <el-form ref="formRef"  :model="data.form"
                        style="padding-right: 50px; padding-top: 20px">
                        <el-form-item label="头像" label-width="80px">
                        </el-form-item>
                        <div style="width: 100%; display: flex; justify-content: center;margin-bottom: 20px;">
                            <el-upload class="avatar-uploader" action="http://localhost:9091/files/upload"
                                :show-file-list="false" :on-success="handleAvatarSuccess">
                                <img v-if="data.form.avatar" :src="data.form.avatar" class="avatar"
                                    style="width: 200px; height: 200px;border-radius: 50%;" />
                                <el-icon v-else class="avatar-uploader-icon">
                                    <Plus />
                                </el-icon>
                            </el-upload>
                        </div>
                        <el-form-item label="账号" prop="username" label-width="80px">
                            <el-input disabled v-model="data.form.username" autocomplete="off"
                                placeholder="账号"></el-input>
                        </el-form-item>
                        <el-form-item label="名称" prop="name" label-width="80px">
                            <el-input v-model="data.form.name" autocomplete="off" placeholder="名称"></el-input>
                        </el-form-item>
                        <div v-if="data.user.role ==='USER'">
                            <el-form-item label="性别" label-width="80px">
                                <el-radio-group v-model="data.form.sex">
                                    <el-radio value="男" label="男"></el-radio>
                                    <el-radio value="女" label="女"></el-radio>
                                </el-radio-group>
                            </el-form-item>
                            <el-form-item label="年龄" label-width="80px">
                                <el-input-number v-model="data.form.age" :min="18" autocomplete="off"
                                    placeholder="年龄"></el-input-number>
                            </el-form-item>
                            <el-form-item label="个人介绍" label-width="80px">
                                <el-input :rows="3" type="textarea" v-model="data.form.description" autocomplete="off"
                                    placeholder="个人介绍"></el-input>
                            </el-form-item>
                        </div>
                        <div style="text-align: center">
                            <el-button @click="updateUser" type="primary" style="padding: 20px 30px">更新个人信息</el-button>
                        </div>
                    </el-form>
                    <!-- 修改密码 -->
                    <el-dialog v-model="data.passwordFormVisible" title="修改密码" width="500" :close-on-click-modal="false"
                        @closed="handleDialogClosed">
                        <el-form :model="data.passwordForm" :rules="passwordRules" ref="passwordFormRef"
                            style="padding-right: 50px; padding-top: 20px;" label-width="100px">
                            <!-- 旧密码 -->
                            <el-form-item label="旧密码" prop="oldPassword">
                                <el-input v-model="data.passwordForm.oldPassword" type="password" placeholder="请输入旧密码"
                                    show-password />
                            </el-form-item>

                            <!-- 新密码 -->
                            <el-form-item label="新密码" prop="newPassword">
                                <el-input v-model="data.passwordForm.newPassword" type="password"
                                    placeholder="请输入新密码(至少6位)" show-password />
                            </el-form-item>

                            <!-- 确认新密码 -->
                            <el-form-item label="确认新密码" prop="confirmPassword">
                                <el-input v-model="data.passwordForm.confirmPassword" type="password"
                                    placeholder="请再次输入新密码" show-password />
                            </el-form-item>
                        </el-form>

                        <template #footer>
                            <div class="dialog-footer">
                                <el-button @click="data.passwordFormVisible = false">取消</el-button>
                                <el-button type="primary" @click="handleUpdatePassword">确认修改</el-button>
                            </div>
                        </template>
                    </el-dialog>
                </div>
            </el-tab-pane>
            <el-tab-pane v-if="data.user.role==='USER'" label=" 我发表的博客" name="我发表的博客">
                <!-- 我发表的博客 -->
                <div>
                    <div class="card" style="display: flex; padding: 5px; margin-bottom: 5px;">
                        <el-button type="primary" @click="goToNewBlog">发表新博客</el-button>
                    </div>

                    <div class="card">
                        <el-empty v-if="data.total== 0" description="description" />
                        <!-- 博客列表 -->

                        <div style="margin-bottom: 10px; min-height: 100px;">
                            <div v-for="blog in data.blogList" :key="blog.id"
                                style="display: flex; gap: 10px; padding: 15px 0px; border-bottom: 1px solid rgb(221, 221, 221);">
                                <div style="width: 80%;">
                                    <h3 style="margin-bottom: 8px;color: #000;" @click="handleClickToBlogById(blog.id)">
                                        {{blog.title}}</h3>
                                    <div style="color: rgb(136, 136, 136); font-size: 13px; margin-bottom: 8px;">
                                        {{blog.descr}}</div>
                                    <div>
                                        <span><el-icon>
                                                <Calendar />
                                            </el-icon>{{ blog.createTime }}</span>
                                        <div style="margin: 10px 0px; text-align: right;">
                                            <el-button type="danger" :icon="Delete" circle
                                                @click="DeleteBlogById(blog.id)" />
                                        </div>
                                    </div>
                                </div>
                                <div style="width: 20%;">
                                    <img :src="blog.cover" style="width: 150px;height: 90px;border-radius: 10px;">
                                </div>
                            </div>
                        </div>
                        <!-- 分页控件 -->
                        <div style="text-align: center; margin-top: 20px;">
                            <el-pagination background layout="prev, pager, next" :current-page="data.pageNum"
                                :page-size="data.pageSize" :total="data.total" @current-change="handlePageChange">
                            </el-pagination>
                        </div>
                    </div>
                </div>
            </el-tab-pane>
            <!-- <el-tab-pane label="我的收藏" name="我的收藏">
                我的收藏
            </el-tab-pane>
            <el-tab-pane label="我的点赞" name="我的点赞">
                我的点赞
            </el-tab-pane> -->
            <el-tab-pane v-if="data.user.role==='USER'" label="我的评论" name="我的评论">
                <!-- 我的评论 -->
                <div class="card">
                    <el-empty v-if="data.total== 0" description="description" />
                    <div style="margin-bottom: 10px; min-height: 100px;">
                        <div v-for="comments in data.CommentList" :key="comments.id"
                            style="display: flex; gap: 10px; padding: 15px 0px; border-bottom: 1px solid rgb(221, 221, 221);">
                            <div style="width: 80%;">
                                <p style="margin-bottom: 8px;font-size: 18px;font-weight: 700;">{{comments.content}}</p>
                                <span style="font-size: 13px;"><el-icon>
                                        <Calendar />
                                    </el-icon>{{ comments.createTime }}</span>
                                <div style="margin: 10px 0px; text-align: right;">
                                    <el-button type="danger" :icon="Delete" circle
                                        @click="DeleteCommentsById(comments.id)" />
                                </div>
                            </div>
                            <div style="margin: 10px 0px; text-align: right;">
                                <el-button type="primary" plain
                                    @click="handleClickToBlogById(comments.relatedId)">点击查看博客</el-button>
                            </div>
                        </div>
                    </div>
                    <!-- 分页控件 -->
                    <div style="display: flex; justify-content: center; margin-top: 20px;">
                        <el-pagination background layout="prev, pager, next" :current-page="data.pageNum"
                            :page-size="data.pageSize" :total="data.total" @current-change="handlePageChange">
                        </el-pagination>
                    </div>
                </div>
            </el-tab-pane>
        </el-tabs>
    </div>
</template>

<script setup>
    import { ref, reactive } from 'vue'
    import { ElTabs, ElTabPane, ElMessage, ElMessageBox } from 'element-plus'
    import { Delete } from "@element-plus/icons-vue"
    import { Plus } from "@element-plus/icons-vue"
    import { useRouter } from 'vue-router'
    import request from '@/utils/request'

    const activeName = ref('个人资料')
    const data = reactive({
        user: JSON.parse(localStorage.getItem("demo-user")),
        passwordFormVisible: false,
        form: {
            avatar: '',
        },
        blogList: [],
        CommentList: [],
        pageNum: 1,
        pageSize: 5,
        total: 0,

        passwordForm: {
            oldPassword: '',
            newPassword: '',
            confirmPassword: ''
        },
    });
    // const handleClick = (tab, event) => {
    //     console.log(tab, event)
    // }
    const passwordFormRef = ref();

    console.log(data.user)

    const handleChangePassword = () => {
        console.log(data.form.password)
    }
    const formRef = ref()

    const handleAvatarSuccess = (res) => {
        // 检查接口返回是否成功且包含数据
        if (res.code === '200' && res.data) {
            data.form.avatar = res.data; // 假设接口返回的头像URL在 res.data 中
            console.log('头像上传成功,URL:', res.data);
        } else {
            ElMessage.error(`头像上传失败：${res.msg || '未知错误'}`);
        }
    }

    const emit = defineEmits(['updateUser'])

    //修改密码
    const passwordRules = {
        oldPassword: [
            { required: true, message: '请输入旧密码', trigger: 'blur' }
        ],
        newPassword: [
            { required: true, message: '请输入新密码', trigger: 'blur' },
            { min: 2, message: '密码长度至少2位', trigger: 'blur' }
        ],
        confirmPassword: [
            { required: true, message: '请确认新密码', trigger: 'blur' },
            {
                validator: (rule, value, callback) => {
                    if (value !== data.passwordForm.newPassword) {
                        callback(new Error('两次输入的密码不一致'));
                    } else {
                        callback();
                    }
                },
                trigger: 'blur'
            }
        ]
    };
    const openPasswordDialog = () => {
        data.passwordFormVisible = true;
        // 重置表单数据（避免上次输入残留）
        data.passwordForm = { oldPassword: '', newPassword: '', confirmPassword: '' };
        // 清除之前的验证状态
        if (passwordFormRef.value) {
            passwordFormRef.value.resetFields();
        }
    };
    // 处理密码修改提交
    const handleUpdatePassword = () => {
        if (data.form.password == data.passwordForm.oldPassword) {
            data.form.password = data.passwordForm.newPassword
            console.log('密码修改结果:', data.form)
            if (data.user.role === 'USER') {
                request.put('user/update', data.form).then(res => {
                    if (res.code === '200') {
                        ElMessage.success('success')
                        data.passwordFormVisible = false
                        localStorage.removeItem("demo-user");
                        location.href = "/login";
                    } else {
                        ElMessage.error(res.msg)
                    }
                })
            } else {
                request.put('admin/update', data.form).then(res => {
                    if (res.code === '200') {
                        ElMessage.success('success')
                        data.passwordFormVisible = false
                        localStorage.removeItem("demo-user");
                        location.href = "/login";
                    } else {
                        ElMessage.error(res.msg)
                    }
                })
            }
        } else {
            ElMessage.error('原始密码错误')
        }
    };
    const handleDialogClosed = () => {
        if (passwordFormRef.value) {
            passwordFormRef.value.resetFields();
        }
    };

    //个人资料-------------------------------------------------------------------------------------------------------------------------------------------
    const updateUser = () => {
        if (data.user.role === 'USER') {
            request.put('user/update', data.form).then(res => {
                if (res.code === '200') {
                    ElMessage.success('success')
                    localStorage.setItem("demo-user", JSON.stringify(data.form))
                    emit('updateUser')
                } else {
                    ElMessage.error(res.msg)
                }
            })
        } else {
            request.put('admin/update', data.form).then(res => {
                if (res.code === '200') {
                    ElMessage.success('success')

                    localStorage.setItem("demo-user", JSON.stringify(data.form))

                    emit('updateUser')
                } else {
                    ElMessage.error(res.msg)
                }
            })
        }
    }
    if (data.user.role === 'USER') {
        request.get('/user/selectById/' + data.user.id).then(res => {
            data.form = res.data[0]
            console.log('User:', data.form)
        })
    } else {
        data.form = data.user
        console.log(data.form)
    }

    //---------------------------------------------------------------------------------------------------------------------------------------------------------------
    //我发表的博客-----------------------------------------------------------------------------------------------------------------------------------------------------

    const router = useRouter()

    const goToNewBlog = () => {
        router.push('/front/newBlog')
    }
    const loadBlogByUserId = () => {
        request.get('/blog/selectByUserId/' + data.user.id, {
            params: {
                pageNum: data.pageNum,
                pageSize: data.pageSize
            }
        }).then(res => {
            // console.log('res.data:', res.list)
            data.blogList = res.data.list
            data.total = res.data.total
            console.log('data.blogList:', data.blogList)
        })
    }

    const handleClickToBlogById = async (id) => {

        console.log('点击博客 ID:', id);

        // 跳转到搜索结果页，并传递关键词（自动编码）
        router.push({
            path: '/front/blogDetail',  // 目标路由
            query: {
                id: id  // 自动拼接为 ?id=用户输入的内容
            }
        });
    };

    const handlePageChange = (page) => {
        data.pageNum = page;
        loadBlogByUserId()
    }

    loadBlogByUserId()

    const DeleteBlogById = (blogId) => {
        console.log(blogId)
        ElMessageBox.confirm('此操作将永久删除该博客, 是否继续?', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
        }).then(() => {
            request.delete('/blog/deleteById/' + blogId).then(res => {
                if (res.code === '200') {
                    ElMessage.success('博客删除成功')
                    loadBlogByUserId()
                } else {
                    ElMessage.error('博客删除失败: ' + res.message)
                }
            }).catch(e => {
                ElMessage.error('请求失败: ' + e.message)
            })
        })
    }

    //------------------------------------------------------------------------------------------------------------------------------------------------------------------------
    //我的评论

    const flushComment = () => {
        request.get('/comments/selectAllByUserId/' + data.user.id, {
            params: {
                pageNum: data.pageNum,
                pageSize: data.pageSize
            }
        }).then(res => {
            if (res.code === '200') {
                ElMessage.success('success')
                console.log('IN comments res.data:', res.data)
                data.CommentList = res.data.list
                console.log('data.CommentList:', data.CommentList)
            } else {
                ElMessage.error(res.msg)
            }
        })
    }
    flushComment()

    const DeleteCommentsById = (id) => {
        // console.log('commentsId:',id)
        ElMessageBox.confirm('此操作将永久删除该评论, 是否继续?', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
        }).then(() => {
            request.delete('/comments/deleteById/' + id).then(res => {
                if (res.code === '200') {
                    ElMessage.success('评论删除成功')
                    flushComment()
                } else {
                    ElMessage.error('评论删除失败: ' + res.message)
                }
            }).catch(e => {
                ElMessage.error('请求失败: ' + e.message)
            })
        })
    }
</script>

<style>
    .demo-tabs>.el-tabs__content {
        padding: 0;
    }
</style>