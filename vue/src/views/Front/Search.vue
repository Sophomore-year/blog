<template>

        <!-- 搜索结果展示 -->
        <div class="card" style="min-height: 400px;margin-bottom: 20px;margin-left: 20%;margin-right: 20%;">
            <el-card v-for="blog in resultList" :key="blog.id" class="blog-card" shadow="hover"@click="handleClickToBlogById(blog.id)">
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
                        <div style="width: 100px; height:70px;"><img :src="blog.cover"
                                style="width: 100px; height: 70px;border-radius: 10px;"></div>
                    </div>
                </div>
            </el-card>
            <div style="margin-top: 20px;display: flex; justify-content: center;">
                <el-pagination background layout="prev, pager, next" :current-page="data.pageNum"
                    :page-size="data.pageSize" :total="data.total" @current-change="handlePageChange">
                </el-pagination>
            </div>
        </div>

</template>

<script setup>
    import { ref, watch, onMounted,reactive } from 'vue';
    import { useRoute ,useRouter  } from 'vue-router';
    import request from '@/utils/request';

    const route = useRoute();
    const router = useRouter(); 
    const title = ref(route.query.title || ''); // 获取路由参数
    const resultList = ref([]);
    const data = reactive({
        pageNum: 1,
        pageSize: 5,
        total: 0,
    })

    // 监听路由参数变化
    watch(() => route.query.title, (newTitle) => {
        title.value = newTitle;
        fetchSearchResults();
    });

    // 页面加载时触发
    onMounted(() => {
        fetchSearchResults();
    });

    const fetchSearchResults = async () => {
        const res = await request.get('/blog/selectByTitle', {
            params: {
                title: title.value.trim(),
                pageNum: data.pageNum,
                pageSize: data.pageSize
            }
        });
        if (res.code == 200 && Array.isArray(res.data.list)) {
            resultList.value = res.data.list;
        } else {
            console.error('搜索结果格式异常:', res);
            throw new Error(res.msg || '无搜索结果');
        }
    };

    const handlePageChange = (page) => {
        currentPage.value = page
        loadBlogByCategory(activeCategory.value, page)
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


</script>

<style scoped>
</style>