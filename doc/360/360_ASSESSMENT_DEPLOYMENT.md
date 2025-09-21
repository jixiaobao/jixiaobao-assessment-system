# 360度绩效考评系统部署和运维文档

## 1. 部署概述
本文档详细描述360度绩效考评系统的部署环境、部署步骤、配置说明、监控与维护等内容，为系统的上线和稳定运行提供指导。系统采用前后端分离架构，前端基于Vue.js，后端基于Spring Boot。

## 2. 系统架构与组件

### 2.1 整体架构
- **前端**：Vue.js + Element UI
- **后端**：Spring Boot + MyBatis-Plus
- **数据库**：MySQL 9.3
- **缓存**：Redis 6.0
- **搜索引擎**：Elasticsearch（可选，用于全文搜索）
- **消息队列**：RabbitMQ（可选，用于异步任务）
- **文件存储**：MinIO（可选，用于文件存储）
- **AI服务**：集成第三方大模型API（如文心一言、GPT等）

### 2.2 组件依赖关系
- 前端依赖后端API接口
- 后端依赖数据库、缓存、文件存储等
- AI功能依赖第三方大模型API

## 3. 部署环境准备

### 3.1 服务器硬件要求
- **开发环境**：
  - CPU：4核
  - 内存：8GB
  - 硬盘：100GB
- **测试环境**：
  - CPU：8核
  - 内存：16GB
  - 硬盘：200GB
- **生产环境**：
  - CPU：16核或更高
  - 内存：32GB或更高
  - 硬盘：500GB SSD或更高（根据用户量和数据量调整）

### 3.2 服务器软件要求
- **操作系统**：Linux（推荐CentOS 7.x或Ubuntu 20.04）
- **Web服务器**：Nginx 1.18+（前端静态资源）
- **Java运行环境**：JDK 11+（后端服务）
- **数据库**：MySQL 8.0+（主从复制配置）
- **缓存**：Redis 6.0+（哨兵模式或集群模式）
- **容器化**（可选）：Docker 20.10+，Docker Compose 1.29+

### 3.3 网络要求
- 开放必要端口：80（HTTP）、443（HTTPS）、8080（后端服务）、3306（MySQL）、6379（Redis）等
- 配置防火墙规则
- 配置SSL证书（生产环境）

## 4. 后端部署

### 4.1 部署方式
系统支持多种部署方式，包括传统部署、Docker容器化部署和Kubernetes集群部署。这里主要介绍传统部署和Docker容器化部署方式。

#### 4.1.1 传统部署
1. **编译打包**
```bash
# 进入项目根目录
cd e:\BaiduSyncdisk\设计竞品\RuoYi-Vue-master
# Maven打包
mvn clean package -Dmaven.test.skip=true
```

2. **部署后端服务**
```bash
# 创建应用目录
mkdir -p /data/app/ruoyi-admin
# 复制jar包到应用目录
cp ruoyi-admin/target/ruoyi-admin.jar /data/app/ruoyi-admin/
# 创建启动脚本
vi /data/app/ruoyi-admin/start.sh
```

3. **启动脚本内容**
```bash
#!/bin/bash
APP_NAME=ruoyi-admin.jar
nohup java -jar -Xms2048m -Xmx4096m $APP_NAME --spring.profiles.active=prod > /dev/null 2>&1 &
echo "App started."
```

4. **添加执行权限并启动服务**
```bash
chmod +x /data/app/ruoyi-admin/start.sh
cd /data/app/ruoyi-admin/
./start.sh
```

#### 4.1.2 Docker容器化部署
1. **创建Dockerfile**
```dockerfile
FROM openjdk:11-jre-slim
WORKDIR /app
COPY ruoyi-admin/target/ruoyi-admin.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "-Xms2048m", "-Xmx4096m", "app.jar", "--spring.profiles.active=prod"]
```

2. **构建Docker镜像**
```bash
docker build -t ruoyi-admin:v1.0 .
```

3. **运行Docker容器**
```bash
docker run -d -p 8080:8080 --name ruoyi-admin ruoyi-admin:v1.0
```

### 4.2 配置文件说明
系统主要配置文件位于`ruoyi-admin/src/main/resources/application.yml`和`ruoyi-admin/src/main/resources/application-prod.yml`（生产环境）。

#### 4.2.1 数据库配置
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ruoyi?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8
    username: root
    password: dianjisoft
    driver-class-name: com.mysql.cj.jdbc.Driver
