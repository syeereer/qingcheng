# 轻秤

轻秤是一个面向 Android 14 及以上设备的本地优先体重管理 App。

核心能力：

- 用自然语言记录早餐、午餐、晚餐和加餐。
- 通过可配置的 OpenAI 兼容接口估算食物热量。
- 从 Health Connect 读取步数，并支持手动修正和运动补充。
- 在本地计算基础代谢、每日总消耗、建议摄入和热量缺口。
- 查看体重、摄入、消耗和运动趋势。

当前阶段先提供可交互 HTML 原型，确认产品方向后再实现 Android App。

公开下载与更新仓库：

```text
https://gitee.com/dadikaihua/qingcheng-releases
https://github.com/sy758804638-star/qingcheng-releases
```

## 原型

直接用浏览器打开：

```text
prototype/index.html
```

原型中的 AI 识别和接口测试均为本地模拟，不会发送网络请求，也不会保存个人数据。

## 技术方向

- Kotlin
- Jetpack Compose
- Room
- DataStore + Android Keystore
- Health Connect
- WorkManager
- OpenAI 兼容 Chat Completions 接口

应用没有业务服务端，饮食、体重、运动和设置数据只保存在设备本地。使用 AI 记录饮食时，仅将食物描述发送给用户配置的模型接口。
