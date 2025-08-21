<template>
    <div style="display: flex; width: 100%; padding: 20px;">
        <!-- 左侧分类菜单 -->
        <div style="width: 100px; margin-right: 10px; height: 100px;">
            <el-menu class="vertical-menu" background-color="#ffffff" text-color="#333333" active-text-color="#1890ff"
                style="border-radius: 10px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);">
                <el-menu-item style="height: 50px;">
                    <span>全部</span>
                </el-menu-item>
                <el-menu-item style="height: 50px;width: 100px;" v-for="category in data.category" :key="category.id"
                    :index="String(category.id)" @click="handleSelect(category.id)">
                    {{ category.name }}
                </el-menu-item>
            </el-menu>
        </div>

        <!-- 中间的博客列表 -->
        <div class="card" style=" overflow-y: auto; width: 60%; min-height: 450px;">
            <el-empty v-if="data.total== 0" description="description" />
            <!-- 博客列表 -->
            <div style="margin-bottom: 20px;">
                <el-card v-for="blog in data.blogList" :key="blog.id" class="blog-card" shadow="hover"
                    @click="handleClickToBlogById(blog.id)">
                    <div style="display: flex;">
                        <div style="width: 85%;">
                            <div class="blog-header">
                                <h3 class="blog-title">{{ blog.title }}</h3>
                                <div class="blog-meta">
                                    <span class="userName"><el-icon>
                                            <User />
                                        </el-icon> {{ blog.userName }}</span>
                                    <span class="time"><el-icon>
                                            <Calendar />
                                        </el-icon>{{ blog.createTime }}</span>
                                </div>
                            </div>
                            <div class="blog-descr">
                                <p style="color: #666; line-height: 1.6; margin: 15px 0;">{{ blog.descr }}</p>
                            </div>
                        </div>
                        <div>
                            <div style="width: 100px; height:70px;" ><img :src="blog.cover" style="width: 100px; height: 70px;border-radius: 10px;"></div>
                        </div>
                    </div>

                </el-card>
            </div>

            <!-- 分页控件 -->
            <div style="display: flex; justify-content: center; margin-top: 20px;">
                <el-pagination background layout="prev, pager, next" :current-page="data.pageNum"
                    :page-size="data.pageSize" :total="data.total" @current-change="handlePageChange">
                </el-pagination>
            </div>
        </div>

        <div class="card" style="margin-left: 10px;height: 100px;">
            <div style="font-weight: bold; font-size: 18px; margin-bottom: 10px;">欢迎您！😊</div>
            <div style="color: rgb(136, 136, 136);font-size: 12px;">写下博客记录美好的一天</div>
        </div>
    </div>
</template>

<script setup>
    import request from '@/utils/request'
    import { reactive, ref } from 'vue';
    import { ElMessage } from 'element-plus'
    import { useRouter } from 'vue-router';

    const router = useRouter();
    const data = reactive({
        category: [],
        blogList: [],
        pageNum: 1,
        pageSize: 5,
        total: 0,
    })


    const activeCategory = ref('')

    const handleSelect = (index) => {
        console.log('选中了类别:', index)
        activeCategory.value = index
        // 切换类别时重新加载博客
        data.pageNum = 1
        loadBlogByCategory(index, data.pageNum)
    }

    // 加载所有分类
    const loadCategories = () => {
        request.get('/bcategory/selectAll').then(res => {
            if (res.code === "200" && Array.isArray(res.data)) {
                console.log(res.data)
                data.category = res.data
                if (data.category.length > 0) {
                    activeCategory.value = data.category[0].id
                    // 默认加载第一个分类的博客
                    loadBlogByCategory(data.category[0].id, 1)
                }
            } else {
                ElMessage.error('数据格式异常')
            }
        }).catch(e => {
            ElMessage.error(e.message || '加载失败')
        })
    }

    // 根据分类加载博客
    const loadBlogByCategory = (categoryId, page) => {
        request.get('/blog/selectByCategory', {
            params: {
                categoryId: categoryId,  // 分类 ID（确保后端需要此参数名）
                pageNum: page,           // 当前页码（匹配后端参数名）
                pageSize: data.pageSize  // 每页数量
            }
        }).then(res => {
            console.log(res)
            data.blogList = res.data.list
            data.total = res.data.total
        }).catch(e => {
            ElMessage.error('加载数据失败: ' + e.message)
        })
    }

    // 加载所有博客
    const loadAllBlog = () => {
        request.get('/blog/selectAll').then(res => {
            console.log(res)
            data.blogList = res.data.list
            data.total = res.data.total
        }).catch(e => {
            ElMessage.error('加载数据失败: ' + e.message)
        })
    }

    const handleClickToBlog = async (id) => {
        try {
            // 校验 id 是否有效（可选，根据业务需求）
            if (!id || typeof id !== 'string' && typeof id !== 'number') {
                ElMessage.error('博客 ID 无效');
                return;
            }

            const res = await request.get(`/blog/selectById/${id}`, { id });
            console.log(res)
            if (res.code === "200") {
                localStorage.setItem('current-blog', JSON.stringify(res.data));
                console.log('博客详情已存储：', res);
                // 跳转详情页（若为 SPA，建议用前端路由）
                setTimeout(() => {
                    location.href = "/front/blogDetail";
                }, 500);
            } else {
                // 统一处理其他业务错误码（如 401 未登录、500 服务等）
                ElMessage.error(res.msg || '获取博客详情失败，请稍后重试');
            }
        } catch (error) {
            // 处理网络异常（如请求超时、断网）
            console.error('请求失败：', error);
            ElMessage.error('网络异常，请检查连接后重试');
        }
    };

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

    // 页面变化时加载对应页的博客
    const handlePageChange = (page) => {
        currentPage.value = page
        loadBlogByCategory(activeCategory.value, page)
    }

    // 初始化加载
    loadCategories()
    // loadAllBlog() // 如果不需要分类筛选，可以取消注释这行
</script>

<style scoped>
    .vertical-menu {
        width: 100%;
    }

    .blog-card {
        margin-bottom: 15px;
        border-radius: 10px;
        transition: all 0.3s;
    }

    .blog-card:hover {
        box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    }

    .blog-header {
        padding: 15px 20px 10px;
        border-bottom: 1px solid #f0f0f0;
    }

    .blog-title {
        margin: 0 0 10px 0;
        font-size: 18px;
        color: #333;
        font-weight: 600;
    }

    .blog-meta {
        display: flex;
        align-items: center;
        font-size: 12px;
        color: #999;
        flex-wrap: wrap;
    }

    .blog-meta>span {
        margin-right: 15px;
    }

    .tags {
        margin-left: auto;
    }

    .el-tag {
        font-size: 12px;
    }

    /* 自定义滚动条 */
    ::-webkit-scrollbar {
        width: 6px;
    }

    ::-webkit-scrollbar-track {
        background: #f5f5f5;
    }

    ::-webkit-scrollbar-thumb {
        background: #ddd;
        border-radius: 3px;
    }
</style>