# 360度绩效考评系统 Git配置指南

本文档提供Git的基本安装和配置指南，帮助团队成员快速搭建开发环境并遵循项目的代码管理规范。

## 1. Git安装

### 1.1 Windows系统安装
1. 访问Git官方网站：https://git-scm.com/downloads
2. 下载最新版本的Git for Windows安装包
3. 双击安装包，按照默认选项完成安装（建议选中"Git Bash Here"和"Git GUI Here"选项）
4. 安装完成后，右键点击任意文件夹，选择"Git Bash Here"打开Git命令行界面

### 1.2 macOS系统安装
1. 使用Homebrew安装：`brew install git`
2. 或从App Store安装Xcode，Xcode自带Git
3. 或访问Git官网下载安装包进行安装

### 1.3 Linux系统安装
- Ubuntu/Debian：`sudo apt-get install git`
- CentOS/RHEL：`sudo yum install git`
- Fedora：`sudo dnf install git`

## 2. Git全局配置

安装完成后，需要进行全局配置，设置用户名和邮箱地址（请使用公司邮箱）：

```bash
# 设置用户名
git config --global user.name "Your Full Name"

# 设置邮箱地址
git config --global user.email "your.email@company.com"

# 配置默认文本编辑器（可选）
# 例如使用VS Code：
git config --global core.editor "code --wait"

# 配置差异比较工具（可选）
git config --global diff.tool vscode
git config --global difftool.vscode.cmd "code --wait --diff $LOCAL $REMOTE"

# 配置自动换行处理（重要，避免跨平台换行符问题）
git config --global core.autocrlf true  # Windows系统
# 或
git config --global core.autocrlf input  # macOS/Linux系统

# 配置忽略文件权限变更
git config --global core.fileMode false

# 显示当前Git配置
git config --list
```

## 3. 项目代码仓库克隆

### 3.1 克隆仓库

从远程仓库克隆代码到本地：

```bash
# HTTPS方式（需输入用户名密码）
git clone https://github.com/your-organization/360-assessment-system.git

# 或SSH方式（需配置SSH密钥，推荐）
git clone git@github.com:your-organization/360-assessment-system.git

# 进入项目目录
cd 360-assessment-system
```

### 3.2 配置SSH密钥（推荐）

为了避免每次操作都输入用户名密码，建议配置SSH密钥：

```bash
# 生成SSH密钥（一路按回车使用默认值）
ssh-keygen -t rsa -b 4096 -C "your.email@company.com"

# 复制公钥内容（Windows用户）
clip < ~/.ssh/id_rsa.pub

# 或复制公钥内容（macOS用户）
pbcopy < ~/.ssh/id_rsa.pub

# 或复制公钥内容（Linux用户）
cat ~/.ssh/id_rsa.pub  # 手动复制输出内容
```

然后登录GitHub/GitLab，在个人设置中添加SSH公钥。

## 4. 分支管理

### 4.1 查看分支

```bash
# 查看本地分支
git branch

# 查看所有分支（包括远程分支）
git branch -a
```

### 4.2 创建功能分支

根据项目规范，创建新功能分支：

```bash
# 确保当前在主分支
git checkout master
\# 拉取最新代码
git pull

# 创建并切换到功能分支
# 分支命名格式：feature/360-module-name
# 例如：feature/360-assessment-plan
git checkout -b feature/360-module-name
```

### 4.3 合并主分支更新

定期合并主分支的最新更改，避免分支差异过大：

```bash
# 切换到主分支
git checkout master
\# 拉取最新代码
git pull

# 切换回功能分支
git checkout feature/360-module-name

# 合并主分支的更新
git merge master

# 如果有冲突，需要手动解决冲突
# 解决冲突后，提交更改
git add .
git commit -m "解决合并冲突"
```

## 5. 代码提交

### 5.1 提交代码

遵循小步提交原则，每次提交仅包含一个完整逻辑单元的更改：

```bash
# 查看当前修改状态
git status

# 添加要提交的文件
git add <file_path>  # 添加特定文件
# 或
git add .  # 添加所有修改的文件

# 提交代码，使用清晰的提交信息
git commit -m "feat(360模块): 实现XXX功能，解决YYY问题"
# 或
git commit -m "fix(360模块): 修复XXX问题，原因是YYY"
```

### 5.2 提交信息规范

提交信息应包含以下要素：
- **类型**：feat（新功能）、fix（修复bug）、docs（文档变更）、style（代码格式）、refactor（代码重构）、test（测试相关）、chore（构建过程或辅助工具变动）
- **模块**：360模块名称
- **描述**：简明扼要地描述变更内容和解决的问题

## 6. 代码推送与拉取

### 6.1 推送代码到远程仓库

```bash
# 首次推送新分支
git push -u origin feature/360-module-name

# 后续推送
git push
```

### 6.2 拉取远程代码

```bash
# 拉取当前分支的远程更新
git pull

# 拉取特定分支的更新
git pull origin master
```

## 7. 代码审查与合并

### 7.1 创建Pull Request/Merge Request

1. 完成功能开发并推送代码后，在GitHub/GitLab上创建Pull Request或Merge Request
2. 选择主分支作为目标分支
3. 添加至少一位团队成员作为审查者

### 7.2 代码审查流程

1. 审查者检查代码质量、功能实现和是否符合项目规范
2. 审查者提出修改建议
3. 开发者根据建议进行修改并推送更新
4. 审查通过后，将功能分支合并到主分支

### 7.3 合并后的分支管理

```bash
# 切换到主分支
git checkout master
\# 拉取最新代码（包含合并后的更改）
git pull

# 删除本地功能分支（可选）
git branch -d feature/360-module-name

# 删除远程功能分支（可选）
git push origin --delete feature/360-module-name
```

## 8. 常见问题解决

### 8.1 合并冲突解决

当合并代码出现冲突时：
1. 使用`git status`查看冲突文件
2. 打开冲突文件，手动解决标记的冲突部分
3. 解决冲突后，使用`git add .`标记冲突已解决
4. 使用`git commit`提交解决冲突的更改

### 8.2 撤销本地修改

```bash
# 撤销单个文件的修改
git checkout -- <file_path>

# 撤销所有未提交的修改
git checkout .

# 撤销已暂存的文件
git reset HEAD <file_path>
```

### 8.3 查看提交历史

```bash
# 查看简洁的提交历史
git log --oneline

# 查看详细的提交历史
git log

# 查看特定文件的提交历史
git log -- <file_path>
```

## 9. 附录

### 9.1 Git常用命令速查表

| 命令 | 作用 |
|------|------|
| git init | 初始化Git仓库 |
| git clone | 克隆远程仓库 |
| git add | 添加文件到暂存区 |
| git commit | 提交代码 |
| git push | 推送代码到远程仓库 |
| git pull | 拉取远程代码 |
| git checkout | 切换分支或恢复文件 |
| git branch | 管理分支 |
| git merge | 合并分支 |
| git status | 查看工作区状态 |
| git log | 查看提交历史 |
| git diff | 查看代码差异 |

### 9.2 参考资源
- Git官方文档：https://git-scm.com/doc
- GitHub帮助中心：https://docs.github.com/
- GitLab帮助中心：https://docs.gitlab.com/

---
文档版本：v1.0
更新日期：2023-XX-XX