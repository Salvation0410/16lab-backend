Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$workspaceRoot = Split-Path -Parent $PSScriptRoot
$utf8NoBom = [System.Text.UTF8Encoding]::new($false)

$phraseMap = @{
    "admin ai record" = "后台 AI 记录"
    "admin audit log" = "后台审计日志"
    "admin broadcast notification" = "后台广播通知"
    "admin comment" = "后台评论"
    "admin community" = "后台社区"
    "admin dashboard" = "后台看板"
    "admin mbti question" = "后台 MBTI 题目"
    "admin notification" = "后台通知"
    "admin personality variant" = "后台人格变体"
    "admin personality" = "后台人格"
    "admin post audit" = "后台帖子审核"
    "admin post" = "后台帖子"
    "admin report" = "后台举报"
    "admin sensitive word" = "后台敏感词"
    "admin statistics" = "后台统计"
    "admin tag" = "后台标签"
    "admin update notification" = "后台通知更新"
    "admin user" = "后台用户"
    "ai chat message" = "AI 对话消息"
    "ai chat" = "AI 对话"
    "ai conversation" = "AI 会话"
    "ai message" = "AI 消息"
    "ai reply" = "AI 回复"
    "audit reject" = "审核驳回"
    "auth" = "认证"
    "captcha" = "验证码"
    "comment" = "评论"
    "community follow" = "社区关注"
    "community post" = "社区帖子"
    "community" = "社区"
    "create ai conversation" = "创建 AI 会话"
    "create comment" = "创建评论"
    "create post" = "创建帖子"
    "create report" = "创建举报"
    "email code login" = "邮箱验证码登录"
    "email register" = "邮箱注册"
    "favorite" = "收藏"
    "file" = "文件"
    "follow" = "关注"
    "interaction" = "互动"
    "jwt authentication" = "JWT 认证"
    "jwt token" = "JWT 令牌"
    "like record" = "点赞记录"
    "login user" = "登录用户"
    "login" = "登录"
    "mbti history" = "MBTI 历史"
    "mbti knowledge" = "MBTI 知识"
    "mbti option" = "MBTI 选项"
    "mbti prompt" = "MBTI 提示词"
    "mbti question" = "MBTI 题目"
    "mbti result" = "MBTI 结果"
    "mbti test answer" = "MBTI 测试答案"
    "mbti test record" = "MBTI 测试记录"
    "mbti test" = "MBTI 测试"
    "message" = "消息"
    "minimax" = "Minimax"
    "mybatis plus" = "MyBatis Plus"
    "notification" = "通知"
    "oss" = "OSS"
    "password login" = "密码登录"
    "personality card" = "人格卡片"
    "personality detail" = "人格详情"
    "personality type" = "人格类型"
    "personality variant" = "人格变体"
    "personality" = "人格"
    "post audit" = "帖子审核"
    "post card" = "帖子卡片"
    "post detail" = "帖子详情"
    "post image" = "帖子图片"
    "post status" = "帖子状态"
    "post submit" = "帖子提交"
    "post tag" = "帖子标签"
    "post version tag" = "帖子版本标签"
    "post version" = "帖子版本"
    "post" = "帖子"
    "process report" = "处理举报"
    "report query" = "举报查询"
    "report" = "举报"
    "search post" = "帖子搜索"
    "search user" = "用户搜索"
    "search" = "搜索"
    "security" = "安全"
    "send email code" = "发送邮箱验证码"
    "sensitive word" = "敏感词"
    "set password" = "设置密码"
    "submit mbti test" = "提交 MBTI 测试"
    "tag" = "标签"
    "toggle result" = "切换结果"
    "update mbti" = "更新 MBTI"
    "update post" = "更新帖子"
    "update profile" = "更新资料"
    "user home" = "用户主页"
    "user mbti history" = "用户 MBTI 历史"
    "user profile" = "用户资料"
    "user role" = "用户角色"
    "user status" = "用户状态"
    "user" = "用户"
    "variant" = "变体"
}

