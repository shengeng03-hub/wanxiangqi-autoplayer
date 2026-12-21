# 本文件被 app/build.gradle.kts 的 release buildType 引用（proguardFiles），
# 必须存在，否则构建会因找不到该文件失败。
# 当前 release 未开启混淆（isMinifyEnabled = false），暂无自定义规则；
# Shizuku / ML Kit 等库自带 consumer ProGuard 规则，会随 AAR 自动合并。
# 若将来开启混淆，请在此补充 keep 规则（例如 ShizukuProvider 与策略层类名）。
