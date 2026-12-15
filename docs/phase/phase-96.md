# Phase 96 — Logic Tree Overview and Node Details

status=planned
execution_started=false

Planned: 2026-11-25
Purpose: 論点の親子関係を最初に木で確認し、選んだ論点の問い・主張・根拠へ進めるようにする。
Progress: [Phase 96 checklist](phase-96-checklist.md)
Proposal: [表示と操作の検討案](../notes/logic-tree-overview-and-node-details.md)
Origin: [2026-11-25の来歴レポート確認](../journal/2026/11/2026-11-25-logic-tree-display-improvement-plan.md)
Strategy: [DEV-044](../strategy/cozy-development-strategy.md#9-development-item-status)
Dependencies: [Phase 58](phase-58.md), [Phase 91](phase-91.md)

## 到達点

利用者は、ロジックツリーを開いてすぐに、親の論点と、その下にある子・兄弟の論点を見渡せる。論点を選ぶと、その論点の詳細カードが開き、木を参照しながら問い、主張、説明パターン、根拠や条件、その論点が説明する親の主張を確認できる。

## 作業範囲

- 対象は `cozy document-project logic-tree render --kind overview` の再帰Core v2表示。CoreのStep包含と順序を使って木を組み立て、日本語・英語の表示定義から論点名を表示する。
- 初期表示は木を中心とする。論点の選択後は、選択中の位置と詳細カードを対応付け、木に戻って隣の論点や親を選べるようにする。
- 木の分岐にはStepの包含を使う。Reading Flow、論点内の論理関係、子が説明する親の主張は、既存の意味を保った詳細として確認できるようにする。
- 現行のCLI、再帰Core、Format、Documentとの対応契約を引き継ぐ。v1の既存出力と文書構成確認HTMLは回帰確認の対象とする。
- Phase 94は独立した共有書誌計画とする。Phase番号は実行優先順位を定めない。

## Planned Steps

1. P96-01 — 現行の節一覧と詳細カード、参照リンクを確認する。木の初期表示、選択とフォーカス、直接リンク、詳細カードで保持する情報の設計を `docs/design`、表示・操作の契約を `docs/spec` に確定する。
2. P96-02 — Coreの包含から親子関係が一目で分かる木を生成し、ロジックツリーHTMLの主画面にする。
3. P96-03 — 木の選択を詳細カードに結び付ける。選択位置、直接リンク、ポインタとキーボードでの操作を確認する。
4. P96-04 — 深い分岐と兄弟論点を持つ日英の入力を使い、正規CLIによる実HTML、狭い画面での操作、既存表示との互換性を検証する。

実装着手と受入状態は[チェックリスト](phase-96-checklist.md)で管理する。