$tokenMap = @{
    "admin" = "后台"
    "ai" = "AI"
    "answer" = "答案"
    "audit" = "审核"
    "auth" = "认证"
    "avatar" = "头像"
    "broadcast" = "广播"
    "captcha" = "验证码"
    "card" = "卡片"
    "chat" = "对话"
    "code" = "验证码"
    "comment" = "评论"
    "community" = "社区"
    "conversation" = "会话"
    "create" = "创建"
    "dashboard" = "看板"
    "data" = "数据"
    "detail" = "详情"
    "email" = "邮箱"
    "entity" = "实体"
    "favorite" = "收藏"
    "file" = "文件"
    "follow" = "关注"
    "handler" = "处理器"
    "history" = "历史"
    "home" = "主页"
    "hot" = "热门"
    "image" = "图片"
    "interaction" = "互动"
    "interceptor" = "拦截器"
    "jwt" = "JWT"
    "knowledge" = "知识"
    "label" = "标签"
    "like" = "点赞"
    "list" = "列表"
    "login" = "登录"
    "mapper" = "映射"
    "mbti" = "MBTI"
    "message" = "消息"
    "minimax" = "Minimax"
    "mybatis" = "MyBatis"
    "name" = "名称"
    "notification" = "通知"
    "object" = "对象"
    "option" = "选项"
    "oss" = "OSS"
    "page" = "分页"
    "password" = "密码"
    "pending" = "待处理"
    "personality" = "人格"
    "plus" = "Plus"
    "post" = "帖子"
    "process" = "处理"
    "profile" = "资料"
    "prompt" = "提示词"
    "public" = "公开"
    "question" = "题目"
    "reason" = "原因"
    "record" = "记录"
    "redis" = "Redis"
    "report" = "举报"
    "reply" = "回复"
    "result" = "结果"
    "role" = "角色"
    "search" = "搜索"
    "security" = "安全"
    "sensitive" = "敏感"
    "service" = "服务"
    "set" = "设置"
    "statistics" = "统计"
    "status" = "状态"
    "submit" = "提交"
    "summary" = "摘要"
    "system" = "系统"
    "tag" = "标签"
    "test" = "测试"
    "token" = "令牌"
    "toggle" = "切换"
    "type" = "类型"
    "unread" = "未读"
    "update" = "更新"
    "upload" = "上传"
    "url" = "URL"
    "user" = "用户"
    "utils" = "工具"
    "variant" = "变体"
    "version" = "版本"
    "view" = "浏览"
    "vo" = "视图对象"
    "word" = "词"
}

function Split-CamelCase([string]$value) {
    if ([string]::IsNullOrWhiteSpace($value)) {
        return ""
    }
    $value = [regex]::Replace($value, "([A-Z]+)([A-Z][a-z])", '$1 $2')
    $value = [regex]::Replace($value, "([a-z0-9])([A-Z])", '$1 $2')
    return ($value -replace "_", " ").Trim()
}

function Normalize-Key([string]$value) {
    if ([string]::IsNullOrWhiteSpace($value)) {
        return ""
    }
    return ([regex]::Replace($value.Trim().ToLowerInvariant(), "\s+", " "))
}

function Join-ZhTokens([string[]]$tokens) {
    $builder = New-Object System.Text.StringBuilder
    foreach ($token in $tokens) {
        if ([string]::IsNullOrWhiteSpace($token)) {
            continue
        }
        $current = $builder.ToString()
        $needSpace = $false
        if ($current.Length -gt 0) {
            $lastChar = $current[$current.Length - 1]
            $startsWithLatin = $token -match "^[A-Za-z0-9]"
            $endsWithLatin = [string]$lastChar -match "[A-Za-z0-9]"
            if ($startsWithLatin -or $endsWithLatin) {
                $needSpace = $true
            }
        }
        if ($needSpace) {
            [void]$builder.Append(" ")
        }
        [void]$builder.Append($token)
    }
    return $builder.ToString().Trim()
}

function Convert-PhraseZh([string]$phrase) {
    if ([string]::IsNullOrWhiteSpace($phrase)) {
        return ""
    }
    $normalized = Normalize-Key $phrase
    if ($phraseMap.ContainsKey($normalized)) {
        return $phraseMap[$normalized]
    }

    $parts = (Split-CamelCase $phrase) -split "\s+"
    $translated = New-Object System.Collections.Generic.List[string]
    foreach ($part in $parts) {
        $key = $part.ToLowerInvariant()
        if ($tokenMap.ContainsKey($key)) {
            $translated.Add($tokenMap[$key])
        } else {
            $translated.Add($part)
        }
    }

    $joined = Join-ZhTokens $translated.ToArray()
    return $joined
}

