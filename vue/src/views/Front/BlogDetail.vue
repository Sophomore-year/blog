<template>
    <div style="min-height: 400px;display: flex;">

        <div class="card" style="width: 75%;padding: 10px 30px;">
            <div style="line-height: 80px;height: 80px;">
                <h1>{{data.resultList.title}}</h1>
            </div>
            <div style="color: rgb(136, 136, 136);margin-bottom: 40px;">
                <span style="margin-right: 20px;"><el-icon>
                        <User />
                    </el-icon>{{data.resultList.userName}}</span>
                <span style="margin-right: 20px;"><el-icon>
                        <Calendar />
                    </el-icon>{{data.resultList.createTime}}</span>
                <span style="margin-right: 20px;"><el-icon>
                        <View />
                    </el-icon>{{data.resultList.readCount}}</span>
            </div>
            <div style="height: 400px; ">
                <div v-html="data.resultList.content"></div>
            </div>
        </div>

        <div class="card" style="width: 23%; height: 180px; margin-left: 10px; overflow-y: auto;">
            <div style="display: flex;">
                <div style="padding: 5px;">
                    <img :src="data.blogerList[0]?.avatar||'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
                        style="width: 50px; height: 50px;border-radius: 50%" alt="" />
                </div>
                <div style="margin-left: 5px;">
                    <span style="color: #333; font-size: 18px; font-weight: bold;">{{data.blogerList[0]?.name}}</span>
                    <p style="color: #666; font-size: 14px;">{{data.blogerList[0]?.description}}</p>
                </div>
            </div>

            <!-- <div style="display: flex; justify-content: center; align-items: center;margin-top: 10px;">
                <div style="margin-right: 10px;">
                    <div>文章</div>
                    <div>num</div>
                </div>
                <div style="margin-right: 10px;">
                    <div>点赞</div>
                    <div>num</div>
                </div>
            </div> -->
        </div>
    </div>

    <!-- <div class="card"
        style="width: 75%;height: 100px; margin-top: 10px;text-align: center; display: flex; justify-content: center; align-items: center;">
        <span><el-icon size="40px">
                <Star />
            </el-icon></span>
    </div> -->

    <!-- 评论区 -->
    <div class="card" style="width: 75%; margin-top: 10px; padding: 30px;min-height: 400px;">
        
        <div style="font-weight: bold; font-size: 20px; margin-bottom: 20px;">评论区</div>
        <div style="margin-bottom: 20px;">
            <el-mention v-model="data.topFrom.content" type="textarea" style="width: 100%;height: 40px;"
                placeholder="评论内容" />
            <div style="margin: 10px 0px; text-align: right;">
                <el-button type="primary" @click="handleAddcommentContent">发 送</el-button>
            </div>
        </div>
        <div>
            <el-empty v-if="data.commentsList==''" description="description" />
            <div v-for="comments in data.commentsList" :key="comments.id">
                <div style="display: flex;">
                    <div style="padding: 5px;">
                        <img :src="comments.userAvatar||'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
                            style="width: 30px; height: 30px;border-radius: 50%" alt="" />
                    </div>
                    <div style="margin-left: 5px;">
                        <span style="color: #333; font-size: 16px; font-weight: bold;">{{comments.userName}}</span>
                        <p style="color: #666; font-size: 14px;">{{comments.content}}</p>
                        <span style="color: #999; font-size: 12px;">{{comments.createTime}}</span>
                    </div>
                </div>
            </div>
        </div>
    </div>


</template>

<script setup>
    import { ref, onMounted, reactive } from 'vue';
    import { useRoute } from 'vue-router';
    import request from '@/utils/request';
    import { ElMention } from 'element-plus';
    import { User, Calendar, View, Star } from '@element-plus/icons-vue';
    import { ElMessage } from 'element-plus';

    const data = reactive({
        contentType: '博客',
        resultList: [],
        commentsList: [],
        blogerList: [],
        userList: [],
        pageNum: 1,
        pageSize: 5,
        total: 0,
        user: JSON.parse(localStorage.getItem("demo-user")) || {},
        topFrom: { content: '', userId: (JSON.parse(localStorage.getItem("demo-user")) || {}).id || '', parent_id: '', contentType: '博客', relatedId: '' }
    });


    request.get('/user/selectAll').then(res => {
        if (res.code == "200" && Array.isArray(res.data)) {
            data.userList = res.data;
            console.log('用户列表:', data.userList);
        } else {
            console.error('用户列表格式异常:', res);
            throw new Error(res.msg || '无用户列表');
        }
    });



    const value = ref('')
    const options = ref([])
    const route = useRoute();
    const id = ref(route.query.id || ''); // 获取路由参数



    // 页面加载时触发
    onMounted(() => {
        fetchSearchResults();
        flushComment();
    });

    const fetchSearchResults = async () => {
        const res = await request.get('/blog/selectById/' + id.value, {
            params: {
                id: id.value.trim(),
            }
        });
        if (res.code == "200" && Array.isArray(res.data)) {
            data.resultList = res.data[0];
            console.log('搜索Blog结果:', data.resultList);
        } else {
            console.error('搜索结果格式异常:', res);
            throw new Error(res.msg || '无搜索结果');
        }
        // console.log('博客作者ID:', data.resultList.userId);
        request.get('/user/selectById/' + data.resultList.userId).then(res => {
            // console.log('博客作者:',res.data);
            if (res.code == "200" && Array.isArray(res.data)) {
                data.blogerList = res.data;
                console.log('博客作者:', data.blogerList);
            } else {
                console.error('博客作者格式异常:', res);
                throw new Error(res.msg || '无博客作者');
            }
        });
    }

    const flushComment = async () => {
        // console.log('博客ID:', id.value);
        const res = await request.get('/comments/selectAllByBlogId/' + id.value, {
            params: {
                id: id.value.trim(),
                pageNum: 1,
                pageSize: 10
            }
        });
        if (res.code == "200" && Array.isArray(res.data)) {
            data.commentsList = res.data;
            console.log('评论结果:', data.commentsList);
        } else {
            console.error('评论结果格式异常:', res);
            throw new Error(res.msg || '无评论结果');
        }
    }

    const handleAddcommentContent = () => {
        const content = data.topFrom.content?.trim();
        if (!content) {
            ElMessage.warning('评论内容不能为空！');
            return;
        }
        if (content.length > 500) {
            ElMessage.warning('评论内容最多500字！');
            return;
        }
        if (!data.user.id) { // 检查用户是否登录
            ElMessage.error('请先登录后再评论！');
            return;
        }
        data.topFrom = {
            ...data.topFrom,
            userId: data.user.id,          // 当前用户ID
            relatedId: id.value,           // 当前博客ID（覆盖初始错误值）
            contentType: '博客'
        };
        console.log('data.topFrom:',data.topFrom)
        request.post('/comments/add', data.topFrom).then(res => {
            // 成功处理逻辑（原代码缺少成功回调）
            ElMessage.success('评论发布成功！');
            flushComment(); // 发布后刷新评论列表
            data.topFrom.content = ''; // 清空输入框
        }).catch(e => {
            ElMessage.error('加载评论失败: ' + e.message);
        })
    }

</script>

<style>

</style>