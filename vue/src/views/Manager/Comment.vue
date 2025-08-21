<template>
  <div>
    <div class="search">
      <el-input v-model="data.userName" placeholder="请输入评论人"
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
      <el-table :data="data.CommentsList" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column label="序号" prop="id" />
        <el-table-column label="评论内容" prop="content" show-overflow-tooltip />
        <el-table-column label="评论人ID" prop="userId" />
        <el-table-column label="评论人" prop="userName" />
        <el-table-column label="父级评论ID" prop="parentId" />
        <el-table-column label="评论时间" prop="createTime" show-overflow-tooltip />
        <el-table-column label="关联内容ID" prop="relatedId" />
        <el-table-column label="关联内容类型" prop="contentType" />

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

    <el-dialog v-model="data.formVisible" title="添加评论" width="50%">
      <el-form :model="data.form" style="padding-right: 50px;padding-top: 20px;" label-width="100px">
        <el-form-item label="评论内容" prop="content">
          <el-input v-model="data.form.content" autocomplete="off" placeholder="请输入评论内容" />
        </el-form-item>
        <el-form-item label="评论人" prop="userName">
          <el-select style="width: 100%" v-model="data.form.userId">
            <el-option v-for="item in data.CommentsList" :key="item.id" :label="item.id+item.userName"
              :value="item.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="父级评论" prop="parentId">
          <el-input v-model="data.form.parentId" autocomplete="off" placeholder="请输入父级评论ID" />
        </el-form-item>
        <el-form-item label="评论时间" prop="createTime">
          <el-input v-model="data.form.createTime" autocomplete="off" placeholder="请输入评论时间" />
        </el-form-item>
        <el-form-item label="关联内容类型" prop="contentType">
          <el-select style="width: 100%" v-model="data.form.contentType" placeholder="请选择关联内容类型"
            @change="handleContentTypeChange" 
            >
            <el-option label="活动" value="活动"></el-option>
            <el-option label="博客" value="blog"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="关联的ID" prop="relatedId">
          <el-input v-model="data.form.relatedId" autocomplete="off" placeholder="请输入关联内容ID"
            :disabled="isRelatedIdDisabled" 
            />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="save">保 存</el-button>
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

  const data = reactive({
    userName: null,
    CommentsList: [],
    pageNum: 1,
    pageSize: 5,
    total: 0,
    formVisible: false,
    form: {},
    ids: [],
  })

  const load = () => {
    request.get('/comments/selectPage', {
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        userName: data.userName
      }
    }).then(res => {
      data.CommentsList = res.data.list
      data.total = res.data.total
    }).catch(e => {
      ElMessage.error('加载数据失败: ' + e.message)
    })
  }
  load()

  const reset = () => {
    data.userName = null
    load()
  }

  const handleAdd = () => {
    data.formVisible = true
    data.form = {}
    load()
  }

  const handleContentTypeChange = (value) => {
    console.log('关联内容类型改变:', value)
    // 根据选择的内容类型，设置相关ID的输入框是否禁用
    data.isRelatedIdDisabled = (value === 'activity')
  }

  const save = () => {
    data.form.id ? update() : add()
  }

  const add = () => {
    request.post('/comments/add', data.form).then(res => {
      if (res.code === '200') {
        ElMessage.success('用户添加成功')
        data.formVisible = false
        load()
      } else {
        ElMessage.error('用户添加失败: ' + res.message)
      }
    }).catch(e => {
      ElMessage.error('请求失败: ' + e.message)
    })
  }

  const update = () => {
    console.log('更新评论:', data.form)
    request.put('/comments/updateById', data.form).then(res => {
      if (res.code === '200') {
        ElMessage.success('用户修改成功')
        data.formVisible = false
        load()
      } else {
        ElMessage.error('用户修改失败: ' + res.message)
      }
    }).catch(e => {
      ElMessage.error('请求失败: ' + e.message)
    })
  }


  const handleUpdate = (row) => {
    data.formVisible = true
    data.form = JSON.parse(JSON.stringify(row))
  }

  const handleDelete = (id) => {
    ElMessageBox.confirm('此操作将永久删除该用户, 是否继续?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      request.delete('/comments/deleteById/' + id).then(res => {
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
    console.log('选中的行:', rows)
    // 将选中的行的id存入data.ids
    data.ids = rows.map(row => row.id)
    console.log('选中的ID:', data.ids)
  }

  const delBatch = () => {
    if (data.ids.length === 0) {
      ElMessage.warning('请至少选择一条记录')
      return
    }
    ElMessageBox.confirm('此操作将永久删除选中的用户, 是否继续?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      request.delete('/comments/deleteBatch', { data: data.ids }).then(res => {
        if (res.code === '200') {
          console.log('批量删除成功:', res)
          ElMessage.success('用户删除成功')
          load()
        } else {
          ElMessage.error('用户删除失败: ' + res.message)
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