function Get-TypeName([string]$typeLine) {
    $match = [regex]::Match($typeLine, "\b(class|interface|enum|record)\s+([A-Za-z_][A-Za-z0-9_]*)")
    if ($match.Success) {
        return $match.Groups[2].Value
    }
    return ""
}

function Get-BaseTypeName([string]$typeName) {
    $base = $typeName `
        -replace "Controller$", "" `
        -replace "ServiceImpl$", "" `
        -replace "Service$", "" `
        -replace "Mapper$", "" `
        -replace "DTO$", "" `
        -replace "VO$", "" `
        -replace "Properties$", "" `
        -replace "Config$", "" `
        -replace "Filter$", "" `
        -replace "Provider$", "" `
        -replace "Utils$", "" `
        -replace "Application$", ""
    if ([string]::IsNullOrWhiteSpace($base)) {
        $base = $typeName
    }
    return $base
}

function Get-SubjectZh([string]$typeName) {
    $base = Get-BaseTypeName $typeName
    return Convert-PhraseZh $base
}

function Get-ClassCommentZh([string]$relativePath, [string]$typeLine) {
    $typeName = Get-TypeName $typeLine
    $subjectZh = Get-SubjectZh $typeName

    switch ($typeName) {
        "Lab16Application" { return "16Lab 后端的 Spring Boot 启动入口。" }
        "BusinessException" { return "封装业务异常信息的基础异常类型。" }
        "GlobalExceptionHandler" { return "统一处理后端抛出的全局异常。" }
        "Result" { return "后端统一接口响应对象。" }
        "PageResult" { return "后端统一分页响应对象。" }
    }

    if ($relativePath -match "\\controller\\") {
        return "处理$subjectZh相关请求的控制器。"
    }
    if ($relativePath -match "\\service\\impl\\") {
        return "实现$subjectZh相关业务逻辑的服务类。"
    }
    if ($relativePath -match "\\service\\") {
        return "定义$subjectZh相关业务能力的服务接口。"
    }
    if ($relativePath -match "\\mapper\\") {
        return "负责$subjectZh数据访问的 Mapper 接口。"
    }
    if ($relativePath -match "\\entity\\") {
        return "$subjectZh对应的持久化实体。"
    }
    if ($relativePath -match "\\dto\\") {
        return "$subjectZh请求参数对象。"
    }
    if ($relativePath -match "\\vo\\") {
        return "$subjectZh响应视图对象。"
    }
    if ($relativePath -match "\\config\\") {
        return "$subjectZh相关配置类。"
    }
    if ($relativePath -match "\\security\\") {
        return "$subjectZh相关的安全组件。"
    }
    if ($typeLine -match "\benum\b") {
        return "$subjectZh枚举定义。"
    }
    return "$subjectZh相关核心类型。"
}

function Needs-MethodComments([string]$relativePath, [string]$typeName) {
    if ($typeName -eq "Lab16Application") {
        return $true
    }
    return $relativePath -match "\\controller\\|\\service\\impl\\|\\security\\|\\config\\"
}

function Build-GenericComment([string]$action, [string]$target) {
    if ([string]::IsNullOrWhiteSpace($target)) {
        return "${action}处理逻辑。"
    }
    return "${action}${target}。"
}

