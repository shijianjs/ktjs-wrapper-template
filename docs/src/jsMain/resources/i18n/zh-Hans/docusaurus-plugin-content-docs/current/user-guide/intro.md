---
slug: /intro
sidebar_position: 1
title: 简介
---

# 简介

`ktjs-wrapper-template` 是 Kotlin/JS wrapper 的起点，目标通常是 Web Component 生态的 npm 包。它刻意
**不是**填占位符的脚手架：这个仓库本身就是一个完整项目——能构建、能在真实浏览器里跑测试、有自己的文档站、
能部署到 GitHub Pages——所以复制一份就能在第一次 `./gradlew build` 跑起来。

## 里面有什么

| 部分 | 作用 |
| --- | --- |
| `ktjs-wrapper-template-core` | 示例模块：`@vaadin/button` 25.4.1。一个 npm 包、一个 Gradle 模块、一个 Kotlin 包；加下一个包时照它复制 |
| `demo` | 演示页，自己定义一组自定义元素（`<ktjs-demo-page>`、`<ktjs-section>` 与每块一个），用 `ktjs-dom-kit` 写，展示被包起来的 `<vaadin-button>`；发布在 `/demo/` |
| `docs` | 本站：Kotlin 配置 + Markdown 页面，由 [ktjs-docusaurus](https://github.com/shijianjs/ktjs-docusaurus) 的 Gradle 插件构建 |
| 其余 | 版本清单集中在一个 `package.json`、每模块独立的 `-kt.N` 修订号、Detekt、Playwright 浏览器测试、经 hub 发布到 Maven Central、Pages 工作流 |

`/api/` 下是发布模块的 Dokka 产物——和 `pagesSite` 组装本站时用的是同一次 Dokka。

## 接下来

- [快速开始](getting-started.md)：构建、测试、开发服务器。
- [派生新项目](../development/deriving-a-project.md)：改名的清单。

## 各部分如何协作

```mermaid
flowchart TB
  T["ktjs-wrapper-template<br/>（复制我）"] --> C["core：示例 wrapper"]
  T --> D["demo：可运行的页面"]
  T --> G["docs：本站"]
  C --> V["@vaadin/button"]
  G --> B["ktjs-docusaurus<br/>Gradle 插件"]
  B --> P["GitHub Pages"]
```
