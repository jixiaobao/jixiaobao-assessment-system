# Git常用命令速查表

本文档整理了Git最常用的命令，方便您在360度绩效考评系统开发过程中快速查阅和使用。

## 一、基本配置命令

| 命令 | 作用 | 示例 |
|------|------|------|
| `git config --global user.name "用户名"` | 设置全局用户名 | `git config --global user.name "张三"` |
| `git config --global user.email "邮箱"` | 设置全局邮箱 | `git config --global user.email "zhangsan@company.com"` |
| `git config --global core.autocrlf true` | 设置自动换行处理（Windows） | - |
| `git config --global core.autocrlf input` | 设置自动换行处理（macOS/Linux） | - |
| `git config --list` | 查看所有Git配置 | - |

## 二、仓库操作命令

| 命令 | 作用 | 示例 |
|------|------|------|
| `git init` | 初始化本地Git仓库 | `git init` |
| `git clone <仓库地址>` | 克隆远程仓库 | `git clone https://github.com/company/project.git` |
| `git remote add origin <仓库地址>` | 添加远程仓库 | `git remote add origin https://github.com/company/project.git` |
| `git remote -v` | 查看远程仓库信息 | - |

## 三、分支管理命令

| 命令 | 作用 | 示例 |
|------|------|------|
| `git branch` | 查看本地分支 | - |
| `git branch -a` | 查看所有分支（包括远程） | - |
| `git checkout <分支名>` | 切换分支 | `git checkout master` |
| `git checkout -b <新分支名>` | 创建并切换到新分支 | `git checkout -b feature/360-assessment-plan` |
| `git merge <分支名>` | 合并指定分支到当前分支 | `git merge feature/360-assessment-plan` |
| `git branch -d <分支名>` | 删除本地分支 | `git branch -d feature/360-assessment-plan` |
| `git push origin --delete <分支名>` | 删除远程分支 | `git push origin --delete feature/360-assessment-plan` |

## 四、代码提交命令

| 命令 | 作用 | 示例 |
|------|------|------|
| `git status` | 查看工作区状态 | - |
| `git add <文件>` | 添加文件到暂存区 | `git add src/main/java/.../AssessmentPlan.java` |
| `git add .` | 添加所有修改的文件到暂存区 | - |
| `git commit -m "提交信息"` | 提交暂存区的文件 | `git commit -m "feat(360模块): 实现评估方案管理功能"` |
| `git commit -am "提交信息"` | 直接提交所有已跟踪文件的修改 | `git commit -am "fix(360模块): 修复评估报告显示问题"` |

## 五、远程同步命令

| 命令 | 作用 | 示例 |
|------|------|------|
| `git pull` | 拉取远程仓库更新并合并 | - |
| `git pull origin <分支名>` | 拉取指定远程分支的更新并合并 | `git pull origin master` |
| `git push` | 推送本地更新到远程仓库 | - |
| `git push -u origin <分支名>` | 首次推送新分支到远程仓库 | `git push -u origin feature/360-assessment-plan` |
| `git fetch` | 获取远程仓库更新但不合并 | - |

## 六、代码历史查看命令

| 命令 | 作用 | 示例 |
|------|------|------|
| `git log` | 查看提交历史 | - |
| `git log --oneline` | 查看简洁的提交历史 | - |
| `git log --graph` | 查看分支合并图 | - |
| `git log --stat` | 查看每次提交的文件变更统计 | - |
| `git log -p <文件>` | 查看特定文件的详细修改历史 | `git log -p src/main/java/.../AssessmentPlan.java` |

## 七、代码差异比较命令

| 命令 | 作用 | 示例 |
|------|------|------|
| `git diff` | 查看工作区与暂存区的差异 | - |
| `git diff --staged` | 查看暂存区与本地仓库的差异 | - |
| `git diff <分支1> <分支2>` | 比较两个分支之间的差异 | `git diff master feature/360-assessment-plan` |
| `git diff <commit1> <commit2>` | 比较两个提交之间的差异 | `git diff a1b2c3 d4e5f6` |

## 八、撤销与回滚命令

