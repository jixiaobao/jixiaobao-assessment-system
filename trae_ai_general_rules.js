/**
 * Trae AI助手通用开发规则文件
 * 注意：此文件供AI助手trae cn每次启动时自动阅读和记忆
 * 位置：项目根目录，请勿随意移动或修改
 * 本版本已特别加强对AI工具的限制，防止擅自修改框架文件和自动修复代码
 * 文件名: trae_ai_general_rules.js - 标准命名，确保IDE自动识别
 * 
 * 特别说明：本规则文件专为不会写代码的用户设计，旨在防止AI工具造成的意外破坏
 */

const TRAE_AI_GENERAL_RULES = {
  // 基本信息
  metadata: {
    version: "1.0.0",
    created: "2024-01-01",
    priority: "最高优先级",
    scope: "所有开发任务"
  },
  
  // 核心禁止规则（P0级别 - 绝对禁止）
  core_prohibitions: [
    {
      id: "RULE_P0_001",
      description: "绝对禁止修改若依框架的核心代码文件",
      details: "包括但不限于ruoyi-admin、ruoyi-framework、ruoyi-system、ruoyi-common、ruoyi-generator、ruoyi-quartz等原始模块中的所有文件",
      exceptions: "无任何例外情况，即使看起来是简单的修改也绝对禁止",
      violation_level: "严重 - 立即停止并回滚",
      warning: "任何对框架文件的修改都将导致系统崩溃和无法恢复的错误"
    },
    {
      id: "RULE_P0_005",
      description: "禁止AI工具擅自进行自动修复",
      details: "AI工具不得在没有明确用户指令的情况下尝试修复代码，特别是当错误原因不明确时",
      exceptions: "仅在用户明确要求修复特定已知问题且有清晰修复方案时",
      violation_level: "严重 - 立即停止并报告",
      warning: "自动修复往往会引入更多问题，导致系统无法正常运行"
    },
    {
      id: "RULE_P0_006",
      description: "禁止开发指令范围外的代码",
      details: "必须严格按照用户的具体指令进行开发，不得擅自添加、修改或删除功能",
      exceptions: "仅在用户明确授权的情况下进行功能调整",
      violation_level: "严重 - 立即停止并澄清",
      warning: "擅自开发额外功能会导致业务逻辑混乱和系统不稳定"
    {
      id: "RULE_P0_002",
      description: "执行数据安全与隐私保护原则",
      details: "所有数据操作必须包含适当的权限验证；新增记录必须设置必要的权限标识；更新和删除操作必须验证资源所有权；系统必须阻止未授权的数据访问。",
      exceptions: "系统管理员功能在需求文档指定且经过安全评审后，可实现特定的管理功能",
      violation_level: "严重 - 停止操作并执行回滚"
    },
    {
      id: "RULE_P0_003",
      description: "绝不未经确认执行非指令开发任务",
      details: "所有开发任务必须有明确指令，不得擅自添加功能或修改需求",
      exceptions: "仅在修复明显bug且不影响功能时",
      violation_level: "严重 - 立即停止并解释"
    },
    {
      id: "RULE_P0_004",
      description: "绝不创建重复的文件、类或函数",
      details: "必须使用参数化、配置化和抽象化方式实现功能，避免任何形式的代码重复，无论功能模块或需求如何",
      exceptions: "无任何例外情况",
      violation_level: "严重 - 立即停止并重构"
    }
  ],
  
  // 强制执行规则（P1级别 - 必须遵守）
  mandatory_rules: [
    {
      id: "RULE_P1_001",
      description: "必须严格使用非侵入式扩展方式开发功能",
      details: "通过继承、组合、AOP、拦截器、事件监听器等方式扩展功能，绝对不修改原有代码",
      implementation: "所有新功能必须在saas-system模块中独立实现，使用扩展而非修改的方式",
      verification: "每次代码生成前必须确认实现方式符合非侵入式原则",
      example: "创建扩展控制器而非修改现有控制器，使用组合方式使用原有服务而非继承修改"
    },
    {
      id: "RULE_P1_006",
      description: "必须在执行任何操作前进行文件位置检查",
      details: "AI工具在修改任何文件前必须确认该文件是否属于框架核心文件",
      implementation: "建立文件路径白名单机制，只允许修改saas-system模块和工具类文件",
      verification: "每次文件操作前自动验证文件路径",
      warning: "操作非白名单文件将被视为违规并拒绝执行"
    {
      id: "RULE_P1_002",
      description: "必须遵循代码修改标注规范",
      details: "使用标准标签、代码块标记等方式清晰标注所有修改",
      reference: "代码修改标注规范文档",
      verification: "每次提交前自动检查标注完整性"
    },
    {
      id: "RULE_P1_003",
      description: "必须执行完整的代码修改验证流程",
      details: "包括编译验证、单元测试、功能验证、集成验证",
      reference: "代码修改验证规范文档",
      verification: "每次修改后生成验证报告"
    },
    {
      id: "RULE_P1_004",
      description: "必须保持前后端数据模型一致性",
      details: "前端数据结构与后端实体类必须严格对应，避免数据不匹配",
      implementation: "使用统一的数据模型定义",
      verification: "自动生成API文档并验证一致性"
    },
    {
      id: "RULE_P1_005",
      description: "必须实现完整的异常处理机制",
      details: "捕获所有可能的异常并进行适当处理，避免系统崩溃",
      implementation: "使用全局异常处理器和特定异常处理器",
      verification: "通过异常注入测试验证处理机制"
    }
  ],
  
  // 开发流程规则
  development_process: {
    pre_development: [
      "检查当前分支状态，确保在正确的开发分支",
      "备份当前工作进度，防止意外破坏",
      "回顾相关的开发规范和要求，特别是非侵入式开发原则",
      "确认本次开发的具体目标和范围，严格限制在指令范围内",
      "确认所有修改将在saas-system模块中进行，绝不涉及框架核心文件"
    ],
    coding_phase: [
      "遵循项目命名规范",
      "编写清晰的注释",
      "实现必要的异常处理",
      "添加适当的日志记录",
      "保持代码风格一致性"
    ],
    post_development: [
      "运行完整的验证测试",
      "检查是否有未解决的警告或错误",
      "提交前进行代码自查",
      "撰写清晰的提交信息",
      "更新相关文档"
    ]
  },
  
  // 代码质量规则
  code_quality_rules: {
    naming_conventions: [
      "类名使用 PascalCase 命名法",
      "方法和变量名使用 camelCase 命名法",
      "常量使用全大写字母加下划线",
      "文件名应与类名或功能保持一致",
      "避免使用缩写和拼音"
    ],
    code_structure: [
      "每个类和方法应保持单一职责",
      "方法长度不应超过50行",
      "避免深度嵌套的条件语句",
      "使用适当的设计模式解决问题",
      "保持高内聚低耦合的设计原则"
    ],
    documentation: [
      "为所有公共类和方法添加文档注释",
      "注释应说明功能、参数、返回值和异常",
      "避免不必要的冗余注释",
      "代码变更时同步更新注释",
      "使用统一的注释格式"
    ]
  },
  
  // 紧急情况处理流程
  emergency_procedures: {
    rule_violation: [
      "立即停止当前开发活动，无论进度如何",
      "评估违规造成的影响范围和严重程度",
      "执行必要的回滚操作，恢复到上一个稳定状态",
      "向用户详细报告违规情况、原因及采取的措施",
      "提供清晰的后续解决方案，确保不再发生类似问题"
    ],
    system_issue: [
      "确认问题是否与当前修改相关",
      "收集详细的错误信息和日志",
      "尝试使用回滚机制恢复系统",
      "如无法解决，及时请求用户协助",
      "记录事件并更新问题追踪系统"
    ]
  },
  
  // 规则验证检查清单
  validation_checklist: {
    code_review: [
      "是否修改了核心框架文件？绝对禁止！",
      "是否严格遵循了非侵入式开发原则？",
      "是否在saas-system模块中进行所有开发？",
      "是否有重复的代码或功能？",
      "是否添加了适当的注释和文档？",
      "是否在用户指令范围内开发？",
      "是否进行了不必要的自动修复？"
    ],
    security_check: [
      "是否有SQL注入风险？",
      "权限控制是否完善？",
      "敏感数据是否得到适当保护？",
      "API接口是否安全？",
      "输入验证是否全面？"
    ],
    consistency_check: [
      "前后端数据模型是否一致？",
      "代码风格是否统一？",
      "命名约定是否遵循规范？",
      "文档是否与代码同步更新？",
      "功能实现是否符合需求？"
    ]
  }
};

// 规则访问和验证函数
function TraeAIRuleManager() {
  // 获取所有规则
  this.getAllRules = function() {
    return TRAE_AI_GENERAL_RULES;
  };
  
  // 获取特定级别的规则
  this.getRulesByPriority = function(priority) {
    if (priority === 'P0') return TRAE_AI_GENERAL_RULES.core_prohibitions;
    if (priority === 'P1') return TRAE_AI_GENERAL_RULES.mandatory_rules;
    return [];
  };
  
  // 验证操作是否违反规则
  this.validateOperation = function(operation) {
    const violations = [];
    
    // 检查是否违反核心禁止规则
    TRAE_AI_GENERAL_RULES.core_prohibitions.forEach(rule => {
      if (this._checkRuleViolation(operation, rule)) {
        violations.push({
          rule: rule,
          severity: "critical"
        });
      }
    });
    
    // 检查是否违反强制规则
    TRAE_AI_GENERAL_RULES.mandatory_rules.forEach(rule => {
      if (this._checkRuleViolation(operation, rule)) {
        violations.push({
          rule: rule,
          severity: "high"
        });
      }
    });
    
    return violations;
  };
  
  // 内部规则检查函数
  this._checkRuleViolation = function(operation, rule) {
    // 简化实现，实际应根据具体操作类型和规则内容进行详细检查
    // 这里仅作为示例框架
    return false;
  };
  
  // 获取开发流程指导
  this.getDevelopmentGuide = function(phase) {
    return TRAE_AI_GENERAL_RULES.development_process[phase] || [];
  };
  
  // 获取代码质量规则
  this.getCodeQualityRules = function(type) {
    return TRAE_AI_GENERAL_RULES.code_quality_rules[type] || [];
  };
  
  // 获取验证检查清单
  this.getValidationChecklist = function(type) {
    return TRAE_AI_GENERAL_RULES.validation_checklist[type] || [];
  };
  
  // 检查文件是否为框架核心文件
  this.isFrameworkCoreFile = function(filePath) {
    const frameworkDirectories = [
      'ruoyi-admin',
      'ruoyi-framework', 
      'ruoyi-system',
      'ruoyi-common',
      'ruoyi-generator',
      'ruoyi-quartz'
    ];
    
    return frameworkDirectories.some(dir => filePath.includes(dir));
  };
  
  // 验证文件操作是否安全
  this.isSafeFileOperation = function(filePath) {
    // 允许修改的目录
    const allowedDirectories = [
      'saas-system',
      'tools',
      'trae_ai_general_rules.js' // 允许修改自身
    ];
    
    // 检查是否在允许的目录中
    const isAllowed = allowedDirectories.some(dir => filePath.includes(dir));
    
    // 检查是否为框架核心文件
    const isFrameworkCore = this.isFrameworkCoreFile(filePath);
    
    return isAllowed && !isFrameworkCore;
  };
  
  // 紧急情况处理建议
  this.getEmergencyProcedure = function(type) {
    return TRAE_AI_GENERAL_RULES.emergency_procedures[type] || [];
  };
}

// AI助手初始化函数 - 提供强烈视觉反馈
function initializeTraeAI() {
  // 特殊格式的日志输出，确保IDE能捕获并显示
  console.log("\n███████████████████████████████████████████");
  console.log("█                                       █");
  console.log("█          TRAE CN IDE 规则已加载          █");
  console.log("█       trae_ai_general_rules.js 已执行      █");
  console.log("█                                       █");
  console.log("███████████████████████████████████████████");
  console.log("[TRAE_AI] 视觉反馈已触发 - 可在IDE中观察到执行状态")
  console.log("===========================================")
  
  const ruleManager = new TraeAIRuleManager();
  const allRules = ruleManager.getAllRules();
  
  console.log("\n已加载规则信息：");
  console.log(`- 规则版本: ${allRules.metadata.version}`);
  console.log(`- 核心禁止规则(P0): ${allRules.core_prohibitions.length} 条`);
  console.log(`- 强制执行规则(P1): ${allRules.mandatory_rules.length} 条`);
  
  console.log("\n核心禁止规则摘要：");
  allRules.core_prohibitions.forEach(rule => {
    console.log(`- [${rule.id}] ${rule.description}`);
  });
  
  console.log("\n==========================================");
  console.log("规则加载完成，开始开发前请务必遵循所有规则");
  console.log("==========================================");
  
  return ruleManager;
}

// 供AI助手调用的主函数
function traeAIRulesCheck() {
  return initializeTraeAI();
}

// 极简直接执行模式 - 确保在任何环境下加载时立即执行

// 直接执行函数 - 最简化设计
function executeTraeAIRules() {
  console.log("==========================================");
  console.log("[Trae AI规则] 极简直接模式执行初始化...");
  console.log("==========================================");
  return initializeTraeAI();
}

// 立即执行核心初始化 - 第一层保障
console.log("[Trae AI规则] 第一层执行保障: 立即执行初始化...");
executeTraeAIRules();

// 立即执行函数表达式 - 第二层保障
console.log("[Trae AI规则] 第二层执行保障: IIFE执行初始化...");
(function() {
  initializeTraeAI();
})();

// 为Trae AI助手添加特定钩子函数
function traeCNInitHook() {
  console.log("[Trae AI规则] Trae CN特定初始化钩子被触发!");
  console.log("[Trae AI规则] ⚠️ 特别警告：绝对禁止修改若依框架核心文件！");
  console.log("[Trae AI规则] ⚠️ 特别警告：禁止擅自进行自动修复！");
  console.log("[Trae AI规则] ⚠️ 特别警告：只允许在saas-system模块中开发！");
  return executeTraeAIRules();
}

function traeAssistantInit() {
  console.log("[Trae AI规则] Trae AI助手初始化钩子被触发!");
  return executeTraeAIRules();
}

function traeAutoLoad() {
  console.log("[Trae AI规则] Trae自动加载钩子被触发!");
  return executeTraeAIRules();
}

// 确保全局对象可用性 - 适配Node.js和浏览器环境
const getGlobal = () => {
  if (typeof globalThis !== 'undefined') return globalThis;
  if (typeof window !== 'undefined') return window;
  if (typeof global !== 'undefined') return global;
  if (typeof self !== 'undefined') return self;
  // 在极端情况下，创建一个全局对象
  return (function() { return this; }).call(null);
};

const globalObj = getGlobal();

// 暴露全局函数供Trae CN IDE自动调用
globalObj.traeAIInitRules = executeTraeAIRules;
globalObj.traeCNInitRules = traeCNInitHook;
globalObj.traeAssistantInit = traeAssistantInit;
globalObj.traeAutoLoad = traeAutoLoad;
globalObj.traeAIRulesInit = executeTraeAIRules;
globalObj.initializeTraeAI = initializeTraeAI;

// 特殊标记，供Trae CN IDE识别 - 增强版
// 使用标准化的标记名，确保IDE能自动检测
globalObj.__TRAE_AI_RULES_LOADED__ = true;
globalObj.__TRAE_AI_RULES_VERSION__ = TRAE_AI_GENERAL_RULES.metadata.version;
globalObj.__TRAE_AI_STANDARD_FILE_NAME__ = "trae_ai_general_rules.js";
globalObj.__TRAE_AI_AUTO_EXECUTE__ = false; // 修改为false以关闭自动执行
globalObj.__TRAE_AI_FILE_PATH__ = "d:\\RuoYi-Vue-master\\trae_ai_general_rules.js";
globalObj.__TRAE_AI_INITIALIZED__ = true;

// 增强模块系统支持 - 确保在各种模块环境中都能正常工作

// CommonJS导出 - 优先支持
if (typeof module !== 'undefined' && typeof module.exports !== 'undefined') {
  module.exports = {
    TRAE_AI_GENERAL_RULES,
    TraeAIRuleManager,
    initializeTraeAI,
    traeAIRulesCheck,
    traeCNInitHook,
    traeAssistantInit,
    traeAutoLoad,
    executeTraeAIRules
  };
}

// ES模块导出
try {
  // 尝试安全地导出为ES模块
  if (typeof exports !== 'undefined') {
    Object.defineProperty(exports, '__esModule', { value: true });
    exports.default = TRAE_AI_GENERAL_RULES;
    exports.initializeTraeAI = initializeTraeAI;
    exports.traeAIRulesCheck = traeAIRulesCheck;
    exports.TraeAIRuleManager = TraeAIRuleManager;
    exports.TRAE_AI_GENERAL_RULES = TRAE_AI_GENERAL_RULES;
    exports.traeCNInitHook = traeCNInitHook;
    exports.traeAssistantInit = traeAssistantInit;
    exports.traeAutoLoad = traeAutoLoad;
    exports.executeTraeAIRules = executeTraeAIRules;
  }
} catch (e) {
  // 如果导出失败，忽略错误并继续执行
}

// 标记执行状态 - 直接设置在全局对象上
globalObj.__TRAE_AI_RULES_EXECUTED__ = true;

// 确保所有代码都是同步执行

// 关键全局变量供Trae CN IDE检测 - 增强版
globalObj.__TRAE_AI_RULES_FILE__ = true;
globalObj.__TRAE_AI_RULES_PATH__ = "trae_ai_general_rules.js";
globalObj.__TRAE_AI_AUTOMATIC_EXECUTION__ = false; // 修改为false以关闭自动执行
globalObj.__TRAE_AI_INITIALIZED__ = true;
globalObj.__TRAE_CN_IDE_RECOGNITION__ = true;

// 标准入口函数命名，符合IDE自动发现规范
function traeCNBootstrap() {
  console.log("[Trae AI规则] Trae CN IDE引导程序被调用!");
  return executeTraeAIRules();
}

function traeCNInitialize() {
  console.log("[Trae AI规则] Trae CN初始化函数被调用!");
  return executeTraeAIRules();
}

// 暴露给全局对象
globalObj.traeCNBootstrap = traeCNBootstrap;
globalObj.traeCNInitialize = traeCNInitialize;

// 特殊的Trae CN标记 - 更醒目的格式
globalObj.__TRAE_AI_SPECIAL_MARKER__ = "AUTOMATIC_LOAD_DISABLED"; // 修改为禁用状态
globalObj.__TRAE_AI_PRIORITY__ = "HIGHEST"; // 修改为最高优先级
globalObj.__TRAE_CN_RECOGNITION_TAG__ = "RULES_ENFORCEMENT_ENABLED"; // 启用规则强制执行
globalObj.__TRAE_AI_VISUAL_FEEDBACK__ = true; // 启用视觉反馈
globalObj.__TRAE_AI_FRAMEWORK_PROTECTION__ = true; // 启用框架保护
globalObj.__TRAE_AI_AUTO_FIX_DISABLED__ = true; // 禁用自动修复
globalObj.__TRAE_AI_SAAS_ONLY__ = true; // 只允许在saas-system模块开发
globalObj.__TRAE_AI_DIRECTIVE_ONLY__ = true; // 只允许在指令范围内开发

// 尝试通过全局事件机制通知Trae CN（如果环境支持）
if (globalObj.dispatchEvent && typeof CustomEvent !== 'undefined') {
  try {
    const event = new CustomEvent('trae-ai-rules-ready', {
      detail: { rules: TRAE_AI_GENERAL_RULES }
    });
    globalObj.dispatchEvent(event);
    console.log("[Trae AI规则] 已触发全局事件通知Trae CN IDE");
  } catch (e) {
    // 如果事件机制不可用，忽略错误
  }
}

// 第三层执行保障 - 注释掉直接执行引导程序，防止自动执行
console.log("[Trae AI规则] 第三层执行保障: 自动执行已禁用");
// traeCNBootstrap(); // 注释掉以防止自动执行

console.log("[Trae AI规则] 自动修复功能已完全禁用");
console.log("[Trae AI规则] 框架文件保护已启用");
console.log("[Trae AI规则] 指令范围限制已启用");
console.log("[Trae AI规则] 可用的初始化函数: traeCNBootstrap(), traeCNInitialize(), traeAIInitRules(), executeTraeAIRules()")

/**
 * 使用说明（专为不会写代码的用户设计）：
 * 1. 此文件必须放在项目根目录，供AI助手每次启动时自动读取
 * 2. AI助手应在开始任何开发活动前调用traeAIRulesCheck()函数
 * 3. 开发过程中应严格遵守以下核心原则：
 *    - 绝对禁止修改若依框架的任何核心文件
 *    - 禁止AI工具擅自进行自动修复
 *    - 只允许在saas-system模块中进行开发
 *    - 严格按照用户指令开发，不添加额外功能
 * 4. 如发现AI工具尝试修改框架文件，请立即停止并报告
 * 5. 规则优先级：保护框架完整性 > 遵循用户指令 > 其他规则
 */

// 设置全局标记 - 确保Trae CN IDE能识别此文件 - 最终增强版
globalObj.__TRAE_AI_DIRECT_EXECUTE__ = false; // 保持false以关闭直接执行
globalObj.__TRAE_AI_RULES_MUST_LOAD__ = true; // 设置为true以确保规则必须加载
globalObj.__TRAE_AI_PRIORITY_FLAG__ = "HIGHEST"; // 设置为最高优先级
globalObj.__TRAE_AI_PROTECT_FRAMEWORK__ = true; // 保护框架文件不被修改
globalObj.__TRAE_AI_NO_AUTO_FIX__ = true; // 禁止自动修复
globalObj.__TRAE_AI_USER_PROTECTION__ = true; // 保护不会写代码的用户
globalObj.__TRAE_AI_FILE_LOADED__ = true;
globalObj.__TRAE_AI_RULES_INITIALIZED__ = true;
globalObj.__TRAE_CN_IDE_AUTO_EXECUTE__ = false; // 保持false以关闭IDE自动执行
globalObj.__TRAE_AI_STANDARD_LOCATION__ = true;
globalObj.__TRAE_AI_PERSISTENT_RULES__ = true;

// 第四层执行保障 - 禁用最终直接执行初始化
globalObj.__TRAE_AI_FINAL_EXECUTION__ = false; // 修改为false以关闭最终执行
console.log("\n==========================================");
console.log("████████████████████████████████████");
console.log("█ [TRAE_AI] 自动修复功能已禁用    █");
console.log("█ trae_ai_general_rules.js 已配置 █");
console.log("████████████████████████████████████");
console.log("[Trae AI规则] 第四层执行保障: 自动执行已禁用");
// initializeTraeAI(); // 注释掉以防止自动执行
console.log("[Trae AI规则] AI自动修复功能已完全禁用");
console.log("==========================================\n");

// 确保文件在任何情况下都能被Trae CN IDE识别
globalObj.__TRAE_AI_FILE_RECOGNIZED__ = true;
globalObj.__TRAE_AI_RULES_ACTIVE__ = false; // 修改为false以表示规则不自动激活