```

#### 4.2.2 Redis配置
```yaml
spring:
  redis:
    host: localhost
    port: 6379
    password: password
    database: 0
    timeout: 3000
```

#### 4.2.3 服务端口配置
```yaml
server:
  port: 8080
  servlet:
    context-path: /
```

#### 4.2.4 日志配置
```yaml
logging:
  level:
    root: info
    com.ruoyi: debug
  file:
    path: /data/logs/ruoyi
```

#### 4.2.5 AI大模型配置
```yaml
ai:
  openai:
    api-key: your-api-key
    base-url: https://api.openai.com/v1
  baidu:
    api-key: your-api-key
    secret-key: your-secret-key
    base-url: https://aip.baidubce.com
```

## 5. 前端部署

### 5.1 编译打包
```bash
# 进入前端项目目录
cd e:\BaiduSyncdisk\设计竞品\RuoYi-Vue-master\ruoyi-ui
# 安装依赖
npm install
# 编译打包
npm run build:prod
```

### 5.2 Nginx配置
1. **安装Nginx**
```bash
# CentOS
yum install -y nginx
# Ubuntu
apt-get install -y nginx
```

2. **配置Nginx**
```bash
vi /etc/nginx/conf.d/ruoyi.conf
```

3. **Nginx配置内容**
```nginx
server {
    listen 80;
    server_name example.com; # 替换为你的域名
    root /data/app/ruoyi-ui/dist;
    index index.html index.htm;
    location / {
        try_files $uri $uri/ /index.html;
    }
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

4. **启动Nginx**
```bash
# 启动Nginx
systemctl start nginx
# 设置开机自启
systemctl enable nginx
```

## 6. 数据库部署与初始化

### 6.1 安装MySQL
```bash
# CentOS
wget https://dev.mysql.com/get/mysql80-community-release-el7-3.noarch.rpm
yum localinstall mysql80-community-release-el7-3.noarch.rpm
yum install mysql-community-server
# Ubuntu
apt-get update
apt-get install mysql-server-9.3
```

### 6.2 初始化数据库
1. **创建数据库**
```sql
CREATE DATABASE ruoyi DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. **导入初始数据**
```bash
mysql -u root -p ruoyi < e:\BaiduSyncdisk\设计竞品\RuoYi-Vue-master\sql\ruoyi.sql
mysql -u root -p ruoyi < e:\BaiduSyncdisk\设计竞品\RuoYi-Vue-master\sql\360_assessment.sql
```

### 6.3 配置MySQL主从复制（推荐）
为提高系统可用性和数据安全性，建议配置MySQL主从复制。

## 7. Redis部署

### 7.1 安装Redis
```bash
# CentOS
yum install -y redis
# Ubuntu
apt-get install -y redis-server
```

### 7.2 配置Redis
```bash
vi /etc/redis.conf
```

主要配置项：
```conf
bind 0.0.0.0
protected-mode no
port 6379
dbfilename dump.rdb
dir /var/lib/redis
save 900 1
save 300 10
save 60 10000
```

### 7.3 启动Redis
```bash
# 启动Redis
systemctl start redis
# 设置开机自启
systemctl enable redis
```

## 8. 系统集成配置

### 8.1 邮件服务配置
在`application-prod.yml`中配置邮件服务：
```yaml
spring:
  mail:
    host: smtp.exmail.qq.com
    port: 465
    username: noreply@example.com
    password: password
    protocol: smtps
    properties:
      mail:
        smtp:
          auth: true
          ssl:
            enable: true
```

### 8.2 SMS服务配置
在`application-prod.yml`中配置短信服务：
```yaml
# 短信服务配置
sms:
  alibaba:
    access-key: your-access-key
    secret-key: your-secret-key
    endpoint: dysmsapi.aliyuncs.com
    sign-name: your-sign-name
    template-code: your-template-code
```

### 8.3 AI大模型API配置
在`application-prod.yml`中配置AI大模型API：
```yaml
# AI大模型配置
ai:
  openai:
    enabled: true
    api-key: your-api-key
    base-url: https://api.openai.com/v1
  baidu:
    enabled: false
    api-key: your-api-key
    secret-key: your-secret-key
    base-url: https://aip.baidubce.com
```

## 9. 系统监控与日志管理

### 9.1 日志配置与管理
- 系统日志默认存储在`/data/logs/ruoyi`目录
- 配置日志轮转，防止日志文件过大
- 定期备份重要日志

### 9.2 性能监控
- 使用Spring Boot Actuator监控应用状态
- 配置Prometheus + Grafana监控系统性能
- 监控关键指标：内存使用、CPU使用率、数据库连接数、请求响应时间等

### 9.3 告警配置
- 配置邮件/短信告警，当系统出现异常时及时通知管理员
- 设置告警阈值，如CPU使用率超过80%、内存使用率超过90%等

## 10. 安全管理

### 10.1 访问控制
- 配置防火墙，只开放必要端口
- 设置IP白名单，限制外部访问
- 配置HTTPS，加密数据传输

### 10.2 数据安全
- 定期备份数据库（全量备份+增量备份）
- 敏感数据加密存储
- 配置数据过期策略

### 10.3 权限管理
- 严格的用户权限控制
- 定期审查用户权限
- 防止SQL注入、XSS攻击等常见安全问题

## 11. 系统维护

### 11.1 日常维护任务
- 检查系统日志，及时发现和解决问题
- 监控系统性能，优化系统配置
- 备份数据库和重要文件
- 更新系统补丁和安全补丁

### 11.2 定期维护任务
- 清理日志文件和临时文件
- 优化数据库（重建索引、统计分析等）
- 检查磁盘空间，确保有足够的存储空间
- 系统性能测试和压力测试

## 12. 故障处理

### 12.1 常见故障及处理方法
1. **数据库连接失败**
   - 检查数据库服务是否运行
   - 检查数据库连接配置是否正确
   - 检查数据库连接数是否超限

2. **应用服务无法启动**
   - 检查日志文件，查找错误原因
   - 检查JVM内存配置是否合理
   - 检查端口是否被占用

3. **请求响应缓慢**
   - 检查服务器负载和性能指标
   - 检查数据库查询是否优化
   - 检查网络连接是否正常

4. **AI功能异常**
   - 检查AI大模型API配置是否正确
   - 检查网络连接是否正常
   - 检查API调用频率是否超限

### 12.2 应急响应流程
1. 发现故障后，立即进行初步诊断
2. 根据故障严重程度，启动相应的应急响应方案
3. 记录故障处理过程和结果
4. 分析故障原因，提出改进措施，防止再次发生

## 13. 系统升级与更新

### 13.1 升级前准备
- 备份数据库和重要文件
- 测试环境验证升级包
- 制定详细的升级计划和回滚方案

### 13.2 升级步骤
1. 停止应用服务
2. 备份当前版本文件
3. 部署新版本文件
4. 执行数据库升级脚本（如果有）
5. 重启应用服务
6. 验证系统功能是否正常

### 13.3 回滚方案
如果升级过程中出现问题，需要回滚到之前的版本：
1. 停止应用服务
2. 恢复备份的文件
3. 恢复数据库备份
4. 重启应用服务
5. 验证系统功能是否正常

## 14. 附录

### 14.1 常用命令
- 查看应用日志：`tail -f /data/logs/ruoyi/ruoyi.log`
- 查看应用进程：`ps -ef | grep java`
- 停止应用服务：`kill -9 [进程ID]`
- 重启Nginx：`systemctl restart nginx`
- 查看Nginx日志：`tail -f /var/log/nginx/access.log`
- 查看Redis状态：`redis-cli ping`
- 查看MySQL状态：`systemctl status mysqld`

### 14.2 端口占用排查
```bash
# 查看指定端口占用情况
netstat -tunlp | grep [端口号]
# 或者
lsof -i :[端口号]
```

### 14.3 性能监控命令
```bash
# 查看系统负载
uptime
# 查看CPU使用情况
top
# 查看内存使用情况
free -h
# 查看磁盘使用情况
df -h
# 查看网络连接情况
sar -n DEV
```

### 14.4 数据库维护命令
```bash
# 备份数据库
mysqldump -u root -p ruoyi > ruoyi_backup.sql
# 恢复数据库
mysql -u root -p ruoyi < ruoyi_backup.sql
# 查看数据库大小
SELECT table_schema "Database", SUM(data_length + index_length) / 1024 / 1024 "Size (MB)" FROM information_schema.TABLES GROUP BY table_schema;
# 优化数据库表
OPTIMIZE TABLE table_name;
```

### 14.5 联系方式
系统管理员：[管理员姓名]
联系电话：[联系电话]
邮箱地址：[邮箱地址]