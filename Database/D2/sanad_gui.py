import datetime
import os
import tkinter as tk
from tkinter import ttk, messagebox, filedialog
from typing import Literal
import customtkinter as ctk
import pyodbc

ACCENT = "#0d9488"
ACCENT_HOVER = "#0f766e"
GREEN, GREEN_HOVER = "#10b981", "#059669"
RED, RED_HOVER = "#ef4444", "#dc2626"
GRAY, GRAY_HOVER = "#64748b", "#475569"

BG = ("#f1f5f9", "#0f172a")
CARD = ("#ffffff", "#1e293b")
FIELD = ("#f1f5f9", "#0f172a")
TreeAnchor = Literal["w", "center"]

ctk.set_appearance_mode("dark")
ctk.set_default_color_theme("dark-blue")


def get_connection():
    server = os.getenv("SANAD_DB_SERVER", "localhost")
    database = os.getenv("SANAD_DB_NAME", "SanadDB")
    username = os.getenv("SANAD_DB_USER")
    password = os.getenv("SANAD_DB_PASSWORD")
    if username is None and password is None:
        authentication = "Trusted_Connection=yes;"
    else:
        authentication = (
            f"UID={{{(username or '').replace('}', '}}')}}};"
            f"PWD={{{(password or '').replace('}', '}}')}}};"
        )
    connection_string = (
        "DRIVER={ODBC Driver 18 for SQL Server};"
        f"SERVER={{{server.replace('}', '}}')}}};"
        f"DATABASE={{{database.replace('}', '}}')}}};"
        f"{authentication}"
        "Encrypt=yes;"
        "TrustServerCertificate=yes;"
    )
    return pyodbc.connect(connection_string)


