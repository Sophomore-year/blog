<template>
  <div>
    <div class="search">
      <el-input v-model="data.userName" placeholder="请输入用户名"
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
      <el-table :data="data.SginList" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column label="活动ID" prop="activityId" show-overflow-tooltip />
        <el-table-column label="活动名称" prop="activityName" show-overflow-tooltip />
        <el-table-column label="报名人ID" prop="userId" show-overflow-tooltip />
        <el-table-column label="报名人" prop="userName" show-overflow-tooltip />
        <el-table-column label="报名时间" prop="signTime" show-overflow-tooltip />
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

    <el-dialog v-model="data.formVisible" title="添加用户" width="500">
      <el-form :model="data.form" style="padding-right: 50px;padding-top: 20px;" label-width="80px">
        <el-form-item label="活动名称" prop="activityName">
          <el-select style="width: 100%" v-model="data.form.activityId" placeholder="请选择分类">
            <el-option v-for="item in data.activityList" :key="item.id" :label="item.id+item.activityName"
              :value="item.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="报名人" prop="userName">
          <el-select style="width: 100%" v-model="data.form.userId" placeholder="请选择分类">
            <el-option v-for="item in data.userList" :key="item.id" :label="item.id  + item.name"
              :value="item.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" prop="signTime">
          <el-date-picker v-model="data.form.startTime" type="datetime" placeholder="请输入开始时间"
            format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" date-format="MMM DD, YYYY"
            time-format="HH:mm" />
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
    userName: null,
    SginList: [],
    activityList: [],
    userList: [],
    pageNum: 1,
    pageSize: 5,
    total: 0,
    formVisible: false,
    form: {},
    ids: [],
  })


  request.get('/activity/selectAll').then(res => {
    if (res.code === '200') {
      data.activityList = res.data
    } else {
      ElMessage.error('加载活动列表失败: ' + res.message)
    }
  }).catch(e => {
    ElMessage.error('请求失败: ' + e.message)
  })


  request.get('/user/selectAll').then(res => {
    if (res.code === '200') {
      data.userList = res.data
    } else {
      ElMessage.error('加载用户列表失败: ' + res.message)
    }
  }).catch(e => {
    ElMessage.error('请求失败: ' + e.message)
  })

  const load = () => {
    request.get('/sign/selectPage', {
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        userName: data.userName
      }
    }).then(res => {
      data.SginList = res.data.list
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
    console.log(data.form)
    request.post('/sign/add', data.form).then(res => {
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
    request.put('/sign/update', data.form).then(res => {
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
      request.delete('/sign/deleteById/' + id).then(res => {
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
      ElMessage.warning('请至少选择一条记录')
      return
    }
    ElMessageBox.confirm('此操作将永久删除选中的用户, 是否继续?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      request.delete('/sign/deleteBatch', { data: data.ids }).then(res => {
        if (res.code === '200') {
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