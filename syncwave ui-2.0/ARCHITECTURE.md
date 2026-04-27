# SyncWave System Design & Architecture

SyncWave is a real-time collaborative shared playback platform designed for high-fidelity audio synchronization across multiple devices.

---

## 1. High-Level Architecture

The system follows a **Stream-First Hybrid Architecture**, separating control data (synchronization) from heavy media assets.

### **Core Pillars:**
1.  **Low Latency Sync:** Precision timing using NTP-like drift compensation.
2.  **Immersive UI:** A high-performance cinematic frontend built with React and Motion.
3.  **Distributed Playback:** Edge-focused media delivery ensures high fidelity with minimal buffering.

---

## 2. Technical Stack

| Layer | Technology | Purpose |
| :--- | :--- | :--- |
| **Frontend** | React 19 + TypeScript | Component-driven UI logic. |
| **Styling** | Tailwind CSS 4.0 | Utility-first, high-performance styling. |
| **Animations** | Motion (Framer Motion) | Cinematic transitions and physics-based interactions. |
| **Deployment** | Cloud Run (Containers) | Scalable, low-latency execution environment. |
| **Backend (Proposed)** | Node.js + WebSockets | Real-time state orchestration and sync heartbeat. |

---

## 3. Deployment & Scalability

SyncWave is architected for **Global Edge Deployment**:

-   **Nginx Proxy Layer:** Handles SSL termination and routes traffic to isolated containers.
-   **Stateless Containers:** The frontend/backend logic is stateless, allowing horizontal scaling across geographic regions.
-   **Asset CDN:** All media assets and static files are delivered via an optimized CDN with `no-referrer` policies for security.

---

## 4. Interaction Design Principles

-   **Tonal Layering:** Hierarchy is created through depth and color intensity rather than borders.
-   **Visual Feedback Loop:** Every user action (hover, click, sync) produces a corresponding visual "shimmer" or scale change.
-   **Ambient State:** The app UI exists in a living environment with rotating background blurs and "grain" overlays to feel analog and premium.

---

## 5. Security & Isolation

-   **Secret Management:** API keys (e.g., Gemini) are never stored in source code. They are injected at runtime via managed environment variables.
-   **Sandboxed Environment:** The app runs in a restricted container, isolated from other instances.
-   **Referrer Policy:** Strict `no-referrer` enforcement prevents sensitive context leakage when loading external media.
