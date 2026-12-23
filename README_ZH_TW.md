# 🤖 RikkaHub ARMv7 🦾

<p align="center">
  <img src="docs/rikkahub-armv7-icon.svg" alt="RikkaHub ARMv7 自訂圖示" width="192" />
</p>

<p align="center">
  **專為 32 位元 ARMv7 裝置打造的獨立專案** 💙💜
</p>

<p align="center">
  <a href="README.md">English</a> |
  <a href="README_ID.md">Bahasa Indonesia</a> |
  <a href="README_ZH_CN.md">简体中文</a> |
  <a href="README_ZH_TW.md">繁體中文</a>
</p>

**RikkaHub ARMv7** 是一個由社群獨立維護的 Android 專案，專注於將 RikkaHub 適配並維護於 **32 位元 ARMv7 裝置**。

### ✨ RikkaHub 功能一覽

- 🤖 **AI 聊天** — 與受支援的 AI 服務供應商進行對話
- 🧠 **RikkaHub Intelligence** — 內建研究與搜尋功能
- 🔌 **模型供應商與整合** — 連接受支援的模型供應商與服務
- 🔍 **網頁搜尋** — 從網路取得資訊
- 🧩 **MCP 與 A2A** — 可擴充的工具與代理整合
- 🛡️ **安全性** — 為受支援的網路與整合流程提供安全防護
- 📱 **Android** — 原生 Android 應用程式
- 🦾 **ARMv7** — 專為 32 位元裝置提供相容性維護

本儲存庫是**獨立的 GitHub 儲存庫，並非 GitHub Fork**。本儲存庫擁有獨立的提交歷史、開發流程與發布方向。不過，本專案是以原版 RikkaHub 為基礎開發；儲存庫獨立並不代表可以忽略原始作品的署名、授權條款及相關規定。

## 🌱 原始專案與署名

RikkaHub ARMv7 是以原開發者建立的原版 **RikkaHub** 專案為基礎。

- **原始原始碼儲存庫：** https://github.com/rikkahub/rikkahub
- **原始專案：** RikkaHub — 支援多種 LLM 供應商的 Android AI 聊天應用程式
- **本專案的貢獻：** ARMv7 專項適配、相容性維護，以及面向裝置的改進

請前往原始儲存庫了解上游原始碼、專案歷史與原始專案資訊。必須依照適用授權保留原有著作權聲明與授權聲明。本專案依據 GNU Affero General Public License v3.0（AGPL-3.0）發布；授權全文請參閱 [LICENSE](LICENSE)。散布修改版本時，必須遵守適用授權的要求。

## 📱 ARMv7 專案範圍

- **CPU 架構：** `armeabi-v7a`（32 位元 ARMv7）
- **Android 相容目標：** Android 8.1（API 27）
- **應用程式識別：** 保留既有應用程式套件名稱 `me.rerere.rikkahub` 與安裝相容性
- **執行穩定性：** 優先確保舊款 32 位元 Android 裝置上的穩定運作
- **建置與發布：** 維護 ARMv7 專用建置與發布工作流程

開發決策以相容性、穩定性，以及在受支援 ARMv7 硬體上的實際運作表現為優先。🛠️

## 🧰 程式語言

原版 RikkaHub 原始碼儲存庫的 GitHub 語言統計包含以下程式與網頁技術：

- **Kotlin** — Android 應用程式的主要開發語言
- **TypeScript** — 應用程式與前端邏輯
- **Java** — JVM 與 Android 元件
- **CSS** — 介面樣式
- **HTML** — 標記語言

此清單反映原始碼儲存庫的語言分類；隨著程式碼演進，這些語言在 ARMv7 儲存庫中的使用比例與用途可能有所不同。

## 💙 支持原開發者

為了感謝並支持原版 RikkaHub 專案，可以透過以下方式直接向原開發者捐款：

- [Ko-fi — reovodev](https://ko-fi.com/reovodev)
- [愛發電 (Afdian) — reovo](https://afdian.com/a/reovo)

以上皆為原開發者的捐款連結，並不代表對任何第三方 API 服務供應商的贊助或背書。

## 🏡 專案獨立性

RikkaHub ARMv7 在本儲存庫中獨立維護。ARMv7 專項修改、相容性工作與版本發布均由本儲存庫管理，同時持續重視對原版 RikkaHub 的署名，以及遵守適用授權義務。