class SanadApp(ctk.CTk):
    def __init__(self):
        super().__init__()
        self.title("Sanad Home Care Services - Database Management System")
        self.geometry("1260x760")
        self.minsize(1100, 660)
        self.configure(fg_color=BG)

        self.member_rows = []
        self.visit_rows = []
        self.member_lookup = {}
        self.caregiver_lookup = {}

        self.build_header()
        self.build_statusbar()
        self.build_tabs()
        self.apply_tree_styles()

        try:
            with get_connection() as conn:
                conn.cursor().execute("SELECT 1")
        except pyodbc.Error as err:
            self.set_status("Not connected", error=True)
            messagebox.showerror("Database Connection Failed", str(err))
            return

        self.set_status("Connected to SanadDB")
        self.load_members()
        self.load_visits()
        self.load_alerts_join()
        self.generate_report()

    def build_header(self):
        header = ctk.CTkFrame(self, fg_color=ACCENT, corner_radius=0, height=68)
        header.pack(fill="x")
        header.pack_propagate(False)

        ctk.CTkLabel(
            header,
            text="Sanad Home Care Services  |  Cairo Elderly Support DB",
            font=ctk.CTkFont("Segoe UI", 22, "bold"),
            text_color="white",
        ).pack(side="left", padx=26)

        self.theme_switch = ctk.CTkSwitch(
            header,
            text="Dark mode",
            text_color="white",
            progress_color="#5eead4",
            command=self.toggle_theme,
        )
        self.theme_switch.select()
        self.theme_switch.pack(side="right", padx=26)

    def build_tabs(self):
        self.tabview = ctk.CTkTabview(self, fg_color="transparent")
        self.tabview.pack(fill="both", expand=True, padx=20, pady=(10, 6))

        self.tab_members = self.tabview.add("1. Members")
        self.tab_visits = self.tabview.add("2. Visits")
        self.tab_alerts = self.tabview.add("3. Alerts")
        self.tab_report = self.tabview.add("4. Care & Billing Report")

        self.build_members_tab(self.tab_members)
        self.build_visits_tab(self.tab_visits)
        self.build_alerts_tab(self.tab_alerts)
        self.build_report_tab(self.tab_report)

    def build_statusbar(self):
        self.status = ctk.CTkLabel(
            self,
            text="Not connected",
            anchor="w",
            height=26,
            text_color=("#475569", "#94a3b8"),
        )
        self.status.pack(fill="x", padx=26, pady=(0, 8))

    def make_field(self, parent, label, placeholder):
        ctk.CTkLabel(
            parent,
            text=label,
            font=ctk.CTkFont(size=12),
            text_color=("#475569", "#94a3b8"),
        ).pack(anchor="w", padx=18, pady=(7, 1))
        entry = ctk.CTkEntry(
            parent,
            placeholder_text=placeholder,
            height=34,
            corner_radius=8,
            fg_color=FIELD,
            border_width=0,
        )
        entry.pack(fill="x", padx=18)
        return entry

    def make_button(self, parent, text, color, hover, command, row, col):
        ctk.CTkButton(
            parent,
            text=text,
            command=command,
            height=36,
            corner_radius=8,
            fg_color=color,
            hover_color=hover,
            font=ctk.CTkFont(size=12, weight="bold"),
        ).grid(row=row, column=col, padx=4, pady=4, sticky="ew")

    def set_status(self, text, error=False):
        self.status.configure(
            text=text,
            text_color=RED if error else ("#047857", "#34d399"),
        )

    def apply_tree_styles(self):
        dark = ctk.get_appearance_mode() == "Dark"
        bg = "#1e293b" if dark else "#ffffff"
        fg = "#e2e8f0" if dark else "#0f172a"
        head = "#334155" if dark else "#e2e8f0"
        stripe = "#243247" if dark else "#f8fafc"

        style = ttk.Style()
        style.theme_use("clam")
        style.configure(
            "Sanad.Treeview",
            background=bg,
            fieldbackground=bg,
            foreground=fg,
            rowheight=32,
            borderwidth=0,
            font=("Segoe UI", 10),
        )
        style.configure(
            "Sanad.Treeview.Heading",
            background=head,
            foreground=fg,
            relief="flat",
            font=("Segoe UI", 10, "bold"),
            padding=6,
        )
        style.map(
            "Sanad.Treeview",
            background=[("selected", ACCENT)],
            foreground=[("selected", "white")],
        )
        for tree in (self.member_tree, self.visit_tree, self.alert_tree):
            tree.tag_configure("odd", background=stripe)
            tree.tag_configure("even", background=bg)

    def toggle_theme(self):
        ctk.set_appearance_mode("dark" if self.theme_switch.get() else "light")
        self.after(50, self.apply_tree_styles)

    def build_members_tab(self, parent):
        parent.grid_columnconfigure(0, weight=0)
        parent.grid_columnconfigure(1, weight=1)
        parent.grid_rowconfigure(0, weight=1)

        form = ctk.CTkScrollableFrame(parent, fg_color=CARD, corner_radius=14, width=330)
        form.grid(row=0, column=0, sticky="ns", padx=(0, 14), pady=4)

        ctk.CTkLabel(
            form, text="Member Profile",
            font=ctk.CTkFont("Segoe UI", 16, "bold"),
        ).pack(anchor="w", padx=18, pady=(14, 6))

        self.m_id = self.make_field(form, "Member ID *", "e.g. 106")
        self.m_name = self.make_field(form, "Full Name *", "e.g. Farida El-Masry")
        self.m_dob = self.make_field(form, "Date of Birth (YYYY-MM-DD) *", "1947-05-14")
        self.m_phone = self.make_field(form, "Phone Number *", "+201009988776")
        self.m_doctor = self.make_field(form, "Doctor / Health Contact *", "Dr. Adel (+201001122334)")
        self.m_wake = self.make_field(form, "Wake-Up Time (HH:MM) *", "07:30")
        self.m_street = self.make_field(form, "Street Address *", "12 Road 213")
        self.m_district = self.make_field(form, "Cairo District *", "Maadi")

        ctk.CTkLabel(
            form, text="Safety Status", font=ctk.CTkFont(size=12),
            text_color=("#475569", "#94a3b8"),
        ).pack(anchor="w", padx=18, pady=(7, 1))
        self.m_safety = ctk.CTkComboBox(
            form, values=["Green", "Red"], state="readonly", height=34,
            corner_radius=8, fg_color=FIELD, border_width=0, button_color=ACCENT,
        )
        self.m_safety.pack(fill="x", padx=18)
        self.m_safety.set("Green")

        ctk.CTkLabel(
            form, text="Monitoring Status", font=ctk.CTkFont(size=12),
            text_color=("#475569", "#94a3b8"),
        ).pack(anchor="w", padx=18, pady=(7, 1))
        self.m_monitor = ctk.CTkComboBox(
            form, values=["Active", "Paused", "Inactive"], state="readonly", height=34,
            corner_radius=8, fg_color=FIELD, border_width=0, button_color=ACCENT,
        )
        self.m_monitor.pack(fill="x", padx=18)
        self.m_monitor.set("Active")

        btns = ctk.CTkFrame(form, fg_color="transparent")
        btns.pack(fill="x", padx=14, pady=(16, 12))
        btns.grid_columnconfigure((0, 1), weight=1)
        self.make_button(btns, "+ Insert Member", GREEN, GREEN_HOVER, self.insert_member, 0, 0)
        self.make_button(btns, "Update Member", ACCENT, ACCENT_HOVER, self.update_member, 0, 1)
        self.make_button(btns, "Delete Member", RED, RED_HOVER, self.delete_member, 1, 0)
        self.make_button(btns, "Clear Form", GRAY, GRAY_HOVER, self.clear_member_form, 1, 1)

        card = ctk.CTkFrame(parent, fg_color=CARD, corner_radius=14)
        card.grid(row=0, column=1, sticky="nsew", pady=4)

        top = ctk.CTkFrame(card, fg_color="transparent")
        top.pack(fill="x", padx=18, pady=(14, 8))
        ctk.CTkLabel(
            top, text="Registered Elderly Members",
            font=ctk.CTkFont("Segoe UI", 16, "bold"),
        ).pack(side="left")

        ctk.CTkButton(
            top, text="Refresh", width=90, height=32, corner_radius=8,
            fg_color=GRAY, hover_color=GRAY_HOVER, command=self.load_members,
        ).pack(side="right")

        self.m_search = tk.StringVar()
        self.m_search.trace_add("write", lambda *_: self.filter_members())
        ctk.CTkEntry(
            top, textvariable=self.m_search, placeholder_text="Search name or district...",
            width=220, height=32, corner_radius=8, fg_color=FIELD, border_width=0,
        ).pack(side="right", padx=10)

        wrap = ctk.CTkFrame(card, fg_color="transparent")
        wrap.pack(fill="both", expand=True, padx=16, pady=(4, 16))

        cols = ("id", "name", "dob", "phone", "district", "wake", "safety", "monitoring")
        self.member_tree = ttk.Treeview(
            wrap, columns=cols, show="headings", style="Sanad.Treeview", selectmode="browse"
        )
        headers: list[tuple[str, str, int, TreeAnchor]] = [
            ("id", "ID", 55, "center"),
            ("name", "Full Name", 175, "w"),
            ("dob", "DOB", 95, "center"),
            ("phone", "Phone", 125, "w"),
            ("district", "District", 105, "w"),
            ("wake", "Wake-Up", 75, "center"),
            ("safety", "Safety", 70, "center"),
            ("monitoring", "Monitoring", 90, "center"),
        ]
        for col, text, w, anchor in headers:
            self.member_tree.heading(col, text=text)
            self.member_tree.column(col, width=w, anchor=anchor)

        scroll = ctk.CTkScrollbar(wrap, command=self.member_tree.yview)
        self.member_tree.configure(yscrollcommand=scroll.set)
        self.member_tree.pack(side="left", fill="both", expand=True)
        scroll.pack(side="right", fill="y")
        self.member_tree.bind("<<TreeviewSelect>>", self.select_member_row)

    def load_members(self):
        try:
            with get_connection() as conn:
                rows = conn.cursor().execute("""
                    SELECT member_id, full_name, CONVERT(VARCHAR(10), date_of_birth, 23) AS dob,
                           phone_number, health_contact, LEFT(CONVERT(VARCHAR(8), wake_up_time, 108), 5) AS wake,
                           street, district, safety_status, monitoring_status
                    FROM MEMBER
                    ORDER BY member_id
                """).fetchall()
            self.member_rows = rows
            self.filter_members()
            self.load_dropdown_lookups()
        except pyodbc.Error as err:
            messagebox.showerror("Database Error", str(err))

    def filter_members(self):
        term = self.m_search.get().strip().lower()
        for item in self.member_tree.get_children():
            self.member_tree.delete(item)
        idx = 0
        for r in self.member_rows:
            display = (r.member_id, r.full_name, r.dob, r.phone_number, r.district, r.wake, r.safety_status, r.monitoring_status)
            if term and not any(term in str(v).lower() for v in display):
                continue
            tag = "odd" if idx % 2 else "even"
            self.member_tree.insert("", tk.END, values=display, tags=(tag,))
            idx += 1

    def select_member_row(self, _=None):
        sel = self.member_tree.focus()
        if not sel:
            return
        mid = int(self.member_tree.item(sel, "values")[0])
        for r in self.member_rows:
            if r.member_id == mid:
                self.clear_member_form(keep_selection=True)
                self.m_id.insert(0, str(r.member_id))
                self.m_name.insert(0, r.full_name)
                self.m_dob.insert(0, r.dob)
                self.m_phone.insert(0, r.phone_number)
                self.m_doctor.insert(0, r.health_contact)
                self.m_wake.insert(0, r.wake)
                self.m_street.insert(0, r.street)
                self.m_district.insert(0, r.district)
                self.m_safety.set(r.safety_status)
                self.m_monitor.set(r.monitoring_status)
                break

    def clear_member_form(self, keep_selection=False):
        for entry in (self.m_id, self.m_name, self.m_dob, self.m_phone, self.m_doctor, self.m_wake, self.m_street, self.m_district):
            entry.delete(0, tk.END)
        self.m_safety.set("Green")
        self.m_monitor.set("Active")
        if not keep_selection:
            self.member_tree.selection_remove(self.member_tree.selection())

    def insert_member(self):
        try:
            mid = int(self.m_id.get().strip())
            name = self.m_name.get().strip()
            dob = self.m_dob.get().strip()
            phone = self.m_phone.get().strip()
            doctor = self.m_doctor.get().strip()
            wake = self.m_wake.get().strip()
            street = self.m_street.get().strip()
            district = self.m_district.get().strip()
            if not all([name, dob, phone, doctor, wake, street, district]):
                raise ValueError("Please fill all required Member fields.")

            with get_connection() as conn:
                conn.cursor().execute("""
                    INSERT INTO MEMBER (
                        member_id, full_name, date_of_birth, phone_number,
                        health_contact, wake_up_time, safety_status,
                        street, district, city, monitoring_status
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'Cairo', ?)
                """, (mid, name, dob, phone, doctor, wake, self.m_safety.get(), street, district, self.m_monitor.get()))
                conn.commit()
            self.load_members()
            self.refresh_dependent_views()
            self.clear_member_form()
            self.set_status(f"Inserted Member ID {mid} into MEMBER.")
        except (ValueError, pyodbc.Error) as err:
            messagebox.showerror("Insert Member Failed", str(err))

    def update_member(self):
        try:
            mid = int(self.m_id.get().strip())
            name = self.m_name.get().strip()
            dob = self.m_dob.get().strip()
            phone = self.m_phone.get().strip()
            doctor = self.m_doctor.get().strip()
            wake = self.m_wake.get().strip()
            street = self.m_street.get().strip()
            district = self.m_district.get().strip()
            if not all([name, dob, phone, doctor, wake, street, district]):
                raise ValueError("Please fill all required Member fields.")

            with get_connection() as conn:
                cur = conn.cursor()
                cur.execute("""
                    UPDATE MEMBER
                    SET full_name = ?, date_of_birth = ?, phone_number = ?, health_contact = ?,
                        wake_up_time = ?, street = ?, district = ?,
                        safety_status = ?, monitoring_status = ?
                    WHERE member_id = ?
                """, (
                    name,
                    dob,
                    phone,
                    doctor,
                    wake,
                    street,
                    district,
                    self.m_safety.get(),
                    self.m_monitor.get(),
                    mid,
                ))
                if cur.rowcount == 0:
                    messagebox.showwarning("Not Found", f"No Member with ID {mid}.")
                    return
                conn.commit()
            self.load_members()
            self.load_visits()
            self.refresh_dependent_views()
            self.set_status(f"Updated Member ID {mid} in MEMBER.")
        except (ValueError, pyodbc.Error) as err:
            messagebox.showerror("Update Member Failed", str(err))

    def delete_member(self):
        text = self.m_id.get().strip()
        if not text:
            messagebox.showwarning("Select Member", "Select a member to delete first.")
            return
        if not messagebox.askyesno("Confirm Delete", f"Delete Member ID {text}?"):
            return
        try:
            mid = int(text)
            with get_connection() as conn:
                cur = conn.cursor()
                cur.execute("DELETE FROM MEMBER WHERE member_id = ?", (mid,))
                if cur.rowcount == 0:
                    messagebox.showwarning("Not Found", f"No Member with ID {mid}.")
                    return
                conn.commit()
            self.load_members()
            self.refresh_dependent_views()
            self.clear_member_form()
            self.set_status(f"Deleted Member ID {mid} from MEMBER.")
        except pyodbc.IntegrityError:
            messagebox.showerror(
                "Referential Integrity",
                "Cannot delete a member who has active subscriptions, hubs, alerts, or visits.\n"
                "Delete their visits first or delete a newly added member."
            )
        except (ValueError, pyodbc.Error) as err:
            messagebox.showerror("Delete Member Failed", str(err))

    def build_visits_tab(self, parent):
        parent.grid_columnconfigure(0, weight=0)
        parent.grid_columnconfigure(1, weight=1)
        parent.grid_rowconfigure(0, weight=1)

        form = ctk.CTkScrollableFrame(parent, fg_color=CARD, corner_radius=14, width=330)
        form.grid(row=0, column=0, sticky="ns", padx=(0, 14), pady=4)

        ctk.CTkLabel(
            form, text="Care Visit Scheduling",
            font=ctk.CTkFont("Segoe UI", 16, "bold"),
        ).pack(anchor="w", padx=18, pady=(14, 6))

        self.v_id = self.make_field(form, "Visit ID *", "e.g. 5006")

        ctk.CTkLabel(
            form, text="Member *", font=ctk.CTkFont(size=12),
            text_color=("#475569", "#94a3b8"),
        ).pack(anchor="w", padx=18, pady=(7, 1))
        self.v_member = ctk.CTkComboBox(
            form, values=[], state="readonly", height=34,
            corner_radius=8, fg_color=FIELD, border_width=0, button_color=ACCENT,
        )
        self.v_member.pack(fill="x", padx=18)

        ctk.CTkLabel(
            form, text="Caregiver *", font=ctk.CTkFont(size=12),
            text_color=("#475569", "#94a3b8"),
        ).pack(anchor="w", padx=18, pady=(7, 1))
        self.v_caregiver = ctk.CTkComboBox(
            form, values=[], state="readonly", height=34,
            corner_radius=8, fg_color=FIELD, border_width=0, button_color=ACCENT,
        )
        self.v_caregiver.pack(fill="x", padx=18)

        self.v_date = self.make_field(form, "Visit Date (YYYY-MM-DD) *", "2026-12-22")

        ctk.CTkLabel(
            form, text="Service Type *", font=ctk.CTkFont(size=12),
            text_color=("#475569", "#94a3b8"),
        ).pack(anchor="w", padx=18, pady=(7, 1))
        self.v_service = ctk.CTkComboBox(
            form, values=["Companionship", "Shopping", "Cleaning"], state="readonly",
            height=34, corner_radius=8, fg_color=FIELD, border_width=0, button_color=ACCENT,
        )
        self.v_service.pack(fill="x", padx=18)
        self.v_service.set("Companionship")

        self.v_start = self.make_field(form, "Start Time (HH:MM) *", "10:00")
        self.v_end = self.make_field(form, "End Time (HH:MM) *", "12:00")

        ctk.CTkLabel(
            form, text="Visit Status *", font=ctk.CTkFont(size=12),
            text_color=("#475569", "#94a3b8"),
        ).pack(anchor="w", padx=18, pady=(7, 1))
        self.v_status = ctk.CTkComboBox(
            form, values=["Scheduled", "Confirmed", "InProgress", "Completed", "Cancelled", "NoShow"],
            state="readonly", height=34, corner_radius=8, fg_color=FIELD, border_width=0, button_color=ACCENT,
        )
        self.v_status.pack(fill="x", padx=18)
        self.v_status.set("Scheduled")

        self.v_rating = self.make_field(form, "Family Rating (1-5, Completed only)", "")
        self.v_note = self.make_field(form, "Caregiver Note", "Routine wellness visit")

        btns = ctk.CTkFrame(form, fg_color="transparent")
        btns.pack(fill="x", padx=14, pady=(16, 12))
        btns.grid_columnconfigure((0, 1), weight=1)
        self.make_button(btns, "+ Insert Visit", GREEN, GREEN_HOVER, self.insert_visit, 0, 0)
        self.make_button(btns, "Update Visit", ACCENT, ACCENT_HOVER, self.update_visit, 0, 1)
        self.make_button(btns, "Delete Visit", RED, RED_HOVER, self.delete_visit, 1, 0)
        self.make_button(btns, "Clear Form", GRAY, GRAY_HOVER, self.clear_visit_form, 1, 1)

        card = ctk.CTkFrame(parent, fg_color=CARD, corner_radius=14)
        card.grid(row=0, column=1, sticky="nsew", pady=4)

        top = ctk.CTkFrame(card, fg_color="transparent")
        top.pack(fill="x", padx=18, pady=(14, 8))
        ctk.CTkLabel(
            top, text="Scheduled & Completed Visits",
            font=ctk.CTkFont("Segoe UI", 16, "bold"),
        ).pack(side="left")

        ctk.CTkButton(
            top, text="Refresh", width=90, height=32, corner_radius=8,
            fg_color=GRAY, hover_color=GRAY_HOVER, command=self.load_visits,
        ).pack(side="right")

        wrap = ctk.CTkFrame(card, fg_color="transparent")
        wrap.pack(fill="both", expand=True, padx=16, pady=(4, 16))

        cols = ("vid", "date", "member", "caregiver", "service", "time", "status", "rating")
        self.visit_tree = ttk.Treeview(
            wrap, columns=cols, show="headings", style="Sanad.Treeview", selectmode="browse"
        )
        visit_headers: list[tuple[str, str, int, TreeAnchor]] = [
            ("vid", "Visit ID", 65, "center"),
            ("date", "Date", 95, "center"),
            ("member", "Member", 155, "w"),
            ("caregiver", "Caregiver", 150, "w"),
            ("service", "Service", 105, "w"),
            ("time", "Window", 100, "center"),
            ("status", "Status", 90, "center"),
            ("rating", "Rating", 60, "center"),
        ]
        for col, text, w, anchor in visit_headers:
            self.visit_tree.heading(col, text=text)
            self.visit_tree.column(col, width=w, anchor=anchor)

        scroll = ctk.CTkScrollbar(wrap, command=self.visit_tree.yview)
        self.visit_tree.configure(yscrollcommand=scroll.set)
        self.visit_tree.pack(side="left", fill="both", expand=True)
        scroll.pack(side="right", fill="y")
        self.visit_tree.bind("<<TreeviewSelect>>", self.select_visit_row)

    def load_dropdown_lookups(self):
        with get_connection() as conn:
            cur = conn.cursor()
            m_rows = cur.execute("SELECT member_id, full_name FROM MEMBER ORDER BY member_id").fetchall()
            c_rows = cur.execute("SELECT caregiver_id, full_name FROM CAREGIVER ORDER BY caregiver_id").fetchall()
        self.member_lookup = {f"{r.member_id} - {r.full_name}": r.member_id for r in m_rows}
        self.caregiver_lookup = {f"{r.caregiver_id} - {r.full_name}": r.caregiver_id for r in c_rows}
        self.v_member.configure(values=list(self.member_lookup.keys()))
        self.v_caregiver.configure(values=list(self.caregiver_lookup.keys()))
        member_selection = self.v_member.get()
        caregiver_selection = self.v_caregiver.get()
        if self.member_lookup:
            if member_selection not in self.member_lookup:
                self.v_member.set(next(iter(self.member_lookup)))
        else:
            self.v_member.set("")
        if self.caregiver_lookup:
            if caregiver_selection not in self.caregiver_lookup:
                self.v_caregiver.set(next(iter(self.caregiver_lookup)))
        else:
            self.v_caregiver.set("")

    def load_visits(self):
        try:
            with get_connection() as conn:
                rows = conn.cursor().execute("""
                    SELECT v.visit_id, CONVERT(VARCHAR(10), v.visit_date, 23) AS vdate,
                           v.member_id, m.full_name AS member_name,
                           v.caregiver_id, c.full_name AS caregiver_name,
                           v.service_type,
                           LEFT(CONVERT(VARCHAR(8), v.start_time, 108), 5) AS stime,
                           LEFT(CONVERT(VARCHAR(8), v.end_time, 108), 5) AS etime,
                           v.visit_status, v.family_rating, v.visit_note
                    FROM VISIT AS v
                    INNER JOIN MEMBER AS m ON v.member_id = m.member_id
                    INNER JOIN CAREGIVER AS c ON v.caregiver_id = c.caregiver_id
                    ORDER BY v.visit_date DESC, v.visit_id DESC
                """).fetchall()
            self.visit_rows = rows
            for item in self.visit_tree.get_children():
                self.visit_tree.delete(item)
            for idx, r in enumerate(rows):
                tag = "odd" if idx % 2 else "even"
                self.visit_tree.insert(
                    "",
                    tk.END,
                    values=(
                        r.visit_id,
                        r.vdate,
                        r.member_name,
                        r.caregiver_name,
                        r.service_type,
                        f"{r.stime}-{r.etime}",
                        r.visit_status,
                        r.family_rating if r.family_rating is not None else "-",
                    ),
                    tags=(tag,),
                )
        except pyodbc.Error as err:
            messagebox.showerror("Load Visits Failed", str(err))

    def select_visit_row(self, _=None):
        sel = self.visit_tree.focus()
        if not sel:
            return
        vid = int(self.visit_tree.item(sel, "values")[0])
        for r in self.visit_rows:
            if r.visit_id == vid:
                self.clear_visit_form(keep_selection=True)
                self.v_id.insert(0, str(r.visit_id))
                self.v_member.set(f"{r.member_id} - {r.member_name}")
                self.v_caregiver.set(f"{r.caregiver_id} - {r.caregiver_name}")
                self.v_date.insert(0, r.vdate)
                self.v_service.set(r.service_type)
                self.v_start.insert(0, r.stime)
                self.v_end.insert(0, r.etime)
                self.v_status.set(r.visit_status)
                if r.family_rating is not None:
                    self.v_rating.insert(0, str(r.family_rating))
                if r.visit_note:
                    self.v_note.insert(0, r.visit_note)
                break

    def clear_visit_form(self, keep_selection=False):
        for entry in (self.v_id, self.v_date, self.v_start, self.v_end, self.v_rating, self.v_note):
            entry.delete(0, tk.END)
        self.v_service.set("Companionship")
        self.v_status.set("Scheduled")
        if not keep_selection:
            self.visit_tree.selection_remove(self.visit_tree.selection())

    def parse_rating(self, status):
        raw = self.v_rating.get().strip()
        if not raw:
            return None
        rating = int(raw)
        if status != "Completed" or not (1 <= rating <= 5):
            raise ValueError("BR-13: Family rating (1-5) is only allowed when Visit Status is 'Completed'.")
        return rating

    def insert_visit(self):
        try:
            vid = int(self.v_id.get().strip())
            mid = self.member_lookup[self.v_member.get()]
            cid = self.caregiver_lookup[self.v_caregiver.get()]
            vdate = self.v_date.get().strip()
            stime = self.v_start.get().strip()
            etime = self.v_end.get().strip()
            status = self.v_status.get()
            rating = self.parse_rating(status)
            note = self.v_note.get().strip() or None
            if not all([vdate, stime, etime]):
                raise ValueError("Please enter visit date, start time, and end time.")

            with get_connection() as conn:
                conn.cursor().execute("""
                    INSERT INTO VISIT (
                        visit_id, visit_date, service_type, visit_status,
                        advance_notice_sent, visit_note, family_rating,
                        start_time, end_time, check_in_code, check_out_code,
                        member_id, caregiver_id
                    ) VALUES (?, ?, ?, ?, 1, ?, ?, ?, ?, ?, ?, ?, ?)
                """, (
                    vid, vdate, self.v_service.get(), status, note, rating,
                    stime, etime, f"CHK{vid}", f"OUT{vid}", mid, cid
                ))
                conn.commit()
            self.load_visits()
            self.refresh_dependent_views()
            self.clear_visit_form()
            self.set_status(f"Inserted Visit ID {vid} into VISIT.")
        except (KeyError, ValueError, pyodbc.Error) as err:
            messagebox.showerror("Insert Visit Failed", str(err))

    def update_visit(self):
        try:
            vid = int(self.v_id.get().strip())
            member_selection = self.v_member.get()
            caregiver_selection = self.v_caregiver.get()
            vdate = self.v_date.get().strip()
            stime = self.v_start.get().strip()
            etime = self.v_end.get().strip()
            status = self.v_status.get()
            rating = self.parse_rating(status)
            note = self.v_note.get().strip() or None
            if not all([
                member_selection.strip(), caregiver_selection.strip(), vdate,
                self.v_service.get().strip(), stime, etime, status.strip(),
            ]):
                raise ValueError("Please fill all required Visit fields.")
            mid = self.member_lookup[member_selection]
            cid = self.caregiver_lookup[caregiver_selection]

            with get_connection() as conn:
                cur = conn.cursor()
                cur.execute("""
                    UPDATE VISIT
                    SET member_id = ?, caregiver_id = ?, visit_date = ?,
                        start_time = ?, end_time = ?, service_type = ?, visit_status = ?,
                        family_rating = ?, visit_note = ?
                    WHERE visit_id = ?
                """, (
                    mid, cid, vdate, stime, etime, self.v_service.get(),
                    status, rating, note, vid,
                ))
                if cur.rowcount == 0:
                    messagebox.showwarning("Not Found", f"No Visit with ID {vid}.")
                    return
                conn.commit()
            self.load_visits()
            self.refresh_dependent_views()
            self.set_status(f"Updated Visit ID {vid} in VISIT.")
        except (KeyError, ValueError, pyodbc.Error) as err:
            messagebox.showerror("Update Visit Failed", str(err))

    def delete_visit(self):
        text = self.v_id.get().strip()
        if not text:
            messagebox.showwarning("Select Visit", "Select a visit to delete first.")
            return
        if not messagebox.askyesno("Confirm Delete", f"Delete non-completed Visit ID {text}?"):
            return
        try:
            vid = int(text)
            with get_connection() as conn:
                cur = conn.cursor()
                cur.execute(
                    "DELETE FROM VISIT WHERE visit_id = ? AND visit_status <> 'Completed'",
                    (vid,),
                )
                if cur.rowcount == 0:
                    messagebox.showwarning(
                        "Cannot Delete",
                        "Visit not found or already 'Completed' (completed audit records are protected)."
                    )
                    return
                conn.commit()
            self.load_visits()
            self.refresh_dependent_views()
            self.clear_visit_form()
            self.set_status(f"Deleted Visit ID {vid} from VISIT.")
        except (ValueError, pyodbc.Error) as err:
            messagebox.showerror("Delete Visit Failed", str(err))

    def build_alerts_tab(self, parent):
        card = ctk.CTkFrame(parent, fg_color=CARD, corner_radius=14)
        card.pack(fill="both", expand=True, pady=4)

        top = ctk.CTkFrame(card, fg_color="transparent")
        top.pack(fill="x", padx=18, pady=(14, 8))
        ctk.CTkLabel(
            top,
            text="Live Escalation & IoT Hub Monitor",
            font=ctk.CTkFont("Segoe UI", 16, "bold"),
        ).pack(side="left")
        ctk.CTkButton(
            top, text="Refresh Alerts", width=120, height=32, corner_radius=8,
            fg_color=ACCENT, hover_color=ACCENT_HOVER, command=self.load_alerts_join,
        ).pack(side="right")

        wrap = ctk.CTkFrame(card, fg_color="transparent")
        wrap.pack(fill="both", expand=True, padx=16, pady=(4, 16))

        cols = ("aid", "member", "district", "hub", "type", "tier", "status", "caregiver", "outcome")
        self.alert_tree = ttk.Treeview(
            wrap, columns=cols, show="headings", style="Sanad.Treeview"
        )
        alert_headers: list[tuple[str, str, int, TreeAnchor]] = [
            ("aid", "Alert ID", 70, "center"),
            ("member", "Member", 160, "w"),
            ("district", "District", 105, "w"),
            ("hub", "Hub Battery / Power", 155, "center"),
            ("type", "Alert Type", 135, "w"),
            ("tier", "Tier", 55, "center"),
            ("status", "Status", 90, "center"),
            ("caregiver", "Dispatched Caregiver", 155, "w"),
            ("outcome", "Outcome", 145, "w"),
        ]
        for col, text, w, anchor in alert_headers:
            self.alert_tree.heading(col, text=text)
            self.alert_tree.column(col, width=w, anchor=anchor)

        scroll = ctk.CTkScrollbar(wrap, command=self.alert_tree.yview)
        self.alert_tree.configure(yscrollcommand=scroll.set)
        self.alert_tree.pack(side="left", fill="both", expand=True)
        scroll.pack(side="right", fill="y")

    def load_alerts_join(self):
        try:
            with get_connection() as conn:
                rows = conn.cursor().execute("""
                    SELECT a.alert_id, m.full_name AS member_name, m.district,
                           CASE WHEN h.member_id IS NULL THEN 'No Hub'
                                ELSE CONCAT(h.battery_status, '% (', h.power_status, ')')
                           END AS hub_info,
                           a.alert_type, a.escalation_level, a.alert_status,
                           COALESCE(c.full_name, 'Not Dispatched') AS caregiver_name,
                           COALESCE(a.outcome, 'Pending') AS outcome
                    FROM ALERT AS a
                    INNER JOIN MEMBER AS m ON a.member_id = m.member_id
                    LEFT JOIN HOME_HUB AS h ON m.member_id = h.member_id
                    LEFT JOIN CAREGIVER AS c ON a.caregiver_id = c.caregiver_id
                    ORDER BY a.escalation_level DESC, a.alert_timestamp DESC
                """).fetchall()
            for item in self.alert_tree.get_children():
                self.alert_tree.delete(item)
            for idx, r in enumerate(rows):
                tag = "odd" if idx % 2 else "even"
                self.alert_tree.insert(
                    "",
                    tk.END,
                    values=(
                        r.alert_id, r.member_name, r.district, r.hub_info,
                        r.alert_type, f"Tier {r.escalation_level}", r.alert_status,
                        r.caregiver_name, r.outcome
                    ),
                    tags=(tag,),
                )
        except pyodbc.Error as err:
            messagebox.showerror("Alerts Query Failed", str(err))

    def build_report_tab(self, parent):
        card = ctk.CTkFrame(parent, fg_color=CARD, corner_radius=14)
        card.pack(fill="both", expand=True, pady=4)

        top = ctk.CTkFrame(card, fg_color="transparent")
        top.pack(fill="x", padx=18, pady=(14, 8))
        ctk.CTkLabel(
            top,
            text="Sanad Home Care Services - Operations and Wellbeing Report",
            font=ctk.CTkFont("Segoe UI", 16, "bold"),
        ).pack(side="left")

        ctk.CTkButton(
            top, text="Export Report (.txt)", width=150, height=34, corner_radius=8,
            fg_color=GREEN, hover_color=GREEN_HOVER, command=self.export_report,
        ).pack(side="right", padx=(8, 0))

        ctk.CTkButton(
            top, text="Generate Live Report", width=165, height=34, corner_radius=8,
            fg_color=ACCENT, hover_color=ACCENT_HOVER, command=self.generate_report,
        ).pack(side="right")

        self.report_box = ctk.CTkTextbox(
            card, font=ctk.CTkFont("Consolas", 12), corner_radius=10,
            fg_color=FIELD, state="disabled",
        )
        self.report_box.pack(fill="both", expand=True, padx=18, pady=(6, 18))

    def generate_report(self):
        try:
            with get_connection() as conn:
                cur = conn.cursor()
                summary = cur.execute("""
                    SELECT
                        (SELECT COUNT(*) FROM MEMBER WHERE monitoring_status = 'Active') AS active_members,
                        (SELECT COUNT(*) FROM ALERT WHERE alert_status IN ('Open', 'Escalated')) AS open_alerts,
                        (SELECT COUNT(*) FROM VISIT WHERE visit_status = 'Completed') AS completed_visits,
                        (SELECT COALESCE(SUM(total_amount), 0) FROM INVOICE WHERE payment_status = 'Paid') AS collected_egp,
                        (SELECT COALESCE(SUM(total_amount), 0) FROM INVOICE WHERE payment_status IN ('Unpaid', 'Overdue')) AS pending_egp
                """).fetchone()
                if summary is None:
                    messagebox.showerror(
                        "Report Generation Failed",
                        "The report summary query returned no result.",
                    )
                    return

                rows = cur.execute("""
                    WITH VisitAgg AS (
                        SELECT member_id, COUNT(*) AS completed_visits
                        FROM VISIT
                        WHERE visit_status = 'Completed'
                        GROUP BY member_id
                    ),
                    AlertAgg AS (
                        SELECT member_id, COUNT(*) AS total_alerts
                        FROM ALERT
                        GROUP BY member_id
                    ),
                    BillingAgg AS (
                        SELECT
                            s.member_id,
                            COUNT(i.invoice_id) AS invoice_count,
                            SUM(CASE WHEN i.payment_status = 'Paid' THEN 1 ELSE 0 END) AS paid_count,
                            SUM(CASE WHEN i.payment_status = 'Unpaid' THEN 1 ELSE 0 END) AS unpaid_count,
                            SUM(CASE WHEN i.payment_status = 'Overdue' THEN 1 ELSE 0 END) AS overdue_count
                        FROM SUBSCRIPTION AS s
                        LEFT JOIN INVOICE AS i ON s.subscription_id = i.subscription_id
                        GROUP BY s.member_id
                    ),
                    LatestDailyReport AS (
                        SELECT
                            member_id,
                            activity_trend,
                            ROW_NUMBER() OVER (
                                PARTITION BY member_id
                                ORDER BY report_date DESC
                            ) AS report_rank
                        FROM WELLBEING_REPORT
                        WHERE report_type = 'Daily'
                    )
                    SELECT
                        m.member_id,
                        m.full_name,
                        m.district,
                        m.safety_status,
                        COALESCE(s.plan_type, 'None') AS plan_type,
                        CASE WHEN ba.member_id IS NULL OR ba.invoice_count = 0 THEN 'N/A'
                             ELSE CONCAT(
                                 'P', ba.paid_count, ' U', ba.unpaid_count, ' O', ba.overdue_count
                             )
                        END AS invoice_status,
                        COALESCE(va.completed_visits, 0) AS completed_visits,
                        COALESCE(aa.total_alerts, 0) AS total_alerts,
                        COALESCE(wr.activity_trend, 'No daily trend logged') AS latest_trend
                    FROM MEMBER AS m
                    LEFT JOIN SUBSCRIPTION AS s ON m.member_id = s.member_id
                    LEFT JOIN BillingAgg AS ba ON m.member_id = ba.member_id
                    LEFT JOIN VisitAgg AS va ON m.member_id = va.member_id
                    LEFT JOIN AlertAgg AS aa ON m.member_id = aa.member_id
                    LEFT JOIN LatestDailyReport AS wr
                        ON m.member_id = wr.member_id AND wr.report_rank = 1
                    ORDER BY m.safety_status DESC, m.member_id ASC
                """).fetchall()

            columns = [
                ("ID", 11),
                ("Member Name", 22),
                ("District", 13),
                ("Flag", 7),
                ("Plan", 14),
                ("Billing", 17),
                ("Visits", 7),
                ("Alerts", 7),
            ]
            table_width = sum(width for _, width in columns) + len(columns) - 1

            def fit_column(value, width):
                text = str(value)
                if len(text) > width:
                    text = text[:width - 3] + "..."
                return f"{text:<{width}}"

            lines = [
                "=" * table_width,
                "Sanad Home Care Services - Operations and Wellbeing Report",
                f"Generated On: {datetime.datetime.now().strftime('%Y-%m-%d %H:%M:%S')} (Cairo Operations)",
                "=" * table_width,
                f"Active Monitored Members : {summary.active_members}",
                f"Open / Escalated Alerts  : {summary.open_alerts}",
                f"Completed Care Visits    : {summary.completed_visits}",
                f"Collected Revenue (EGP)  : {summary.collected_egp:,.2f} EGP",
                f"Unpaid / Overdue (EGP)   : {summary.pending_egp:,.2f} EGP",
                "-" * table_width,
                " ".join(fit_column(label, width) for label, width in columns),
                "-" * table_width,
            ]
            for r in rows:
                values = (
                    r.member_id, r.full_name, r.district, r.safety_status,
                    r.plan_type, r.invoice_status, r.completed_visits, r.total_alerts,
                )
                lines.append(" ".join(
                    fit_column(value, width)
                    for value, (_, width) in zip(values, columns)
                ))
                lines.append(f"      Latest Wellbeing Trend: {r.latest_trend}")
            lines.append("=" * table_width)

            self.report_box.configure(state="normal")
            try:
                self.report_box.delete("1.0", tk.END)
                self.report_box.insert("1.0", "\n".join(lines))
            finally:
                self.report_box.configure(state="disabled")
            self.set_status("Generated live Care & Billing Report.")
        except pyodbc.Error as err:
            messagebox.showerror("Report Generation Failed", str(err))

    def refresh_dependent_views(self):
        self.load_alerts_join()
        self.generate_report()

    def export_report(self):
        path = filedialog.asksaveasfilename(
            defaultextension=".txt",
            filetypes=[("Text Report", "*.txt")],
            initialfile="Sanad_Wellbeing_Billing_Report.txt",
        )
        if not path:
            return
        with open(path, "w", encoding="utf-8") as f:
            f.write(self.report_box.get("1.0", tk.END))
        self.set_status(f"Report exported to {path}")


if __name__ == "__main__":
    SanadApp().mainloop()