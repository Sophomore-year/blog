<template>
    <div class="card" style="margin-right: 20%; margin-left: 20%;">
        <el-form :model="data.blogForm" style="padding-right: 50px;padding-top: 20px;" label-width="80px">
            <el-form-item label="标题" prop="title">
                <el-input v-model="data.blogForm.title" autocomplete="off" placeholder="请输入标题" />
            </el-form-item>
            <el-form-item label="封面" label-width="80px">
                <el-upload action="http://localhost:9091/files/upload" list-type="picture"
                    :on-success="handleCoverSuccess">
                    <el-button type="primary">上传封面</el-button>
                </el-upload>
            </el-form-item>
            <el-form-item label="分类" prop="categoryName">
                <el-select style="width: 100%" v-model="data.blogForm.categoryId" placeholder="请选择分类">
                    <el-option v-for="item in data.categoryList" :key="item.id" :label="item.name"
                        :value="item.id"></el-option>
                </el-select>
            </el-form-item>

            <el-form-item label="简介" prop="descr">
                <el-input v-model="data.blogForm.descr" autocomplete="off" placeholder="请输入简介" />
            </el-form-item>
            <el-form-item label="内容" prop="content">
                <div style="border: 1px solid #ccc">
                    <Toolbar style="border-bottom: 1px solid #ccc" :editor="editorRef" :defaultConfig="toolbarConfig"
                        :mode="mode" />
                    <Editor style="height: 500px; overflow-y: hidden;" v-model="data.blogForm.content"
                        :defaultConfig="editorConfig" :mode="mode" @onCreated="handleCreated" />
                </div>
            </el-form-item>
        </el-form>
        <div style=" display: flex; justify-content: center;">
            <el-button @click="Back">取 消</el-button>
            <el-button type="primary" @click="Submit">保存</el-button>
        </div>
    </div>

</template>

<script setup>
    import request from '@/utils/request'
    import { reactive } from 'vue'
    import { useRouter } from 'vue-router'
    import { ElMessage, ElMessageBox } from 'element-plus'
    import '@wangeditor/editor/dist/css/style.css'
    import { onBeforeUnmount, ref, shallowRef, onMounted } from 'vue'
    import { Editor, Toolbar } from '@wangeditor/editor-for-vue'

    //初始化
    const baseUrl = 'http://localhost:9091'
    const editorRef = shallowRef()
    const toolbarConfig = {}
    const mode = 'default'
    const editorConfig = { MENU_CONF: {} }

    editorConfig.MENU_CONF['uploadImage'] = {
        server: baseUrl + '/files/wang/upload',
        fieldName: 'file'
    }

    onBeforeUnmount(() => {
        const editor = editorRef.value
        if (editor == null) return
        editor.destroy()
    })

    const handleCreated = (editor) => {
        editorRef.value = editor
    }

    const handleCoverSuccess = (res) => {
        console.log(res.data)
        data.blogForm.cover = res.data
    }
    //-----------------------------------------------------
    const data = reactive({
        user: JSON.parse(localStorage.getItem("demo-user")),
        blogForm: {},
        categoryList: []
    })



    request.get('/bcategory/selectAll').then(res => {
        data.categoryList = res.data
        console.log(data.categoryList)
    }).catch(e => {
        ElMessage.error('加载分类列表失败: ' + e.message)
    })

    const Submit = () => {
        data.blogForm.userId = data.user.id
        console.log(data.blogForm)
        request.post('/blog/add', data.blogForm).then(res => {
            if (res.code === '200') {
                ElMessage.success('博客添加成功')
            } else {
                ElMessage.error('博客添加失败: ' + res.message)
            }
        }).catch(e => {
            ElMessage.error('请求失败: ' + e.message)
        })
        data.blogForm = { 
                title: '', 
                cover: '', 
                categoryId: '', 
                descr: '', 
                content: '' 
            }; 
        setTimeout(() => {
            location.href = "/front/person";
        }, 500)
    }


    const router = useRouter()
    const Back = () => {
        data.blogForm = null;
        router.push('/front/person')
    }
</script>