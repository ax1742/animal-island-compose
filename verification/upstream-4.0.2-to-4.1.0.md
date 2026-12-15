# 上游版本差异

基线 `4.0.2` · `072f7710d8c38a6c998f18b1c53201c4ef624853`
候选 `4.1.0` · `f252102aa3616097f7752bbd3a1ae7bff08f5b7d`

LICENSE 文件一致。

## 令牌与公共样式（0）

无变更。

## 动画和时序（5）

- `src/components/Chart/ChartCanvas.tsx` · added
- `src/components/Chart/cartesian-entry.module.less` · added
- `src/components/Chart/chart.module.less` · modified
- `src/components/Chart/polar-entry.module.less` · added
- `src/components/Chart/specialty-entry.module.less` · added

## 组件样式（7）

- `src/components/Chart/candle-drawing.module.less` · added
- `src/components/Chart/cartesian-entry.module.less` · added
- `src/components/Chart/chart.module.less` · modified
- `src/components/Chart/polar-entry.module.less` · added
- `src/components/Chart/specialty-entry.module.less` · added
- `src/components/Progress/progress.module.less` · modified
- `src/components/Table/table.module.less` · modified

## 组件源文件与上游测试（25）

- `src/components/Avatar/Avatar.tsx` · modified
- `src/components/Chart/Candle.test.tsx` · added
- `src/components/Chart/CandleStudies.test.tsx` · added
- `src/components/Chart/CandleStudies.tsx` · added
- `src/components/Chart/CandleToolbar.tsx` · added
- `src/components/Chart/Cartesian.tsx` · modified
- `src/components/Chart/Chart.test.tsx` · modified
- `src/components/Chart/Chart.tsx` · modified
- `src/components/Chart/ChartCanvas.tsx` · added
- `src/components/Chart/ChartEntry.test.tsx` · added
- `src/components/Chart/ChartTooltip.tsx` · modified
- `src/components/Chart/DrawingEditor.tsx` · added
- `src/components/Chart/Polar.tsx` · modified
- `src/components/Chart/Specialty.tsx` · modified
- `src/components/Chart/VolumeMaxTick.tsx` · added
- `src/components/Chart/geometry.ts` · modified
- `src/components/Chart/index.ts` · modified
- `src/components/Chart/interaction.ts` · modified
- `src/components/Chart/types.ts` · modified
- `src/components/Chart/useCandleDrawing.tsx` · added
- `src/components/NoData/NoData.tsx` · modified
- `src/components/Progress/Progress.test.tsx` · modified
- `src/components/Progress/Progress.tsx` · modified
- `src/components/Progress/index.ts` · modified
- `src/components/Progress/types.ts` · modified

## 共享实现和资源（2）

- `src/internal/useIsomorphicLayoutEffect.test.tsx` · added
- `src/internal/useIsomorphicLayoutEffect.ts` · added

## 构建、导出和文档（42）

- `.githooks/commit-msg` · modified
- `AGENTS.md` · modified
- `CHANGELOG.md` · modified
- `README.md` · modified
- `demo/HomePage.tsx` · modified
- `demo/chartPages.ts` · modified
- `demo/components/Chart/ChartGalleryDemo.tsx` · modified
- `demo/components/Chart/candle-market.ts` · added
- `demo/components/Chart/data.ts` · modified
- `demo/components/Chart/gallery-specialty.ts` · modified
- `demo/components/Chart/index.tsx` · modified
- `demo/components/Progress/index.tsx` · modified
- `docs/README.ja.md` · modified
- `docs/README.zh-CN.md` · modified
- `docs/design-system/README.md` · modified
- `docs/design-system/components/charts.md` · modified
- `docs/design-system/components/data-display.md` · modified
- `docs/design-system/components/feedback.md` · modified
- `docs/design-system/components/no-data.md` · modified
- `docs/design-system/design-rules.md` · modified
- `docs/development/build-and-release.md` · modified
- `docs/development/contributing.md` · modified
- `docs/development/repository-structure.md` · modified
- `docs/zh-CN/design-system/README.md` · modified
- `docs/zh-CN/design-system/components/charts.md` · modified
- `docs/zh-CN/design-system/components/data-display.md` · modified
- `docs/zh-CN/design-system/components/feedback.md` · modified
- `docs/zh-CN/design-system/components/no-data.md` · modified
- `docs/zh-CN/design-system/design-rules.md` · modified
- `docs/zh-CN/development/build-and-release.md` · modified
- `docs/zh-CN/development/contributing.md` · modified
- `docs/zh-CN/development/repository-structure.md` · modified
- `package-lock.json` · modified
- `package.json` · modified
- `skills/animal-island-ui-style/SKILL.md` · modified
- `skills/animal-island-ui-style/SKILL.zh-CN.md` · modified
- `skills/animal-island-ui-style/references/components/chart-data.md` · modified
- `skills/animal-island-ui-style/references/components/charts.md` · modified
- `skills/animal-island-ui-style/references/components/feedback.md` · modified
- `skills/animal-island-ui-style/references/components/no-data.md` · modified
- `src/index.ts` · modified
- `test/a11y.test.tsx` · modified

## 待重验任务

`no-data`、`progress`、`avatar`、`avatar-group`、`table`、`chart`、`upload`

