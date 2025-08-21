<template>
    <div>
        <div class="search">
            <el-input v-model="data.title" placeholder="请输入标题"
                style="width: 200px; margin-left: 5px;margin-right: 15px;height: 32px">
            </el-input>
            <el-button type="primary" @click="load">查 询</el-button>
            <el-button type="warning" @click="reset">重 置</el-button>
        </div>

        <div class="operation">
            <el-button type="primary" @click="handleAdd">新 增</el-button>
            <el-button type="warning" @click="delBatch">批量删除</el-button>

        </div>

        <div class="table">
            <el-table :data="data.BlogList" stripe @selection-change="handleSelectionChange">
                <el-table-column type="selection" width="50" />
                <el-table-column label="序号" prop="id" show-overflow-tooltip />
                <el-table-column label="标题" prop="title" show-overflow-tooltip />
                <el-table-column label="简介" prop="descr" show-overflow-tooltip />
                <el-table-column label="内容" prop="content" show-overflow-tooltip>
                    <template #default="scope">
                        <el-button type="primary" @click="view(scope.row.content)">查看内容</el-button>
                    </template>
                </el-table-column>
                <el-table-column v-if="false" label="分类ID" prop="categoryId" />
                <el-table-column label="分类名" prop="categoryName" show-overflow-tooltip />
                <el-table-column label="封面">
                    <template #default="scope">
                        <el-image 
                            v-if="scope.row.cover" :src="scope.row.cover" :preview-src-list=[scope.row.cover]
                            preview-teleported style="display: block; width: 100px; height: 60px;" />
                    </template>
                </el-table-column>
                <el-table-column v-if="false" label="用户ID" prop="userId" show-overflow-tooltip />
                <el-table-column label="发布人" prop="userName" />
                <el-table-column label="发布日期" prop="createTime" />
                <el-table-column label="浏览量" prop="readCount" show-overflow-tooltip />
                <el-table-column label="操作">
                    <template #default="scope">
                        <el-button type="primary" :icon="Edit" circle @click="handleUpdate(scope.row)"></el-button>
                        <el-button type="danger" :icon="Delete" circle @click="handleDelete(scope.row.id)"></el-button>
                    </template>
                </el-table-column>
            </el-table>
            <div class="pagination">
                <el-pagination @current-change="load" @size-change="load" v-model:current-page="data.pageNum"
                    v-model:page-size="data.pageSize" :page-size="[5,10,15,20]" background
                    layout="total, sizes, prev, pager, next, jumper" :total="data.total" />
            </div>
        </div>

        <el-dialog v-model="data.formVisible" title="Blog信息" width="50%">
            <el-form :model="data.form" style="padding-right: 50px;padding-top: 20px;" label-width="80px">
                <el-form-item label="标题" prop="title">
                    <el-input v-model="data.form.title" autocomplete="off" placeholder="请输入标题" />
                </el-form-item>
                <el-form-item label="封面" label-width="80px">
                    <el-upload action="http://localhost:9091/files/upload" list-type="picture"
                        :on-success="handleCoverSuccess">
                        <el-button type="primary">上传封面</el-button>
                    </el-upload>
                </el-form-item>
                <el-form-item label="分类" prop="categoryName">
                    <el-select style="width: 100%" v-model="data.form.categoryId" placeholder="请选择分类">
                        <el-option v-for="item in data.categoryList" :key="item.id" :label="item.name"
                            :value="item.id"></el-option>
                    </el-select>
                </el-form-item>

                <el-form-item label="简介" prop="descr">
                    <el-input v-model="data.form.descr" autocomplete="off" placeholder="请输入简介" />
                </el-form-item>
                <el-form-item label="内容" prop="content">
                    <div style="border: 1px solid #ccc">
                        <Toolbar style="border-bottom: 1px solid #ccc" :editor="editorRef"
                            :defaultConfig="toolbarConfig" :mode="mode" />
                        <Editor style="height: 500px; overflow-y: hidden;" v-model="data.form.content"
                            :defaultConfig="editorConfig" :mode="mode" @onCreated="handleCreated" />
                    </div>
                </el-form-item>
                <el-form-item label="发布人">
                    <el-select style="width: 100%" v-model="data.form.userId">
                        <el-option v-for="item in data.userList" :key="item.id" :label="item.id+item.name"
                            :value="item.id"></el-option>
                    </el-select>
                </el-form-item>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="data.formVisible = false">取 消</el-button>
                    <el-button type="primary" @click="save">保存</el-button>
                </div>
            </template>
        </el-dialog>


        <el-dialog v-model="data.viewVisible" title="查看内容" width="50%">
            <div v-html="data.content" style="padding: 20px; overflow-y: auto; max-height: 500px;"></div>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="data.viewVisible = false">关 闭</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
    import request from '@/utils/request'
    import { Edit, Delete } from '@element-plus/icons-vue'
    import { reactive } from 'vue'
    import { ElMessage, ElMessageBox } from 'element-plus'
    import '@wangeditor/editor/dist/css/style.css'
    import { onBeforeUnmount, ref, shallowRef, onMounted } from 'vue'
    import { Editor, Toolbar } from '@wangeditor/editor-for-vue'

    const data = reactive({
        title: null,
        BlogList: [],
        userList: [],
        categoryList: [],
        pageNum: 1,
        pageSize: 5,
        total: 0,
        formVisible: false,
        form: {},
        ids: [],
        viewVisible: false,
    })

    request.get('/user/selectAll').then(res => {
        data.userList = res.data
    }).catch(e => {
        ElMessage.error('加载用户列表失败: ' + e.message)
    })

    request.get('/bcategory/selectAll').then(res => {
        data.categoryList = res.data
    }).catch(e => {
        ElMessage.error('加载分类列表失败: ' + e.message)
    })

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
        data.form.cover = res.data
    }


    const view = (content) => {
        data.content = content
        data.viewVisible = true
    }



    const load = () => {
        request.get('/blog/selectPage', {
            params: {
                pageNum: data.pageNum,
                pageSize: data.pageSize,
                title: data.title
            }
        }).then(res => {
            // console.log('API 返回数据:', res.data.list)
            data.BlogList = res.data.list
            data.total = res.data.total
        }).catch(e => {
            ElMessage.error('加载数据失败: ' + e.message)
        })
    }
    load()

    const reset = () => {
        data.title = null
        load()
    }

    const handleAdd = () => {
        data.formVisible = true
        data.form = {}
        load()
    }

    const save = () => {
        data.form.id ? update() : add()
    }

    const add = () => {
        console.log('添加博客:', data.form)
        request.post('/blog/add', data.form).then(res => {
            if (res.code === '200') {
                ElMessage.success('博客添加成功')
                data.formVisible = false
                load()
            } else {
                ElMessage.error('博客添加失败: ' + res.message)
            }
        }).catch(e => {
            ElMessage.error('请求失败: ' + e.message)
        })
        data.form=null
    }

    const update = () => {
        console.log('更新博客:', data.form)
        request.put('/blog/updateById', data.form).then(res => {
            if (res.code == '200') {
                ElMessage.success('博客修改成功')
                data.formVisible = false
                load()
            } else {
                ElMessage.error('博客修改失败: ' + res.message)
            }
        }).catch(e => {
            ElMessage.error('请求失败: ' + e.message)
        })
        data.form=null
    }


    const handleUpdate = (row) => {
        data.formVisible = true
        data.form = JSON.parse(JSON.stringify(row))
        console.log('编辑博客:', data.form)
    }

    const handleDelete = (id) => {
        ElMessageBox.confirm('此操作将永久删除该博客, 是否继续?', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
        }).then(() => {
            request.delete('/blog/deleteById/' + id).then(res => {
                if (res.code === '200') {
                    ElMessage.success('用户删除成功')
                    load()
                } else {
                    ElMessage.error('用户删除失败: ' + res.message)
                }
            }).catch(e => {
                ElMessage.error('请求失败: ' + e.message)
            })
        })
    }

    const handleSelectionChange = (rows) => {
        console.log(rows)
        // 将选中的行的id存入data.ids
        data.ids = rows.map(row => row.id)
    }

    const delBatch = () => {
        if (data.ids.length === 0) {
            ElMessage.warning('请至少选择一条博客')
            return
        }
        ElMessageBox.confirm('此操作将永久删除选中的博客, 是否继续?', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
        }).then(() => {
            request.delete('/blog/deleteBatch', { data: data.ids }).then(res => {
                if (res.code === '200') {
                    ElMessage.success('博客删除成功')
                    load()
                } else {
                    ElMessage.error('博客删除失败: ' + res.message)
                }
            }).catch(e => {
                ElMessage.error('请求失败: ' + e.message)
            })
        }).catch(() => {
            ElMessage.info('已取消删除')
        })
    }
</script>

<style scoped>
    .search {
        margin-bottom: 5px;
        background-color: white;
        padding: 8px;
        border-radius: 5px;
        box-shadow: 0 0 6px rgba(0, 0, 0, 0.12);
    }

    .operation {
        margin-bottom: 5px;
        background-color: white;
        padding: 10px;
        border-radius: 5px;
        box-shadow: 0 0 6px rgba(0, 0, 0, 0.12);
    }

    .table {
        margin-bottom: 5px;
        background-color: white;
        padding: 10px;
        border-radius: 5px;
        box-shadow: 0 0 6px rgba(0, 0, 0, 0.12);
    }

    .pagination {
        margin-top: 10px;
        text-align: right;
    }
</style>