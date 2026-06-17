<template>
    <div class="create-itinerary-container">
        <el-card>
            <div slot="header" class="card-header">
                <span><i class="el-icon-edit"></i> 创建行程</span>
                <el-button size="small" @click="$router.push('/app/itineraries')">
                    <i class="el-icon-back"></i> 返回
                </el-button>
            </div>

            <el-form ref="itineraryForm" :model="form" :rules="rules" label-width="100px" class="itinerary-form">
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="目的地" prop="destination">
                            <el-input v-model="form.destination" placeholder="请输入目的地城市"></el-input>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="行程天数" prop="days">
                            <el-input-number v-model="form.days" :min="1" :max="30"
                                @change="handleDaysChange"></el-input-number>
                        </el-form-item>
                    </el-col>
                </el-row>

                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="预算(元)" prop="budget">
                            <el-input-number v-model="form.budget" :min="0" :step="100"
                                :precision="2"></el-input-number>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="偏好标签">
                            <el-select v-model="form.preferences" multiple placeholder="选择偏好" style="width: 100%;">
                                <el-option label="美食" value="美食"></el-option>
                                <el-option label="历史文化" value="历史文化"></el-option>
                                <el-option label="自然风光" value="自然风光"></el-option>
                                <el-option label="购物" value="购物"></el-option>
                                <el-option label="休闲度假" value="休闲度假"></el-option>
                                <el-option label="探险" value="探险"></el-option>
                            </el-select>
                        </el-form-item>
                    </el-col>
                </el-row>

                <el-divider content-position="left">
                    <i class="el-icon-s-order"></i> 每日行程安排
                </el-divider>

                <div v-for="(day, index) in form.itinerary" :key="index" class="day-section">
                    <el-card shadow="hover" class="day-card">
                        <div slot="header" class="day-header">
                            <span>第 {{ index + 1 }} 天</span>
                            <el-button type="text" size="small" @click="addActivity(index)">
                                <i class="el-icon-plus"></i> 添加活动
                            </el-button>
                        </div>

                        <div v-if="day.activities && day.activities.length > 0">
                            <div v-for="(activity, actIndex) in day.activities" :key="actIndex" class="activity-item">
                                <el-row :gutter="10" align="middle">
                                    <el-col :span="4">
                                        <el-time-picker v-model="activity.time" placeholder="选择时间" format="HH:mm"
                                            value-format="HH:mm" style="width: 100%;"></el-time-picker>
                                    </el-col>
                                    <el-col :span="14">
                                        <el-input v-model="activity.title" placeholder="活动名称"></el-input>
                                    </el-col>
                                    <el-col :span="4">
                                        <el-input v-model="activity.location" placeholder="地点"></el-input>
                                    </el-col>
                                    <el-col :span="2">
                                        <el-button type="danger" size="small" icon="el-icon-delete"
                                            @click="removeActivity(index, actIndex)"></el-button>
                                    </el-col>
                                </el-row>
                                <el-input v-model="activity.description" type="textarea" :rows="2" placeholder="活动描述..."
                                    class="activity-desc"></el-input>
                            </div>
                        </div>
                        <el-empty v-else description="暂无活动，点击上方添加" :image-size="60"></el-empty>
                    </el-card>
                </div>

                <el-form-item class="form-actions">
                    <el-button type="primary" @click="handleSave" :loading="saving">
                        <i class="el-icon-save"></i> 保存行程
                    </el-button>
                    <el-button @click="$router.push('/app/itineraries')">
                        <i class="el-icon-close"></i> 取消
                    </el-button>
                </el-form-item>
            </el-form>
        </el-card>
    </div>
</template>

<script>
import { createItinerary } from '@/api/itinerary';

export default {
    name: 'CreateItinerary',
    data() {
        return {
            form: {
                destination: '',
                days: 3,
                budget: 2000,
                preferences: [],
                itinerary: []
            },
            rules: {
                destination: [{ required: true, message: '请输入目的地', trigger: 'blur' }],
                days: [{ required: true, message: '请选择天数', trigger: 'change' }],
                budget: [{ required: true, message: '请输入预算', trigger: 'blur' }]
            },
            saving: false
        }
    },
    created() {
        this.initItinerary()
    },
    methods: {
        initItinerary() {
            this.form.itinerary = []
            for (let i = 0; i < this.form.days; i++) {
                this.form.itinerary.push({
                    day: i + 1,
                    activities: []
                })
            }
        },
        handleDaysChange(val) {
            while (this.form.itinerary.length < val) {
                this.form.itinerary.push({
                    day: this.form.itinerary.length + 1,
                    activities: []
                })
            }
            while (this.form.itinerary.length > val) {
                this.form.itinerary.pop()
            }
        },
        addActivity(dayIndex) {
            this.form.itinerary[dayIndex].activities.push({
                time: '',
                title: '',
                location: '',
                description: ''
            })
        },
        removeActivity(dayIndex, actIndex) {
            this.form.itinerary[dayIndex].activities.splice(actIndex, 1)
        },
        async handleSave() {
            this.$refs.itineraryForm.validate(async (valid) => {
                if (!valid) return

                this.saving = true
                try {
                    const userInfo = JSON.parse(localStorage.getItem('user') || '{}')
                    const userId = userInfo.userId || userInfo.id

                    if (!userId) {
                        this.$message.warning('请先登录')
                        this.$router.push('/login')
                        return
                    }

                    const itineraryContent = JSON.stringify({
                        days: this.form.itinerary.map(day => ({
                            day: day.day,
                            activities: day.activities.map(act => ({
                                time: act.time,
                                title: act.title,
                                location: act.location,
                                description: act.description
                            }))
                        }))
                    })

                    const data = {
                        userId: userId,
                        destination: this.form.destination,
                        days: this.form.days,
                        budget: this.form.budget,
                        preferences: JSON.stringify({ tags: this.form.preferences }),
                        itinerary: itineraryContent,
                        status: 'DRAFT'
                    }

                    const response = await createItinerary(data)

                    this.$message.success('行程保存成功！')
                    this.$router.push('/app/itineraries')
                } catch (error) {
                    console.error('保存行程失败:', error)
                    this.$message.error('保存失败：' + (error.message || '请稍后重试'))
                } finally {
                    this.saving = false
                }
            })
        }
    }
}
</script>

<style scoped>
.create-itinerary-container {
    padding: 20px;
}

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.itinerary-form {
    margin-top: 20px;
}

.day-section {
    margin-bottom: 20px;
}

.day-card {
    background: #fafafa;
}

.day-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: bold;
}

.activity-item {
    margin-bottom: 15px;
    padding: 10px;
    background: #fff;
    border-radius: 4px;
    border: 1px solid #ebeef5;
}

.activity-desc {
    margin-top: 10px;
}

.form-actions {
    margin-top: 30px;
    text-align: center;
}

.el-divider {
    margin: 20px 0;
}
</style>