function Get-MethodCommentZh([string]$methodName, [string]$subjectZh, [string]$relativePath) {
    switch -Regex ($methodName) {
        "^main$" { return "启动 Spring Boot 应用。" }
        "^captcha$" { return "生成登录图形验证码。" }
        "^sendEmailCode$" { return "发送邮箱验证码。" }
        "^registerByEmail$" { return "通过邮箱完成注册。" }
        "^passwordLogin$" { return "使用账号密码登录。" }
        "^emailCodeLogin$" { return "使用邮箱验证码登录。" }
        "^setPassword$" { return "设置登录密码。" }
        "^me$" { return "获取当前登录用户信息。" }
        "^logout$" { return "处理退出登录请求。" }
        "^togglePostLike$" { return "切换帖子点赞状态。" }
        "^toggleCommentLike$" { return "切换评论点赞状态。" }
        "^toggleFavorite$" { return "切换帖子收藏状态。" }
        "^toggleFollow$" { return "切换用户关注状态。" }
        "^toggleCommunityFollow$" { return "切换社区关注状态。" }
        "^hotPosts$" { return "查询热门帖子列表。" }
        "^followingPosts$" { return "查询关注用户的帖子列表。" }
        "^tagPosts$" { return "查询标签帖子列表。" }
        "^communityPosts$" { return "查询社区帖子列表。" }
        "^home$" { return "获取用户主页信息。" }
        "^mbtiHistory$" { return "获取 MBTI 历史记录。" }
        "^upload$" { return "上传文件。" }
        "^avatar$" { return "上传头像图片。" }
        "^postImage$" { return "上传帖子图片。" }
        "^questions$" { return "查询 MBTI 题目列表。" }
        "^questionDetail$" { return "查询题目详情。" }
        "^optionList$" { return "查询选项列表。" }
        "^submit$" {
            if ($subjectZh -like "*MBTI*") {
                return "提交 MBTI 测试答案。"
            }
            return "提交数据。"
        }
        "^record$" { return "查询记录详情。" }
        "^saveToProfile$" { return "将结果保存到用户资料。" }
        "^hot$" { return "查询热门帖子列表。" }
        "^following$" { return "查询关注流帖子列表。" }
        "^byTag$" { return "按标签查询帖子列表。" }
        "^view$" { return "记录帖子浏览次数。" }
        "^chat$" { return "处理对话消息并生成回复。" }
        "^messages$" { return "查询会话消息列表。" }
        "^markRead$" { return "标记通知为已读。" }
        "^markAllRead$" { return "标记全部通知为已读。" }
        "^unreadCount$" { return "统计未读通知数量。" }
        "^reasons$" { return "查询举报原因列表。" }
        "^page$" { return "分页查询$subjectZh数据。" }
        "^pending$" {
            if ($subjectZh -like "*审核*") {
                return "查询待审核列表。"
            }
            return "查询待处理列表。"
        }
        "^approve$" { return "执行审核通过操作。" }
        "^reject$" { return "执行驳回操作。" }
        "^disable$" { return "禁用目标数据。" }
        "^hide$" { return "隐藏目标数据。" }
        "^restore$" { return "恢复目标数据。" }
        "^ban$" { return "封禁目标用户。" }
        "^unban$" { return "解除目标用户封禁。" }
        "^broadcast$" { return "广播系统通知。" }
        "^statistics$" { return "查询统计数据。" }
        "^overview$" { return "查询概览数据。" }
        "^search$" { return "执行搜索。" }
        "^list$" { return "查询$subjectZh列表。" }
        "^detail$" {
            if ($subjectZh -eq "帖子") {
                return "查询帖子详情。"
            }
            return "查询$subjectZh详情。"
        }
        "^createQuestion$" { return "创建题目。" }
        "^updateQuestion$" { return "更新题目。" }
        "^deleteQuestion$" { return "删除题目。" }
        "^createOption$" { return "创建选项。" }
        "^updateOption$" { return "更新选项。" }
        "^deleteOption$" { return "删除选项。" }
        "^create$" { return "创建$subjectZh。" }
        "^reply$" { return "回复评论。" }
        "^delete$" { return "删除$subjectZh。" }
        "^edit$" { return "更新$subjectZh。" }
        "^updateProfile$" { return "更新用户资料。" }
        "^updateMbti$" { return "更新用户 MBTI 信息。" }
        "^increaseView$" { return "增加帖子浏览次数。" }
        "^listCurrentTagNames$" { return "查询当前版本的标签名称列表。" }
        "^listCurrentTagItems$" { return "查询当前版本的标签对象列表。" }
        "^buildAuthor$" { return "构建作者信息。" }
        "^buildCommunity$" { return "构建社区信息。" }
        "^createVersion$" { return "创建帖子版本记录。" }
        "^saveImages$" { return "保存图片列表。" }
        "^saveVersionTags$" { return "保存版本标签关联。" }
        "^findOrCreateTag$" { return "查找或创建标签。" }
        "^toVOWithReplies$" { return "转换为包含回复的评论视图对象。" }
        "^toConversationVO$" { return "转换为会话视图对象。" }
        "^toMessageVO$" { return "转换为消息视图对象。" }
        "^toPostCard$" { return "转换为帖子卡片对象。" }
        "^toCard$" { return "转换为卡片视图对象。" }
        "^toImageItem$" { return "转换为图片项对象。" }
        "^toTagItem$" { return "转换为标签项对象。" }
        "^toAdminVO$" { return "转换为后台视图对象。" }
        "^toUserVO$" { return "转换为用户视图对象。" }
        "^toPostVO$" { return "转换为帖子视图对象。" }
        "^toResult$" { return "转换为结果对象。" }
        "^toVariant$" { return "转换为人格变体对象。" }
        "^toMinimaxRole$" { return "转换为 Minimax 角色标识。" }
        "^toVO$" { return "转换为视图对象。" }
        "^fillCard$" { return "填充卡片展示信息。" }
        "^changePostStatus$" { return "变更帖子状态。" }
        "^adjustPublishedCounters$" { return "调整已发布统计数量。" }
        "^validateContent$" { return "校验内容是否合法。" }
        "^validateImage$" { return "校验图片是否合法。" }
        "^validateEmailCode$" { return "校验邮箱验证码是否有效。" }
        "^incrementPostCommentCount$" { return "更新帖子评论数量。" }
        "^incrementCommunityPostCount$" { return "更新社区帖子数量。" }
        "^incrementUserPostCount$" { return "更新用户发帖数量。" }
        "^notifyIfNotSelf$" { return "在非本人操作时发送通知。" }
        "^safeTitle$" { return "返回安全可展示的标题。" }
        "^buildLogin$" { return "构建登录响应。" }
        "^assertEmailCode$" { return "校验邮箱验证码是否有效。" }
        "^randomNumericCode$" { return "生成随机数字验证码。" }
        "^generateCaptchaImage$" { return "生成验证码图片。" }
        "^emailCodeKey$" { return "生成邮箱验证码缓存键。" }
        "^sendEmail$" { return "发送验证码邮件。" }
        "^sceneLabel$" { return "获取业务场景标签。" }
        "^createToken$" { return "创建 JWT 令牌。" }
        "^parseToken$" { return "解析 JWT 令牌。" }
        "^getCurrentUserId$" { return "获取当前登录用户 ID。" }
        "^requireUserId$" { return "获取当前登录用户 ID，不存在时抛出异常。" }
        "^mybatisPlusInterceptor$" { return "创建 MyBatis Plus 拦截器。" }
        "^passwordEncoder$" { return "创建密码编码器。" }
        "^getAuthorities$" { return "返回权限集合。" }
        "^getPassword$" { return "返回密码摘要。" }
        "^isAccountNonExpired$" { return "判断账号是否未过期。" }
        "^isAccountNonLocked$" { return "判断账号是否未锁定。" }
        "^isCredentialsNonExpired$" { return "判断凭证是否未过期。" }
        "^isEnabled$" { return "判断账号是否启用。" }
        "^buildPrompt$" { return "构建人格提示词。" }
        "^buildSystemPrompt$" { return "构建系统提示词。" }
        "^buildKnowledgeContext$" { return "构建知识上下文。" }
        "^normalizeType$" { return "规范化人格类型编码。" }
        "^appendLine$" { return "追加一行文本。" }
        "^nullToEmpty$" { return "将空值转换为空字符串。" }
        "^recentHistory$" { return "获取最近的历史消息。" }
        "^normalizeMbti$" { return "规范化 MBTI 类型。" }
        "^requireOwner$" { return "校验归属关系并返回会话对象。" }
        "^saveConversationTurn$" { return "保存本轮会话消息。" }
        "^resolveEndpoint$" { return "解析服务端点地址。" }
        "^normalizeEndpoint$" { return "规范化服务端点地址。" }
        "^buildObjectName$" { return "构建对象存储文件名。" }
        "^sanitizeFolder$" { return "清理目录名称。" }
        "^buildPublicUrl$" { return "构建公开访问地址。" }
        "^findType$" { return "查找人格类型。" }
        "^hitWords$" { return "识别命中的敏感词列表。" }
        "^truncate$" { return "截断超长文本内容。" }
        "^targetSummary$" { return "构建举报目标摘要。" }
        "^reasonLabel$" { return "获取举报原因标签。" }
        "^nonNegative$" { return "将数值限制为非负。" }
        "^addProfileCount$" { return "更新用户资料统计字段。" }
        "^profile$" { return "获取用户资料。" }
        "^userHome$" { return "获取用户主页信息。" }
        "^userPosts$" { return "获取用户帖子列表。" }
        "^userFavorites$" { return "获取用户收藏列表。" }
        "^getByCode$" { return "根据编码获取结果。" }
        "^parseStart$" { return "解析开始时间。" }
        "^parseEnd$" { return "解析结束时间。" }
        "^extension$" { return "获取文件扩展名。" }
        "^returnsPost$" { return "返回帖子对象。" }
        "^returnsVariant$" { return "返回人格变体对象。" }
        "^returnsCommunity$" { return "返回社区对象。" }
        "^returnsNotification$" { return "返回通知对象。" }
        "^returnsQuestion$" { return "返回题目对象。" }
        "^returnsOption$" { return "返回选项对象。" }
        "^returnsTag$" { return "返回标签对象。" }
        "^returnsWord$" { return "返回敏感词对象。" }
        "^returnsUser$" { return "返回用户对象。" }
        default {
            if ($methodName.StartsWith("get")) {
                $target = Convert-PhraseZh ($methodName.Substring(3))
                return "获取$target。"
            }
            if ($methodName.StartsWith("list")) {
                $target = Convert-PhraseZh ($methodName.Substring(4))
                if ([string]::IsNullOrWhiteSpace($target)) {
                    return "查询列表数据。"
                }
                return "查询$target列表。"
            }
            if ($methodName.StartsWith("save")) {
                $target = Convert-PhraseZh ($methodName.Substring(4))
                return "保存$target。"
            }
            if ($methodName.StartsWith("build")) {
                $target = Convert-PhraseZh ($methodName.Substring(5))
                return "构建$target。"
            }
            if ($methodName.StartsWith("validate")) {
                $target = Convert-PhraseZh ($methodName.Substring(8))
                return "校验$target。"
            }
            if ($methodName.StartsWith("create")) {
                $target = Convert-PhraseZh ($methodName.Substring(6))
                if ([string]::IsNullOrWhiteSpace($target)) {
                    return "创建数据。"
                }
                return "创建$target。"
            }
            if ($methodName.StartsWith("update")) {
                $target = Convert-PhraseZh ($methodName.Substring(6))
                return "更新$target。"
            }
            if ($methodName.StartsWith("delete")) {
                $target = Convert-PhraseZh ($methodName.Substring(6))
                return "删除$target。"
            }
            if ($methodName.StartsWith("require")) {
                $target = Convert-PhraseZh ($methodName.Substring(7))
                return "获取$target，不存在时抛出异常。"
            }
            if ($methodName.StartsWith("to")) {
                $target = Convert-PhraseZh ($methodName.Substring(2))
                return "转换为$target。"
            }
            if ($methodName.StartsWith("is")) {
                $target = Convert-PhraseZh ($methodName.Substring(2))
                return "判断$target。"
            }
            $generic = Convert-PhraseZh $methodName
            return "处理$generic逻辑。"
        }
    }
}

