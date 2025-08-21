<template>
  <div>
    <div class="search">
      <el-input v-model="data.name" placeholder="请输入姓名"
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
      <el-table :data="data.userList" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column label="用户名" prop="username" show-overflow-tooltip />
        <el-table-column label="密码" prop="password" show-overflow-tooltip />
        <el-table-column label="姓名" prop="name" />
        <el-table-column label="年龄" prop="age" />
        <el-table-column label="头像">
          <template #default="scope">
            <img v-if="scope.row.avatar" :src="scope.row.avatar"
              style="display: block; width: 40px; height: 40px; border-radius: 50%;" />
          </template>
        </el-table-column>
        <el-table-column label="角色" prop="role" />
        <el-table-column label="性别" prop="sex" />
        <el-table-column label="手机号码" prop="phone" />
        <el-table-column label="邮箱" prop="email" show-overflow-tooltip />
        <el-table-column label="个人介绍" prop="description" show-overflow-tooltip />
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
        <el-form-item label="用户名">
          <el-input v-model="data.form.username" autocomplete="off" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="data.form.password" autocomplete="off" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="data.form.name" autocomplete="off" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="年龄">
          <el-input-number v-model="data.form.age" :min="18" autocomplete="off"placeholder="年龄"></el-input-number>
        </el-form-item>
        <el-form-item label="头像" label-width="80px">
          <el-upload action="http://localhost:9091/files/upload" list-type="picture" :on-success="handleAvatarSuccess">
            <el-button type="primary">上传头像</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="角色">
          <el-input v-model="data.form.role" autocomplete="off" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="data.form.sex">
            <el-radio value="男" label="男"></el-radio>
            <el-radio value="女" label="女"></el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="手机号码">
          <el-input v-model="data.form.phone" autocomplete="off" placeholder="请输入手机号码" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="data.form.email" autocomplete="off" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="个人介绍">
          <el-input v-model="data.form.description" type="textarea" placeholder="请输入个人介绍" />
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
    name: null,
    userList: [],
    pageNum: 1,
    pageSize: 5,
    total: 0,
    formVisible: false,
    form: {},
    ids: [],
  })

  const load = () => {
    request.get('/user/selectPage', {
      params: {
        pageNum: data.pageNum,
        pageSize: data.pageSize,
        name: data.name
      }
    }).then(res => {
      console.log(Array.isArray(res.data.list))
      data.userList = res.data.list
      console.log('用户列表:', data.userList)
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
    request.post('/user/add', data.form).then(res => {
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
    request.put('/user/update', data.form).then(res => {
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
      request.delete('/user/deleteById/' + id).then(res => {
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

  const handleAvatarSuccess = (res) => {
    console.log('头像上传成功:', res)
    data.form.avatar =res.data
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
      request.delete('/user/deleteBatch', { data: data.ids }).then(res => {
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