# Gym Management System Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Build a local full-stack gym management system with Vue, Spring Boot, MyBatis-Plus, MySQL, and a polished corporate-clean UI, then extend it with a coach role, membership-upgrade approval flow, and coach course-approval flow.

**Architecture:** The system uses a Vue SPA frontend and a Spring Boot REST backend. Authentication is JWT-based. Business data is stored in MySQL and accessed through MyBatis-Plus. UI follows the provided corporate-clean style assets and consistent dashboard patterns.

**Tech Stack:** Vue 3, Vite, TypeScript, Pinia, Vue Router, Tailwind CSS, Element Plus, Spring Boot, Spring Security, MyBatis-Plus, MySQL, JWT, Maven

---

## Grade Decision

- **Internal grade:** `XL`
- **Reason:** Full greenfield build spanning auth, admin CRUD, member workflows, polished frontend, data model, integration, and verification.

## Wave Structure

### Wave 1: Foundation
- Scaffold `frontend/` and `backend/`
- Freeze docs and runtime receipts
- Create database schema scripts
- Configure style system and shared layout shell

### Wave 2: Backend Core
- Auth and JWT
- User, membership, coach, course, booking, announcement, dashboard APIs
- Seed data and validation rules

### Wave 3: Frontend Core
- Login/registration
- Shared layout, route guards, stores, API layer
- Admin pages and member pages

### Wave 4: Role and Approval Extension
- Add `COACH` role and coach-account binding
- Add membership upgrade request and admin approval
- Add coach course submission and admin approval
- Add coach dashboard and course-member visibility

### Wave 5: Verification and Cleanup
- Run backend tests
- Run frontend build
- Smoke-run full system
- Emit cleanup receipt

## Ownership Boundaries

- `backend/`: API, data model, security, SQL
- `frontend/`: pages, state, routing, UX polish
- `sql/`: schema and seed scripts
- `docs/`: requirements, plan, runtime artifacts

## Rollback Rules

- Keep changes modular by layer
- Validate backend after major controller/service additions
- Validate frontend after route/page batches
- If a wave fails, revert only the last affected layer before proceeding

## Verification Commands

- Backend tests: `mvn test`
- Backend package: `mvn -DskipTests package`
- Frontend install: `npm install`
- Frontend build: `npm run build`

## Phase Tasks

### Task 1: Scaffold projects
**Files:**
- Create: `frontend/*`
- Create: `backend/*`
- Create: `sql/*.sql`

**Steps:**
1. Create Vue project and install UI/state/router dependencies.
2. Create Spring Boot Maven project with MyBatis-Plus and Security dependencies.
3. Add base config, env defaults, and project READMEs.

### Task 2: Database model and seed scripts
**Files:**
- Create: `sql/schema.sql`
- Create: `sql/seed.sql`

**Steps:**
1. Define tables for users, memberships, payments, coaches, courses, bookings, announcements.
2. Add sample admin/user/member data.
3. Add indexes and key constraints needed for booking logic.

### Task 3: Backend authentication and shared infrastructure
**Files:**
- Create: `backend/src/main/java/**`
- Test: `backend/src/test/java/**`

**Steps:**
1. Write failing tests for auth login, registration, and protected access.
2. Implement JWT, security config, result wrapper, exception handler.
3. Verify tests fail first and then pass.

### Task 4: Backend business modules
**Files:**
- Create/Modify: `backend/src/main/java/**/controller/*.java`
- Create/Modify: `backend/src/main/java/**/service/*.java`
- Create/Modify: `backend/src/main/java/**/mapper/*.java`
- Test: `backend/src/test/java/**`

**Steps:**
1. Add failing tests for user CRUD, membership open/renew, booking rules.
2. Implement module APIs in small batches.
3. Re-run focused tests after each batch.

### Task 5: Frontend app shell and auth UX
**Files:**
- Create: `frontend/src/**`

**Steps:**
1. Build corporate-clean theme integration.
2. Implement login/register pages and auth store.
3. Implement role-based layout and route guard.

### Task 6: Frontend admin and member pages
**Files:**
- Create/Modify: `frontend/src/views/**`
- Create/Modify: `frontend/src/components/**`

**Steps:**
1. Implement dashboard, management tables, forms, dialogs, and booking flows.
2. Reuse shared table/form patterns.
3. Polish spacing, loading, empty, and error states.

### Task 7: End-to-end verification and handoff
**Files:**
- Modify: `README.md`
- Create: `outputs/runtime/vibe-sessions/run-20260330-gym/*.json`

**Steps:**
1. Run backend tests and frontend build.
2. Verify schema and seed compatibility.
3. Write runtime receipts and cleanup receipt.

### Task 8: Coach role and account binding
**Files:**
- Modify: `backend/src/main/java/**/entity/*.java`
- Modify: `backend/src/main/java/**/service/*.java`
- Modify: `backend/src/main/java/**/controller/*.java`
- Modify: `frontend/src/router/**`
- Modify: `frontend/src/layouts/**`

**Steps:**
1. Extend role model with `COACH`.
2. Bind coach profile and login account.
3. Add coach-only routes, menus, and workbench entry.

### Task 9: Membership upgrade approval flow
**Files:**
- Modify: `sql/*.sql`
- Modify: `backend/src/main/java/**`
- Modify: `frontend/src/views/**`

**Steps:**
1. Add membership request table and request APIs.
2. Let user submit a mock recharge upgrade request.
3. Let admin approve or reject request and only then activate membership.

### Task 10: Coach course approval flow
**Files:**
- Modify: `sql/*.sql`
- Modify: `backend/src/main/java/**`
- Modify: `frontend/src/views/**`

**Steps:**
1. Add course approval status and creator binding.
2. Let coach submit courses for approval.
3. Let admin approve or reject, and show only approved courses to users.

### Task 11: Coach operational views
**Files:**
- Modify: `frontend/src/views/**`
- Modify: `backend/src/main/java/**`

**Steps:**
1. Build coach dashboard and my-courses page.
2. Build course-member list for coach-owned courses.
3. Reuse existing visual patterns for production consistency.

## Phase Cleanup Expectations

- Record skeleton receipt
- Record intent contract
- Record phase completion receipts
- Record cleanup receipt with generated artifact summary