| 命令 | 作用 | 示例 |
|------|------|------|
| `git checkout -- <文件>` | 撤销工作区中对文件的修改 | `git checkout -- src/main/java/.../AssessmentPlan.java` |
| `git reset HEAD <文件>` | 从暂存区撤销文件 | `git reset HEAD src/main/java/.../AssessmentPlan.java` |
| `git reset --soft <commit>` | 回滚到指定提交，但保留工作区和暂存区的修改 | `git reset --soft a1b2c3` |
| `git reset --mixed <commit>` | 回滚到指定提交，保留工作区修改，但清空暂存区 | `git reset --mixed a1b2c3` |
| `git reset --hard <commit>` | 强制回滚到指定提交，丢弃所有本地修改 | `git reset --hard a1b2c3` |
| `git revert <commit>` | 创建新提交以撤销指定提交的更改 | `git revert a1b2c3` |

## 九、暂存区管理命令

| 命令 | 作用 | 示例 |
|------|------|------|
| `git stash` | 将当前未提交的修改保存到暂存区 | - |
| `git stash list` | 查看所有暂存的修改 | - |
| `git stash apply` | 应用最近一次暂存的修改 | - |
| `git stash apply stash@{n}` | 应用指定的暂存修改 | `git stash apply stash@{1}` |
| `git stash pop` | 应用最近一次暂存的修改并删除该暂存 | - |
| `git stash drop stash@{n}` | 删除指定的暂存 | `git stash drop stash@{1}` |
| `git stash clear` | 删除所有暂存 | - |

## 十、代码标签管理命令

| 命令 | 作用 | 示例 |
|------|------|------|
| `git tag` | 查看所有标签 | - |
| `git tag <标签名>` | 创建轻量级标签 | `git tag v1.0` |
| `git tag -a <标签名> -m "标签说明"` | 创建带注释的标签 | `git tag -a v1.0 -m "版本1.0发布"` |
| `git push origin <标签名>` | 推送标签到远程仓库 | `git push origin v1.0` |
| `git push origin --tags` | 推送所有标签到远程仓库 | - |
| `git tag -d <标签名>` | 删除本地标签 | `git tag -d v1.0` |
| `git push origin --delete <标签名>` | 删除远程标签 | `git push origin --delete v1.0` |

## 十一、360度绩效考评系统开发常用流程

### 11.1 开始一个新功能的开发

```bash
# 确保当前在主分支
git checkout master
\# 拉取最新代码
git pull

# 创建并切换到功能分支（遵循项目命名规范）
git checkout -b feature/360-module-name

# 开始功能开发...
```

### 11.2 完成功能开发并提交

```bash
# 查看修改状态
git status

# 添加修改的文件
git add .

# 提交代码，使用规范的提交信息
git commit -m "feat(360模块): 实现XXX功能，解决YYY问题"

# 推送代码到远程仓库
git push -u origin feature/360-module-name

# 在GitHub/GitLab上创建Pull Request/Merge Request进行代码审查
```

### 11.3 代码审查通过后的操作

```bash
# 切换到主分支
git checkout master
\# 拉取最新代码（包含合并后的更改）
git pull

# 删除本地功能分支（可选）
git branch -d feature/360-module-name
```

### 11.4 定期更新功能分支

```bash
# 切换到主分支
git checkout master
\# 拉取最新代码
git pull

# 切换回功能分支
git checkout feature/360-module-name

# 合并主分支的更新
git merge master

# 如果有冲突，解决冲突后提交
git add .
git commit -m "解决合并冲突"

# 推送更新到远程仓库
git push
```

## 十二、常见问题解决

### 12.1 合并冲突解决

```bash
# 查看冲突文件
git status

# 打开冲突文件，手动解决标记的冲突部分
# 冲突部分会类似这样：
# <<<<<<< HEAD
# 你的代码
# =======
# 合并的代码
# >>>>>>> branch-name

# 解决完冲突后，标记冲突已解决
git add .

# 提交解决冲突的更改
git commit -m "解决合并冲突"
```

### 12.2 忘记添加某些文件到提交

```bash
# 添加遗漏的文件
git add missed-file.txt

# 补充提交，不会创建新的提交记录
git commit --amend --no-edit

# 注意：如果已经推送了提交，需要强制推送
# 警告：强制推送会覆盖远程分支的历史，谨慎使用！
# git push --force
```

---
文档版本：v1.0
更新日期：2023-XX-XX