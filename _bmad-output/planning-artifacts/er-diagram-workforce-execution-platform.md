---
title: ER Diyagram — Workforce Execution Platform
status: complete
updated: 2026-07-05
sources:
  - case-study/veri-modeli/veri-sozlugu.md
  - case-study/veri-modeli/*.csv
related:
  - mimari-neden-belgesi.md
  - openapi/workforce-api.yaml
  - architecture/architecture-Workforce Execution Platform-2026-07-05/ARCHITECTURE-SPINE.md
---

# ER Diyagram — Workforce Execution Platform

Case study teslimi. Grain: **günlük plan satırı** (Plan–Fact–Report 1:1). Sütun1–24 modele alınmaz.

## Mantıksal ER (Mermaid)

```mermaid
erDiagram
    Locations ||--o{ UserScopes : kapsam
    Users ||--o{ UserScopes : has
    Roles ||--o{ Users : role

    WorkTypes ||--o{ SubWorkTypes : contains
    SubWorkTypes ||--o{ SubSubWorkTypes : contains
    SubSubWorkTypes ||--o{ WorkItems : has
    SubSubWorkTypes }o--o{ DetailCodes : allowed_for_sstow
    WorkItems }o--o| DetailCodes : default_detail

    Projects ||--o{ MonthlyPlans : monthly_targets
    Projects ||--o{ DailyPlanLines : on_project
    Projects ||--o{ UserScopes : project_scope
    DailyPlans }o--o| MonthlyPlans : monthly_target

    Locations ||--o{ DailyPlanLines : kkk
    WorkItems ||--o{ DailyPlanLines : item
    Users ||--o{ DailyPlanLines : head_of_master
    Users ||--o{ DailyPlans : created_by
    DailyPlans ||--|{ DailyPlanLines : lines
    DetailCodes ||--o{ DailyPlanLines : plan_detail

    DailyPlanLines ||--|| DailyFacts : one_to_one
    DailyPlanLines ||--o| DailyReportLines : one_to_one
    DailyPlanLines ||--o{ PlanLineWorkerAssignments : crew
    WorkerTypes ||--o{ PlanLineWorkerAssignments : type

    DetailCodes ||--o{ DailyFacts : fact_detail
    Obstacles ||--o{ DailyFacts : when_incomplete
    Users ||--o{ DailyFacts : submitted_by

    DetailCodes ||--o{ DailyReportLines : report_detail
    DailyReportLines }o--o| Obstacles : obstacle_copy

    DailyPlanLines ||--o{ OvertimeRequests : overtime
    WorkerTypes ||--o{ OvertimeRequests : worker_type
    Users ||--o{ OvertimeRequests : pm_approver

    Locations {
        string code PK
        string name
    }

    WorkerTypes {
        string name PK
    }

    WorkTypes {
        string code PK
    }

    SubWorkTypes {
        string code PK
        string work_type_code FK
    }

    SubSubWorkTypes {
        string code PK
        string sub_type_code FK
    }

    WorkItems {
        string type_of_code PK
        string unit
        string default_zzz FK
    }

    DetailCodes {
        string code PK
        string label
        bool active
    }

    Projects {
        string code PK
        string name
    }

    Roles {
        string code PK
        string name
    }

    Users {
        guid id PK
        string email
        string role_code FK
    }

    UserScopes {
        guid user_id FK
        string kkk FK
        string crew_region
        string project_code FK
    }

    DailyPlans {
        guid id PK
        date work_date
        guid monthly_plan_id FK
        guid created_by_user_id FK
        string status
    }

    DailyPlanLines {
        guid id PK
        guid plan_id FK
        string kkk FK
        string project_code FK
        string type_of_code FK
        decimal planned_qty
        decimal planned_manday
        string detail_code FK
        string approval_status
        guid hom_user_id FK
        rowversion concurrency
    }

    DailyFacts {
        guid plan_line_id PK_FK
        decimal fact_qty
        decimal fact_manday
        string detail_code FK
        guid obstacle_id FK
        datetime submitted_at
        guid submitted_by_user_id FK
    }

    PlanLineWorkerAssignments {
        guid id PK
        guid plan_line_id FK
        string worker_type FK
        int quantity
    }

    OvertimeRequests {
        guid id PK
        guid plan_line_id FK
        string worker_type FK
        decimal hours
        string status
    }

    DailyReportLines {
        guid plan_line_id PK_FK
        decimal planned_qty
        decimal fact_qty
        decimal efficiency
        decimal overtime_hours
        string detail_code FK
        guid obstacle_id FK
    }

    Obstacles {
        guid id PK
        string label_tr
        bool active
    }

    MonthlyPlans {
        guid id PK
        string project_code FK
        date target_date
        decimal daily_target_qty
        decimal daily_target_manday
    }
```

## Çekirdek 1:1 zincir

```
DailyPlanLine (T-1) ──1:1── DailyFact (T0) ──onay──► DailyReportLine (T1)
```

Onay durumu `DailyPlanLines.approval_status` üzerinde; geçişler Approval modülü tarafından.

## Bağlantı özeti

| Tablo | Bağlandığı yer |
|-------|----------------|
| **DetailCodes** | `SubSubWorkTypes` (izinli liste); `WorkItems` (varsayılan); `DailyPlanLines` / `DailyFacts` / `DailyReportLines` (plan → gün sonu seçim → rapor kopyası) |
| **Obstacles** | `DailyFacts` (iş bitmediyse zorunlu FK); `DailyReportLines` (konsolide kopya) |
| **MonthlyPlans** | `Projects.project_code`; `DailyPlans.monthly_plan_id` (proje + `target_date` günlük hedefi) |
| **Projects** | `MonthlyPlans`, `DailyPlanLines`, `UserScopes` (CSV `Project` kolonu) |

## Notlar

- **Redis havuz** ilişkisel tablo değil; `crew_region` + `work_date` + `worker_type` anahtarı.
- **OutboxMessages / Notifications** operasyonel; ER’de gösterilmedi (yan etki).
- `SubSubWorkTypes ↔ DetailCodes` çoktan-çoğa: `Sub_Type.csv` import’ta SSToW başına izinli detay kodları türetilir.
- Normalize master: `Sub_Type.csv` → `WorkTypes` / `SubWorkTypes` / `SubSubWorkTypes` / `WorkItems`.
