# ITHIPOORAM POS — Offline Android APK Architecture Plan

This document finalizes the architecture for running **ITHIPOORAM POS** 100% offline on mobile phones only (no laptop, no cloud server, no domain, no Termux).

---

## 1. System Overview
- **Zero Internet / Zero Cloud / Zero Monthly Cost**: Everything runs over the **Main Admin Phone's Mobile Hotspot** (works even during power cuts).
- **2 Android APKs**:
  1. **ITHIPOORAM Admin APK** (installed on 1 Main Admin Phone):
     - Full POS: Menu management, Billing, Kitchen/Orders, Users, Daily/Monthly Sales Reports, Close Day.
     - Runs an **Android Foreground Service** with a lightweight **local HTTP server** (e.g., port `8080`).
     - Embeds **SQLite (`ithipooram.db`)** in WAL mode (99.99%+ crash-safe, stores 30+ years of data in <5 GB).
     - Pairs directly to the **1 Bluetooth/USB Thermal Printer** and prints bills queued by waiters.
  2. **ITHIPOORAM Waiter APK** (installed on 4–5 Waiter Phones):
     - Lightweight UI locked to **Menu → Bill Settlement → Print**.
     - Auto-discovers the Admin Phone over the hotspot (fixed hotspot IP / Android NSD mDNS) — **waiters never type an IP address**.

---

## 2. Daily Shop Workflow
1. **Morning Start (1-Tap)**:
   - Shopkeeper turns on the **Admin Phone Hotspot** and opens the **Admin APK** (local server starts automatically).
   - Waiters connect to the Admin Hotspot and open the **Waiter APK**.
   - Any menu/price/stock changes made on the Admin phone sync **automatically** to all waiter phones.
2. **Taking Orders & Printing (Zero Lag)**:
   - Waiter selects items → taps **Settle & Print**.
   - Order is saved to the Admin phone's SQLite database in **5–15 ms**.
   - Admin phone immediately sends the receipt to the single paired **Bluetooth thermal printer**.
3. **End of Day**:
   - Shopkeeper taps **Close Day** on the Admin APK → archives the day's sales in SQLite and resets daily counters to `0` for a fresh next day.

---

## 3. Data Storage, Capacity & Backups
- **Storage**: At ~200 orders/day (~145 MB/year), **100 GB** free internal storage can hold **600+ years** of POS data.
- **Outside-APK Access**:
  - **1-Tap Export**: Export daily/monthly sales reports as **CSV (Excel)** or **PDF** to share via WhatsApp or save to Downloads.
  - **Daily Backup (Recommended)**: When internet is briefly available, back up `ithipooram.db` to Google Drive / Email so zero data is lost if the phone is damaged or lost.

---

## 4. Implementation Checklist (When Ready to Build)
- [ ] Replace `restaurant_store.json` (`fs`) in `main-billing-admin-app/src/lib/serverDb.ts` with **SQLite** (WAL mode).
- [ ] Add `print_queue` table/endpoint for routing waiter print jobs to the Admin phone's Bluetooth printer.
- [ ] Package **Admin APK** (Capacitor + Android Foreground Service + local HTTP server + SQLite + Bluetooth/RawBT print bridge).
- [ ] Package **Waiter APK** (Capacitor + auto-discovery of Admin phone + Menu/Bill UI only).
- [ ] Add **1-tap CSV/PDF Monthly Report Export** and **DB Backup** button in Admin APK.
