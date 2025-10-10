<template>
  <div class="tenant-notification">
    <div class="notification-header">
      <span>消息通知</span>
      <el-button type="text" size="small" @click="markAllAsRead" v-if="unreadCount > 0">全部已读</el-button>
    </div>
    <div class="notification-list" v-if="notifications.length > 0">
      <div 
        v-for="notification in notifications" 
        :key="notification.noticeId" 
        class="notification-item"
        :class="{ 'unread': !notification.readFlag }"
        @click="handleNotificationClick(notification)"
      >
        <div class="notification-title">{{ notification.noticeTitle }}</div>
        <div class="notification-content">{{ notification.noticeContent }}</div>
        <div class="notification-time">{{ formatDate(notification.createTime) }}</div>
      </div>
    </div>
    <div class="empty-notification" v-else>
      <p>暂无消息通知</p>
    </div>
    <div class="notification-footer" v-if="notifications.length > 0">
      <el-button type="text" size="small" @click="viewAllNotifications">查看全部</el-button>
    </div>
  </div>
</template>

<script>
import { listNotice, countActiveNotices, markNoticeAsRead, markAllNoticesAsRead } from '@/api/system/notice'

export default {
  name: 'TenantNotification',
  data() {
    return {
      notifications: [],
      refreshInterval: null
    }
  },
  computed: {
    // 计算未读通知数量
    unreadCount() {
      return this.notifications.filter(item => !item.readFlag).length
    }
  },
  watch: {
    // 监听未读数量变化，通知父组件更新徽章
    unreadCount(newVal) {
      // 通过自定义事件通知父组件更新通知数量
      this.$emit('update-count', newVal)
    }
  },
  mounted() {
    // 组件挂载时获取通知列表
    this.fetchNotifications()
    // 每30秒刷新一次通知
    this.refreshInterval = setInterval(() => {
      this.fetchNotifications()
    }, 30000)
  },
  beforeDestroy() {
    // 清除定时器
    if (this.refreshInterval) {
      clearInterval(this.refreshInterval)
    }
  },
  methods: {
    // 获取通知列表
    async fetchNotifications() {
      try {
        const response = await listNotice()
        if (response.code === 200) {
          // 只显示最新的10条通知
          this.notifications = response.rows.slice(0, 10)
        }
      } catch (error) {
        console.error('获取通知列表失败:', error)
      }
    },
    
    // 更新通知数量
    async updateNotificationCount() {
      try {
        const response = await countActiveNotices()
        if (response.code === 200) {
          // 通知数量会通过computed自动计算
          return response.data
        }
      } catch (error) {
        console.error('获取通知数量失败:', error)
      }
    },
    
    // 格式化日期
    formatDate(date) {
      if (!date) return ''
      const d = new Date(date)
      const now = new Date()
      const diff = now - d
      
      // 小于1分钟
      if (diff < 60 * 1000) {
        return '刚刚'
      }
      // 小于1小时
      if (diff < 60 * 60 * 1000) {
        return Math.floor(diff / (60 * 1000)) + '分钟前'
      }
      // 小于24小时
      if (diff < 24 * 60 * 60 * 1000) {
        return Math.floor(diff / (60 * 60 * 1000)) + '小时前'
      }
      // 小于7天
      if (diff < 7 * 24 * 60 * 60 * 1000) {
        return Math.floor(diff / (24 * 60 * 60 * 1000)) + '天前'
      }
      // 超过7天显示完整日期
      return d.toLocaleDateString('zh-CN')
    },
    
    // 处理通知点击
    handleNotificationClick(notification) {
      // 如果是未读通知，标记为已读
      if (!notification.readFlag) {
        this.markAsRead(notification.noticeId)
      }
      // 通知父组件进行跳转或其他操作
      this.$emit('notification-click', notification)
    },
    
    // 标记单个通知为已读
    markAsRead(noticeId) {
      markNoticeAsRead(noticeId)
        .then(() => {
          this.notifications.forEach(notification => {
            if (notification.noticeId === noticeId) {
              notification.readFlag = '1';
            }
          });
          this.$message.success('标记已读成功');
        })
        .catch(error => {
          console.error('标记已读失败:', error);
          this.$message.error('标记已读失败');
        });
    },

    // 标记全部为已读
    markAllAsRead() {
      markAllNoticesAsRead()
        .then(() => {
          this.notifications.forEach(notification => {
            notification.readFlag = '1';
          });
          this.$message.success('全部标记已读成功');
        })
        .catch(error => {
          console.error('全部标记已读失败:', error);
          this.$message.error('全部标记已读失败');
        });
    },
    
    // 查看全部通知
    viewAllNotifications() {
      this.$router.push('/system/notice')
    }
  }
}
</script>

<style scoped>
.tenant-notification {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.notification-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 15px;
  border-bottom: 1px solid #ebeef5;
}

.title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.notification-list {
  flex: 1;
  overflow-y: auto;
  padding: 10px 0;
}

.notification-item {
  padding: 12px 15px;
  cursor: pointer;
  transition: all 0.3s;
  border-bottom: 1px solid #f0f0f0;
}

.notification-item:hover {
  background-color: #f5f7fa;
}

.notification-item.unread {
  background-color: #f0f9eb;
}

.notification-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.notification-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notification-body {
  font-size: 12px;
  color: #606266;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notification-type {
  font-size: 12px;
  color: #606266;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.global-tag {
  background-color: #ecf5ff;
  color: #409eff;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 11px;
}

.notification-time {
  font-size: 11px;
  color: #909399;
  margin: 0;
}

.empty-notification {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 14px;
}

.notification-footer {
  text-align: center;
  padding: 10px 0;
  border-top: 1px solid #eee;
}
</style>