function Find-ExistingCommentRange([System.Collections.Generic.List[string]]$lines, [int]$insertIndex) {
    $checkIndex = $insertIndex - 1
    while ($checkIndex -ge 0 -and [string]::IsNullOrWhiteSpace($lines[$checkIndex])) {
        $checkIndex--
    }
    if ($checkIndex -lt 0 -or $lines[$checkIndex].Trim() -ne "*/") {
        return $null
    }

    $start = $checkIndex
    while ($start -ge 0 -and $lines[$start].Trim() -ne "/**") {
        $start--
    }
    if ($start -lt 0) {
        return $null
    }

    return [pscustomobject]@{
        Start = $start
        End = $checkIndex
    }
}

function Remove-Range([System.Collections.Generic.List[string]]$lines, [int]$start, [int]$end) {
    for ($index = $end; $index -ge $start; $index--) {
        $lines.RemoveAt($index)
    }
}

function Insert-Javadoc([System.Collections.Generic.List[string]]$lines, [int]$insertIndex, [string]$indent, [string]$comment) {
    $commentLines = [string[]]@(
        "$indent/**",
        "$indent * $comment",
        "$indent */"
    )
    for ($offset = 0; $offset -lt $commentLines.Length; $offset++) {
        $lines.Insert($insertIndex + $offset, $commentLines[$offset])
    }
}

