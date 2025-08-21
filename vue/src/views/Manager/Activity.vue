<template>
  <div>
    <div class="search">
      <el-input v-model="data.activityName" placeholder="请输入活动名称"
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
      <el-table :data="data.activityList" stripe @selection-change="">
        <el-table-column type="selection" width="50" />
        <el-table-column label="活动名称" prop="activityName" show-overflow-tooltip />
        <el-table-column label="活动简介" prop="activityIntro" show-overflow-tooltip />
        <el-table-column label="内容" prop="content">
          <template #default="scope">
            <el-button type="primary" @click="view(scope.row.content)">查看内容</el-button>
          </template>
        </el-table-column>
        <el-table-column label="封面" prop="coverUrl" show-overflow-tooltip />
        <el-table-column label="开始时间" prop="startTime" />
        <el-table-column label="结束时间" prop="endTime" />
        <el-table-column label="活动形式" prop="activityType" />
        <el-table-column label="活动地址" prop="activityAddress" />
        <el-table-column label="主办方" prop="organizer" show-overflow-tooltip />
        <el-table-column label="浏览量" prop="viewCount" show-overflow-tooltip />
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

    <el-dialog v-model="data.formVisible" title="添加活动" width="50%">
      <el-form :model="data.form" style="padding-right: 50px;padding-top: 20px;" label-width="80px">
        <el-form-item label="活动名称" prop="activityName">
          <el-input v-model="data.form.activityName" autocomplete="off" placeholder="请输入活动名称" />
        </el-form-item>
        <el-form-item label="封面" prop="coverUrl">
          <el-upload action="http://localhost:9091/files/upload" list-type="picture" :on-success="handleCoverSuccess">
            <el-button type="primary">上传封面</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="活动简介" prop="activityIntro">
          <el-input v-model="data.form.activityIntro" autocomplete="off" placeholder="请输入活动简介" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="data.form.startTime" type="datetime" placeholder="请输入开始时间"
            format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" date-format="MMM DD, YYYY"
            time-format="HH:mm" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="data.form.endTime" type="datetime" placeholder="请输入结束时间" format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss" date-format="MMM DD, YYYY" time-format="HH:mm" />
        </el-form-item>
        <el-form-item label="活动形式" prop="activityType">
          <el-select style="width: 100%" v-model="data.form.activityType" placeholder="请选择活动形式">
            <el-option label="线上活动" value="线上活动" />
            <el-option label="线下活动" value="线下活动" />
            <el-option label="混合活动" value="混合活动" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动地址" prop="activityAddress">
          <el-input v-model="data.form.activityAddress" autocomplete="off" placeholder="请输入活动地址" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <div style="border: 1px solid #ccc">
            <Toolbar style="border-bottom: 1px solid #ccc" :editor="editorRef" :defaultConfig="toolbarConfig"
              :mode="mode" />
            <Editor style="height: 500px; overflow-y: hidden;" v-model="data.form.content" :defaultConfig="editorConfig"
              :mode="mode" @onCreated="handleCreated" />
          </div>
        </el-form-item>
        <el-form-item label="主办方" prop="organizer">
          <el-input v-model="data.form.organizer" autocomplete="off" placeholder="请输入开始时间" />
        </el-form-item>
        <el-form-item label="浏览量" prop="viewCount">
          <el-input v-model="data.form.viewCount" autocomplete="off" placeholder="请输入开始时间" />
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
    activityName: null,
    activityList: [],
    pageNum: 1,
    pageSize: 5,
    total: 0,
    formVisible: false,
    form: {},
    ids: [],
    viewVisible: false,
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
    data.form.coverUrl = res.data
  }


  const view = (content) => {
    data.content = content
    data.viewVisible = true
  }


  const load = () => {
    request.get('/activity/selectPage', {
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        activityName: data.activityName
      }
    }).then(res => {
      data.activityList = res.data.list
      data.total = res.data.total
    }).catch(e => {
      ElMessage.error('加载数据失败: ' + e.message)
    })
  }
  load()

  const reset = () => {
    data.activityName = null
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
    console.log('添加活动:', data.form)
    request.post('/activity/add', data.form).then(res => {
      if (res.code === '200') {
        ElMessage.success('活动添加成功')
        data.formVisible = false
        load()
      } else {
        ElMessage.error('活动添加失败: ' + res.message)
      }
    }).catch(e => {
      ElMessage.error('请求失败: ' + e.message)
    })
  }

  const delBatch = () => {
    if (data.ids.length === 0) {
      ElMessage.warning('请先选择要删除的活动')
      return
    }
    ElMessageBox.confirm('此操作将永久删除活动, 是否继续?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      request.post('/activity/deleteBatch', data.ids).then(res => {
        if (res.code === '200') {
          ElMessage.success('活动删除成功')
          data.ids = []
          load()
        } else {
          ElMessage.error('活动删除失败: ' + res.message)
        }
      }).catch(e => {
        ElMessage.error('请求失败: ' + e.message)
      })
    }).catch(() => {
      ElMessage.info('已取消删除操作')
    })
  }

  const handleUpdate = (row) => {
    data.formVisible = true
    data.form = JSON.parse(JSON.stringify(row))
    console.log('编辑活动:', data.form)
  }

  const update = () => {
    console.log('更新活动:', data.form)
    request.put('/activity/updateById', data.form).then(res => {
      if (res.code === '200') {
        ElMessage.success('活动更新成功')
        data.formVisible = false
        load()
      } else {
        ElMessage.error('活动更新失败: ' + res.message)
      }
    }).catch(e => {
      ElMessage.error('请求失败: ' + e.message)
    })
  }

  const handleDelete = (id) => {
    ElMessageBox.confirm('此操作将永久删除活动, 是否继续?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      request.delete('/activity/deleteById/' + id).then(res => {
        if (res.code === '200') {
          ElMessage.success('活动删除成功')
          load()
        } else {
          ElMessage.error('活动删除失败: ' + res.message)
        }
      }).catch(e => {
        ElMessage.error('请求失败: ' + e.message)
      })
    }).catch(() => {
      ElMessage.info('已取消删除操作')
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