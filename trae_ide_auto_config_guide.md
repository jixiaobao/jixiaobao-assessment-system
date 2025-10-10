# Trae CN IDE 规则文件自动执行配置指南

## 手动配置Trae CN IDE启动时自动执行规则文件

是的，您可以手动配置Trae CN IDE在启动时自动执行`d:\RuoYi-Vue-master\trae_ai_general_rules.js`文件。以下是几种配置方法：

### 方法一：IDE启动脚本配置

1. 打开Trae CN IDE的设置或配置目录
2. 找到启动脚本或初始化配置文件
3. 添加以下内容：
   ```javascript
   // 自动加载Trae AI规则文件
   const rulesPath = "d:\\RuoYi-Vue-master\\trae_ai_general_rules.js";
   try {
     require(rulesPath);
     console.log("✅ Trae AI规则文件已成功加载");
   } catch (e) {
     console.error("❌ 加载Trae AI规则文件失败:", e);
   }
   ```

### 方法二：IDE插件机制

1. 检查Trae CN IDE是否支持自定义插件或扩展
2. 创建一个简单的插件，在插件初始化时加载规则文件
3. 安装并启用该插件

### 方法三：配置文件修改

1. 查找Trae CN IDE的配置文件（通常在用户目录或IDE安装目录下）
2. 找到`autoLoad`或`startupScripts`相关配置项
3. 添加规则文件路径到配置中

### 方法四：通过环境变量

1. 设置环境变量`TRAE_CN_STARTUP_SCRIPT`指向规则文件路径
2. 重启Trae CN IDE让环境变量生效

## 验证配置是否成功

配置完成后，启动Trae CN IDE并查看控制台输出。如果配置成功，您将看到规则文件执行时输出的ASCII艺术块和规则加载信息。

## 备用方案

如果上述配置方法不可用，您可以：

1. 创建一个简单的引导脚本`__trae_cn_bootstrap__.js`放在项目根目录
2. 在IDE启动后手动运行该引导脚本
3. 引导脚本内容：
   ```javascript
   /**
    * Trae CN IDE 引导脚本
    * 手动触发规则文件加载
    */
   try {
     console.log("🚀 开始加载Trae AI规则文件...");
     require('./trae_ai_general_rules.js');
     console.log("✅ Trae AI规则文件加载完成");
   } catch (e) {
     console.error("❌ 加载规则文件失败:", e);
   }
   ```

## 注意事项

- 确保文件路径正确无误
- 检查文件权限，确保IDE有权限读取该文件
- 不同版本的Trae CN IDE可能有不同的配置方式
- 如果配置后不生效，可以尝试多种方法组合使用

## trae_ai_general_rules.js文件特性

当前的规则文件已经内置了多种自动执行机制：

- 直接执行模式（四层执行保障）
- 全局标记系统供IDE识别
- 多种初始化函数接口
- 支持CommonJS和ES模块环境
- 提供强烈的视觉反馈输出

即使不进行额外配置，IDE也可能通过识别文件名或全局标记自动执行此文件。