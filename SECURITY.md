# CN APK signing / CN 安装包签名

This build is published under its own application id, `com.faatang.diplay`, and is signed with a signing key that is **not** stored in this repository: CI reads it from the `ANDROID_KEYSTORE_BASE64` secret and `scripts/check_public_tree.py` rejects any keystore in the source tree. A matching signature therefore proves that an APK was signed by this project's key holder, and nothing more; keep a copy of the key offline, because losing it means the installed application can no longer be updated.

本构建使用独立包名 `com.faatang.diplay`，并用**不在仓库内**的发布密钥签名（CI 从 `ANDROID_KEYSTORE_BASE64` secret 读取，`scripts/check_public_tree.py` 会拒绝任何进入源码树的 keystore）。因此"签名一致"只说明该 APK 由本项目密钥持有人签名，别的不证明；密钥请离线备份，一旦丢失，已安装的应用就无法再升级。

The upstream CN signing key is **no longer in this repository**: it was deleted together with the old package name. Older `com.shihab.diplay.cn` builds cannot be reproduced here any more, and that key can neither authenticate an APK from this project nor update `com.faatang.diplay`.

上游 CN 的签名密钥**已从本仓库删除**，并与旧包名一起移除。旧的 `com.shihab.diplay.cn` 构建不再能在此仓库复现；该密钥既不能证明本项目 APK 的来源，也不能升级 `com.faatang.diplay`。

- Download only from the release pages linked in this repository. Do not install APKs forwarded in chats or hosted by unknown mirrors. A checksum from the same untrusted source does not establish publisher identity.
- 只使用本仓库列出的 GitHub/Gitee 发布页；不要安装聊天转发或未知镜像提供的 APK。同一不可信来源附带的校验和不能证明发布者身份。
- The two optional acceleration channels in the app use third-party mirrors for release metadata, APKs and checksums. They are convenience choices, not trusted publishers; prefer direct GitHub or Gitee when possible.
- 应用内两个可选加速通道会通过第三方镜像获取版本信息、APK 和校验和。它们仅是便利选项，不是可信发布方；条件允许时优先使用 GitHub 直连或 Gitee。
- The app remains on its current package name and key for update compatibility. Deleting the exposed file from a later commit would not revoke copies already made. A secure future signing identity requires a separately protected key and a migration plan, normally a new package name and a fresh install; it cannot be presented as an in-place update of the existing CN package.
- 目前为兼容旧用户，暂不更换包名及签名。今后即使从 Git 删除旧密钥，也无法撤销已被复制的密钥。真正更换安全签名需要受保护的新私钥和迁移方案，通常意味着新包名及重新安装，不能伪装成原包的覆盖升级。

For a security report, open a private GitHub security advisory for this repository rather than posting an exploit or private user data in a public issue.

## Accessory identity and source packaging

The release APK also contains the experimental accessory certificate and matching key described in `docs/THIRD_PARTY_NOTICES.md`. Anyone with the APK can extract them. Local compilation, Git history removal and obfuscation do not make a bundled shared key confidential or revoke previous copies. The public Git tree excludes these accessory-identity files; source builds do not import them automatically, and release packaging selects them explicitly. The Android signing keystore is separate from this accessory identity and is not bundled inside the APK, but it **is present in this public Git repository** as described above.

Review diagnostic reports before posting. Never include credentials or pairing records in public issues.
