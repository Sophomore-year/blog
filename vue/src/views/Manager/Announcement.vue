<template>
  <div>
    <div class="search">
      <el-input v-model="data.title" placeholder="请输入类名"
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
      <el-table :data="data.AnnouncementList" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column label="序号" prop="id" show-overflow-tooltip />
        <el-table-column label="标题" prop="title" show-overflow-tooltip />
        <el-table-column label="内容" prop="content" show-overflow-tooltip />
        <el-table-column label="创建时间" prop="createdTime" show-overflow-tooltip />
        <el-table-column label="创建人ID" prop="creatorName" show-overflow-tooltip />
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

    <el-dialog v-model="data.formVisible" title="添加公告" width="500">
      <el-form :model="data.form" style="padding-right: 50px;padding-top: 20px;" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="data.form.title" autocomplete="off" placeholder="请输入活动简介" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="data.form.content" autocomplete="off" placeholder="请输入活动简介" />
        </el-form-item>
        <el-form-item label="创建人" prop="creatorName">
          <el-select style="width: 100%" v-model="data.form.creatorId" placeholder="请选择分类">
            <el-option v-for="item in data.adminList" :key="item.name" :label="item.name"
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
  </div>
</template>

<script setup>
  import request from '@/utils/request'
  import { Edit, Delete } from '@element-plus/icons-vue'
  import { reactive } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'

  const data = reactive({
    title: null,
    AnnouncementList: [],
    adminList: [],
    pageNum: 1,
    pageSize: 5,
    total: 0,
    formVisible: false,
    form: {},
    ids: [],
  })

  request.get('/admin/selectAll').then(res => {
    data.adminList = res.data
  }).catch(e => {
    ElMessage.error('加载管理员数据失败: ' + e.message)
  })

  const load = () => {
    request.get('/announcement/selectPage', {
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        title: data.title
      }
    }).then(res => {
      console.log(res)
      data.AnnouncementList = res.data.list
      data.total = res.data.total
    }).catch(e => {
      ElMessage.error('加载数据失败: ' + e.message)
    })
  }
  load()

  const reset = () => {
    data.name = null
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
    request.post('/announcement/add', data.form).then(res => {
      if (res.code === '200') {
        ElMessage.success('公告添加成功')
        data.formVisible = false
        load()
      } else {
        ElMessage.error('公告添加失败: ' + res.message)
      }
    }).catch(e => {
      ElMessage.error('请求失败: ' + e.message)
    })
  }

  const update = () => {
    console.log(data.form)
    request.put('/announcement/update', data.form).then(res => {
      if (res.code === '200') {
        ElMessage.success('公告修改成功')
        data.formVisible = false
        load()
      } else {
        ElMessage.error('公告修改失败: ' + res.message)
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
    ElMessageBox.confirm('此操作将永久删除该公告, 是否继续?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      request.delete('/announcement/deleteById/' + id).then(res => {
        if (res.code === '200') {
          ElMessage.success('公告删除成功')
          load()
        } else {
          ElMessage.error('公告删除失败: ' + res.message)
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
      ElMessage.warning('请至少选择一条记录')
      return
    }
    ElMessageBox.confirm('此操作将永久删除选中的公告, 是否继续?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      request.delete('/announcement/deleteBatch', { data: data.ids }).then(res => {
        if (res.code === '200') {
          ElMessage.success('公告删除成功')
          load()
        } else {
          ElMessage.error('公告删除失败: ' + res.message)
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