function Update-ClassComment([System.Collections.Generic.List[string]]$lines, [string]$relativePath) {
    $typeLineIndex = -1
    for ($index = 0; $index -lt $lines.Count; $index++) {
        if ($lines[$index] -match "^\s*(public\s+)?(final\s+)?(class|interface|enum|record)\s+[A-Za-z_][A-Za-z0-9_]*") {
            $typeLineIndex = $index
            break
        }
    }
    if ($typeLineIndex -lt 0) {
        return
    }

    $insertIndex = $typeLineIndex
    while ($insertIndex -gt 0 -and $lines[$insertIndex - 1].Trim() -match "^@") {
        $insertIndex--
    }

    $existing = Find-ExistingCommentRange $lines $insertIndex
    if ($existing) {
        Remove-Range $lines $existing.Start $existing.End
        $insertIndex = $existing.Start
    }

    $comment = Get-ClassCommentZh $relativePath $lines[$typeLineIndex]
    Insert-Javadoc $lines $insertIndex "" $comment
}

function Update-MethodComments([System.Collections.Generic.List[string]]$lines, [string]$relativePath) {
    $typeLine = $lines | Where-Object { $_ -match "^\s*(public\s+)?(final\s+)?(class|interface|enum|record)\s+[A-Za-z_][A-Za-z0-9_]*" } | Select-Object -First 1
    if (-not $typeLine) {
        return
    }

    $typeName = Get-TypeName $typeLine
    if (-not (Needs-MethodComments $relativePath $typeName)) {
        return
    }
    $subjectZh = Get-SubjectZh $typeName

    $methodEntries = New-Object System.Collections.Generic.List[object]
    for ($index = 0; $index -lt $lines.Count; $index++) {
        $trimmed = $lines[$index].Trim()
        $match = [regex]::Match(
            $trimmed,
            "^(public|protected|private)\s+(static\s+)?(final\s+)?(<[^>]+>\s+)?[\w\[\]<>?,\s]+\s+([A-Za-z_][A-Za-z0-9_]*)\s*\([^;]*\)\s*(throws\s+[^{;]+)?[;{]\s*$"
        )
        if (-not $match.Success) {
            continue
        }

        $methodName = $match.Groups[5].Value
        $insertIndex = $index
        while ($insertIndex -gt 0 -and $lines[$insertIndex - 1].Trim() -match "^@") {
            $insertIndex--
        }

        $indent = [regex]::Match($lines[$index], "^\s*").Value
        $comment = Get-MethodCommentZh $methodName $subjectZh $relativePath
        $methodEntries.Add([pscustomobject]@{
            Index = $insertIndex
            Indent = $indent
            Comment = $comment
        })
    }

    foreach ($entry in ($methodEntries | Sort-Object Index -Descending)) {
        $existing = Find-ExistingCommentRange $lines $entry.Index
        $insertAt = $entry.Index
        if ($existing) {
            Remove-Range $lines $existing.Start $existing.End
            $insertAt = $existing.Start
        }
        Insert-Javadoc $lines $insertAt $entry.Indent $entry.Comment
    }
}

function Process-JavaFile([string]$filePath) {
    $text = [System.IO.File]::ReadAllText($filePath, $utf8NoBom)
    $lineEnding = if ($text.Contains("`r`n")) { "`r`n" } else { "`n" }
    $relativePath = $filePath.Substring($workspaceRoot.Length + 1).Replace("/", "\")
    $lineArray = $text -split "\r?\n"
    $lines = [System.Collections.Generic.List[string]]::new()
    foreach ($line in $lineArray) {
        $lines.Add($line)
    }

    Update-ClassComment $lines $relativePath
    Update-MethodComments $lines $relativePath

    $updated = [string]::Join($lineEnding, $lines)
    if ($updated -ne $text) {
        [System.IO.File]::WriteAllText($filePath, $updated, $utf8NoBom)
    }
}

function Get-PythonDocstring([string]$functionName) {
    switch ($functionName) {
        "log" { return '"""输出即时日志，方便观察长流程执行进度。"""' }
        "run_cmd" { return '"""在项目根目录执行命令并返回标准输出。"""' }
        "seed_database" { return '"""向 MySQL 导入接口测试所需的初始化数据。"""' }
        "wait_for_http" { return '"""轮询后端接口，直到服务成功启动。"""' }
        "decode_result" { return '"""校验统一响应结构并提取 data 字段。"""' }
        "request" { return '"""向目标接口发送请求并解析 JSON 响应。"""' }
        "build_multipart" { return '"""构造文件上传测试需要的 multipart 请求体。"""' }
        "hs256_jwt" { return '"""生成与后端配置兼容的本地 HS256 JWT。"""' }
        "b64url" { return '"""将字节编码为不带填充的 URL 安全 Base64。"""' }
        "parse_captcha_data_url" { return '"""从 data URL 中提取验证码图片并保存到本地。"""' }
        "ensure_seed_data" { return '"""准备冒烟测试所需的数据库种子数据。"""' }
        "main" { return '"""执行 16Lab 后端非 AI 接口的端到端冒烟测试。"""' }
        "read_captcha_code_from_redis" { return '"""直接从 Redis 读取图片验证码，便于自动化登录测试。"""' }
        "parse_redis_bulk_string" { return '"""解析 Redis 批量字符串协议响应。"""' }
        "submit_mbti_test" { return '"""按题库结构构造一份可提交的 MBTI 测试答案。"""' }
        default { return '"""执行当前辅助逻辑。"""' }
    }
}

function Update-PythonDocstrings([string]$filePath) {
    $text = [System.IO.File]::ReadAllText($filePath, $utf8NoBom)
    $lineEnding = if ($text.Contains("`r`n")) { "`r`n" } else { "`n" }
    $lineArray = $text -split "\r?\n"
    $lines = [System.Collections.Generic.List[string]]::new()
    foreach ($line in $lineArray) {
        $lines.Add($line)
    }

    if ($lines.Count -gt 0 -and $lines[0].Trim().StartsWith('"""')) {
        $lines[0] = '"""16Lab 后端接口冒烟测试脚本与辅助工具。"""'
    } else {
        $lines.Insert(0, "")
        $lines.Insert(0, '"""16Lab 后端接口冒烟测试脚本与辅助工具。"""')
    }

    for ($index = $lines.Count - 1; $index -ge 0; $index--) {
        $match = [regex]::Match($lines[$index], "^def\s+([A-Za-z_][A-Za-z0-9_]*)\s*\(")
        if (-not $match.Success) {
            continue
        }
        $docIndex = $index + 1
        while ($docIndex -lt $lines.Count -and [string]::IsNullOrWhiteSpace($lines[$docIndex])) {
            $docIndex++
        }
        $docstring = "    " + (Get-PythonDocstring $match.Groups[1].Value)
        if ($docIndex -lt $lines.Count -and $lines[$docIndex].Trim().StartsWith('"""')) {
            $lines[$docIndex] = $docstring
        } else {
            $lines.Insert($index + 1, $docstring)
        }
    }

    $updated = [string]::Join($lineEnding, $lines)
    if ($updated -ne $text) {
        [System.IO.File]::WriteAllText($filePath, $updated, $utf8NoBom)
    }
}

Get-ChildItem (Join-Path $workspaceRoot "src\main\java") -Recurse -Filter "*.java" |
    ForEach-Object { Process-JavaFile $_.FullName }

Update-PythonDocstrings (Join-Path $workspaceRoot "scripts\api_test.py")
