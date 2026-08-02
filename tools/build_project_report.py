#!/usr/bin/env python3
"""Build the WOOLF-formatted project report from the supplied template."""

from __future__ import annotations

import argparse
import json
import shutil
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont
from docx import Document
from docx.enum.section import WD_SECTION_START
from docx.enum.table import WD_ALIGN_VERTICAL, WD_CELL_VERTICAL_ALIGNMENT
from docx.enum.text import (
    WD_ALIGN_PARAGRAPH,
    WD_BREAK,
    WD_LINE_SPACING,
    WD_TAB_ALIGNMENT,
    WD_TAB_LEADER,
)
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Inches, Pt, RGBColor


ROOT = Path(__file__).resolve().parents[1]
DOCS = ROOT / "docs"
DIAGRAMS = DOCS / "diagrams"
STUDENT_NAME = "Vineet Singh Rajput"
STUDENT_EMAIL = "vineetishere1@gmail.com"
MODULE_START_DATE = "26 September 2023"
MODULE_END_DATE = "5 June 2024"


def font(run, size=12, bold=False, color="000000", name="Times New Roman"):
    """Apply the report's Word font settings to a python-docx run."""
    run.font.name = name
    run._element.get_or_add_rPr().rFonts.set(qn("w:ascii"), name)
    run._element.get_or_add_rPr().rFonts.set(qn("w:hAnsi"), name)
    run.font.size = Pt(size)
    run.font.bold = bold
    run.font.color.rgb = RGBColor.from_string(color)


def set_cell_shading(cell, fill):
    """Set a table cell background color using low-level Word XML."""
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = tc_pr.find(qn("w:shd"))
    if shd is None:
        shd = OxmlElement("w:shd")
        tc_pr.append(shd)
    shd.set(qn("w:fill"), fill)


def set_cell_width(cell, width_inches):
    """Set a fixed table cell width so generated tables fit the template."""
    tc_pr = cell._tc.get_or_add_tcPr()
    tc_w = tc_pr.find(qn("w:tcW"))
    if tc_w is None:
        tc_w = OxmlElement("w:tcW")
        tc_pr.append(tc_w)
    tc_w.set(qn("w:w"), str(int(width_inches * 1440)))
    tc_w.set(qn("w:type"), "dxa")


def set_repeat_table_header(row):
    """Mark a table row as repeatable on each page in the generated document."""
    tr_pr = row._tr.get_or_add_trPr()
    repeat = OxmlElement("w:tblHeader")
    repeat.set(qn("w:val"), "true")
    tr_pr.append(repeat)


def set_table_borders(table):
    """Apply visible borders to every edge of a generated Word table."""
    tbl_pr = table._tbl.tblPr
    borders = tbl_pr.find(qn("w:tblBorders"))
    if borders is None:
        borders = OxmlElement("w:tblBorders")
        tbl_pr.append(borders)
    for edge in ("top", "left", "bottom", "right", "insideH", "insideV"):
        element = OxmlElement(f"w:{edge}")
        element.set(qn("w:val"), "single")
        element.set(qn("w:sz"), "6")
        element.set(qn("w:color"), "808080")
        borders.append(element)


def add_page_number(paragraph):
    """Insert a dynamic Word page-number field into a footer paragraph."""
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = paragraph.add_run()
    begin = OxmlElement("w:fldChar")
    begin.set(qn("w:fldCharType"), "begin")
    instruction = OxmlElement("w:instrText")
    instruction.set(qn("xml:space"), "preserve")
    instruction.text = " PAGE "
    end = OxmlElement("w:fldChar")
    end.set(qn("w:fldCharType"), "end")
    run._r.extend([begin, instruction, end])
    font(run, 10)


def create_bullet_numbering(document):
    """Create a custom bullet numbering definition and return its Word numbering id."""
    numbering = document.part.numbering_part.element
    abstract_ids = [
        int(node.get(qn("w:abstractNumId")))
        for node in numbering.findall(qn("w:abstractNum"))
    ]
    num_ids = [int(node.get(qn("w:numId"))) for node in numbering.findall(qn("w:num"))]
    abstract_id = max(abstract_ids, default=0) + 1
    num_id = max(num_ids, default=0) + 1
    abstract = OxmlElement("w:abstractNum")
    abstract.set(qn("w:abstractNumId"), str(abstract_id))
    multi = OxmlElement("w:multiLevelType")
    multi.set(qn("w:val"), "singleLevel")
    abstract.append(multi)
    level = OxmlElement("w:lvl")
    level.set(qn("w:ilvl"), "0")
    start = OxmlElement("w:start")
    start.set(qn("w:val"), "1")
    level.append(start)
    num_fmt = OxmlElement("w:numFmt")
    num_fmt.set(qn("w:val"), "bullet")
    level.append(num_fmt)
    level_text = OxmlElement("w:lvlText")
    level_text.set(qn("w:val"), "•")
    level.append(level_text)
    p_pr = OxmlElement("w:pPr")
    tabs = OxmlElement("w:tabs")
    tab = OxmlElement("w:tab")
    tab.set(qn("w:val"), "num")
    tab.set(qn("w:pos"), "720")
    tabs.append(tab)
    p_pr.append(tabs)
    ind = OxmlElement("w:ind")
    ind.set(qn("w:left"), "720")
    ind.set(qn("w:hanging"), "360")
    p_pr.append(ind)
    level.append(p_pr)
    abstract.append(level)
    numbering.append(abstract)
    num = OxmlElement("w:num")
    num.set(qn("w:numId"), str(num_id))
    abstract_ref = OxmlElement("w:abstractNumId")
    abstract_ref.set(qn("w:val"), str(abstract_id))
    num.append(abstract_ref)
    numbering.append(num)
    return num_id


REGULAR_FONT = "/System/Library/Fonts/Supplemental/Arial.ttf"
BOLD_FONT = "/System/Library/Fonts/Supplemental/Arial Bold.ttf"


def diagram_canvas(title):
    """Create a common drawing canvas for architecture diagrams."""
    image = Image.new("RGB", (1200, 680), "white")
    draw = ImageDraw.Draw(image)
    title_font = ImageFont.truetype(BOLD_FONT, 30)
    draw.text((600, 35), title, font=title_font, fill="#111111", anchor="mm")
    return image, draw


def box(draw, x, y, w, h, text, fill="#EAF1FB", edge="#245A9B"):
    """Draw a rounded diagram box using logical grid coordinates."""
    scale_x, scale_y = 120, 100
    left, top = int(x * scale_x), int((6 - y - h) * scale_y + 70)
    right, bottom = int((x + w) * scale_x), int((6 - y) * scale_y + 70)
    draw.rounded_rectangle(
        (left, top, right, bottom), radius=12, fill=fill, outline=edge, width=3
    )
    text_font = ImageFont.truetype(REGULAR_FONT, 18)
    lines = text.split("\n")
    line_height = 22
    start_y = (top + bottom) / 2 - (len(lines) - 1) * line_height / 2
    for index, line in enumerate(lines):
        draw.text(
            ((left + right) / 2, start_y + index * line_height),
            line,
            font=text_font,
            fill="#111111",
            anchor="mm",
        )


def arrow(draw, x1, y1, x2, y2):
    """Draw a directional connector between logical diagram coordinates."""
    sx, sy = int(x1 * 120), int((6 - y1) * 100 + 70)
    ex, ey = int(x2 * 120), int((6 - y2) * 100 + 70)
    draw.line((sx, sy, ex, ey), fill="#444444", width=3)
    import math

    angle = math.atan2(ey - sy, ex - sx)
    length = 14
    points = [
        (ex, ey),
        (ex - length * math.cos(angle - 0.45), ey - length * math.sin(angle - 0.45)),
        (ex - length * math.cos(angle + 0.45), ey - length * math.sin(angle + 0.45)),
    ]
    draw.polygon(points, fill="#444444")


def make_diagrams():
    """Generate all PNG diagrams referenced by the Word report."""
    DIAGRAMS.mkdir(parents=True, exist_ok=True)

    image, draw = diagram_canvas("Three-Module Platform Architecture")
    box(draw, 0.3, 3.7, 1.6, 1, "Admin / Reviewer", "#F5F5F5", "#555555")
    box(draw, 2.5, 4.2, 2.1, 1, "Agent Management\n:8081")
    box(draw, 2.5, 2.7, 2.1, 1, "Campaign Management\n:8082")
    box(draw, 5.3, 3.45, 2.0, 1, "Calling Service\n:8083", "#E7F6EE", "#237A4B")
    box(draw, 8.1, 4.35, 1.5, 0.8, "MongoDB", "#FFF1DA", "#A66400")
    box(draw, 8.1, 3.15, 1.5, 0.8, "Redis", "#FFE8E8", "#A33A3A")
    box(draw, 8.1, 1.95, 1.5, 0.8, "Exotel", "#F0E9FF", "#6441A5")
    box(draw, 5.2, 1.55, 2.2, 0.9, "OpenAI / ElevenLabs", "#F0E9FF", "#6441A5")
    for coords in [
        (1.9, 4.2, 2.5, 4.65),
        (1.9, 4.0, 2.5, 3.2),
        (4.6, 3.2, 5.3, 3.8),
        (4.6, 4.65, 5.3, 4.1),
        (7.3, 4.15, 8.1, 4.7),
        (7.3, 3.8, 8.1, 3.55),
        (7.3, 3.55, 8.1, 2.35),
        (6.3, 3.45, 6.3, 2.45),
    ]:
        arrow(draw, *coords)
    image.save(DIAGRAMS / "architecture.png")

    image, draw = diagram_canvas("Outbound Call Processing Sequence")
    labels = [
        "Lead Scheduler",
        "Campaign Service",
        "Calling Service",
        "Exotel",
        "AI Provider",
    ]
    xs = [0.6, 2.5, 4.4, 6.3, 8.2]
    for x, label in zip(xs, labels):
        box(draw, x, 4.75, 1.25, 0.65, label, "#EAF1FB", "#245A9B")
        px = int((x + 0.625) * 120)
        draw.line(
            (px, int((6 - 4.75) * 100 + 70), px, int((6 - 0.65) * 100 + 70)),
            fill="#999999",
            width=2,
        )
    events = [
        (0, 1, 4.15, "due lead"),
        (1, 2, 3.55, "start call"),
        (2, 4, 2.95, "bootstrap AI"),
        (2, 3, 2.35, "connect"),
        (3, 2, 1.75, "status callback"),
        (2, 1, 1.15, "call result"),
    ]
    for source, target, y, label in events:
        arrow(draw, xs[source] + 0.65, y, xs[target] + 0.65, y)
        draw.text(
            (((xs[source] + xs[target]) / 2 + 0.65) * 120, (6 - y - 0.12) * 100 + 70),
            label,
            font=ImageFont.truetype(REGULAR_FONT, 15),
            fill="#333333",
            anchor="mm",
        )
    image.save(DIAGRAMS / "outbound-sequence.png")

    image, draw = diagram_canvas("Persistence and Redis Key Model")
    box(draw, 0.5, 3.7, 2.1, 1, "agents\nMongoDB document")
    box(draw, 0.5, 2.1, 2.1, 1, "campaigns\nMongoDB document")
    box(draw, 0.5, 0.5, 2.1, 1, "leads\nMongoDB document")
    box(draw, 4, 3.7, 2.4, 1, "agent-config::{id}\nRedis cache", "#FFE8E8", "#A33A3A")
    box(
        draw,
        4,
        2.1,
        2.4,
        1,
        "campaign:due-leads\nRedis sorted set",
        "#FFE8E8",
        "#A33A3A",
    )
    box(
        draw,
        4,
        0.5,
        2.4,
        1,
        "live-call::{uuid}\nRedis value + TTL",
        "#FFE8E8",
        "#A33A3A",
    )
    box(
        draw,
        7.7,
        2.1,
        1.8,
        1,
        "Provider APIs\n(no durable secret)",
        "#F0E9FF",
        "#6441A5",
    )
    for y in [4.2, 2.6, 1.0]:
        arrow(draw, 2.6, y, 4, y)
    arrow(draw, 6.4, 2.6, 7.7, 2.6)
    arrow(draw, 6.4, 1.0, 7.7, 2.35)
    image.save(DIAGRAMS / "data-model.png")

    image, draw = diagram_canvas("Reference Cloud Deployment")
    box(draw, 0.3, 3.8, 1.5, 0.9, "Internet / Admin", "#F5F5F5", "#555555")
    box(draw, 2.25, 3.8, 1.6, 0.9, "Load Balancer")
    for x, label in [
        (4.4, "Agent Service"),
        (6.3, "Campaign Service"),
        (8.2, "Calling Service"),
    ]:
        box(draw, x, 4.35, 1.4, 0.8, label)
    box(
        draw,
        4.4,
        2.55,
        2.2,
        0.9,
        "MongoDB Atlas\nprivate network",
        "#FFF1DA",
        "#A66400",
    )
    box(
        draw,
        7.1,
        2.55,
        2.2,
        0.9,
        "Managed Redis\nTLS + persistence",
        "#FFE8E8",
        "#A33A3A",
    )
    box(draw, 5.6, 0.8, 2.5, 0.9, "Secrets + Monitoring", "#E7F6EE", "#237A4B")
    arrow(draw, 1.8, 4.25, 2.25, 4.25)
    arrow(draw, 3.85, 4.25, 4.4, 4.7)
    arrow(draw, 3.85, 4.25, 6.3, 4.7)
    arrow(draw, 3.85, 4.25, 8.2, 4.7)
    for x in [5.1, 7.0, 8.9]:
        arrow(draw, x, 4.35, 5.5 if x < 6 else 8.2, 3.45)
    arrow(draw, 6.85, 2.55, 6.85, 1.7)
    image.save(DIAGRAMS / "deployment.png")


def clear_after(document, marker):
    """Remove template content after a marker so generated sections can replace it."""
    body = document._element.body
    marker_element = None
    for paragraph in document.paragraphs:
        if paragraph.text.strip() == marker:
            marker_element = paragraph._element
            break
    if marker_element is None:
        raise ValueError(f"Template marker not found: {marker}")
    found = False
    for child in list(body):
        if child is marker_element:
            found = True
        if found and child.tag != qn("w:sectPr"):
            body.remove(child)


class Report:
    """Provides helpers that add consistently styled pages, tables, figures, and body text."""

    def __init__(self, doc, toc_pages):
        """Initialize numbering state and keep the target Word document reference."""
        self.doc = doc
        self.toc_pages = toc_pages
        self.table_number = 0
        self.figure_number = 0
        self.bullet_num_id = create_bullet_numbering(doc)

    def page(self, title, level=1):
        """Add a new report page heading at the requested outline level."""
        self.doc.add_page_break()
        p = self.doc.add_paragraph()
        p.style = self.doc.styles["Heading 1" if level == 1 else "Heading 2"]
        p.alignment = (
            WD_ALIGN_PARAGRAPH.CENTER if level == 1 else WD_ALIGN_PARAGRAPH.LEFT
        )
        p.paragraph_format.keep_with_next = True
        r = p.add_run(title)
        font(r, 14, True)
        return p

    def heading(self, text):
        """Add a second-level heading without forcing a page break."""
        p = self.doc.add_paragraph()
        p.style = self.doc.styles["Heading 2"]
        p.paragraph_format.keep_with_next = True
        r = p.add_run(text)
        font(r, 14, True)

    def body(self, text):
        """Add a justified body paragraph with the report's standard spacing."""
        p = self.doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        p.paragraph_format.line_spacing = 1.5
        p.paragraph_format.space_after = Pt(6)
        r = p.add_run(text)
        font(r, 12)
        return p

    def bullets(self, items):
        """Add a sequence of bullet paragraphs using the generated numbering style."""
        for item in items:
            p = self.doc.add_paragraph()
            p_pr = p._p.get_or_add_pPr()
            num_pr = OxmlElement("w:numPr")
            ilvl = OxmlElement("w:ilvl")
            ilvl.set(qn("w:val"), "0")
            num_id = OxmlElement("w:numId")
            num_id.set(qn("w:val"), str(self.bullet_num_id))
            num_pr.extend([ilvl, num_id])
            p_pr.append(num_pr)
            p.paragraph_format.line_spacing = 1.5
            p.paragraph_format.space_after = Pt(3)
            font(p.add_run(item), 12)

    def table(self, caption, headers, rows, widths=None):
        """Add a numbered table with shaded headers and fixed column widths."""
        self.table_number += 1
        p = self.doc.add_paragraph()
        p.paragraph_format.space_before = Pt(6)
        p.paragraph_format.space_after = Pt(4)
        font(p.add_run(f"Table {self.table_number:02d}: {caption}"), 11, True)
        table = self.doc.add_table(rows=1, cols=len(headers))
        table.autofit = False
        set_table_borders(table)
        set_repeat_table_header(table.rows[0])
        widths = widths or [6.0 / len(headers)] * len(headers)
        for i, value in enumerate(headers):
            cell = table.rows[0].cells[i]
            set_cell_width(cell, widths[i])
            set_cell_shading(cell, "D9E2F3")
            cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
            cell.paragraphs[0].alignment = WD_ALIGN_PARAGRAPH.CENTER
            font(cell.paragraphs[0].add_run(str(value)), 10, True)
        for row in rows:
            cells = table.add_row().cells
            for i, value in enumerate(row):
                set_cell_width(cells[i], widths[i])
                cells[i].vertical_alignment = WD_ALIGN_VERTICAL.CENTER
                p = cells[i].paragraphs[0]
                p.paragraph_format.space_after = Pt(1)
                p.paragraph_format.line_spacing = 1
                font(p.add_run(str(value)), 10)
        self.doc.add_paragraph().paragraph_format.space_after = Pt(2)

    def figure(self, filename, caption, width=6.0):
        """Add a numbered diagram figure from the generated diagrams directory."""
        self.figure_number += 1
        p = self.doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.add_run().add_picture(str(DIAGRAMS / filename), width=Inches(width))
        c = self.doc.add_paragraph()
        c.alignment = WD_ALIGN_PARAGRAPH.CENTER
        font(c.add_run(f"Figure {self.figure_number:02d}: {caption}"), 11, True)

    def toc(self, entries):
        """Add a static table of contents using supplied page-number mappings."""
        p = self.doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        font(p.add_run("Table of Contents"), 14, True)
        for title in entries:
            p = self.doc.add_paragraph()
            p.paragraph_format.space_after = Pt(0)
            p.paragraph_format.line_spacing = 1
            p.paragraph_format.tab_stops.add_tab_stop(
                Inches(5.75), WD_TAB_ALIGNMENT.RIGHT, WD_TAB_LEADER.DOTS
            )
            font(p.add_run(title), 10.5)
            font(p.add_run("\t" + str(self.toc_pages.get(title, ""))), 10.5)


def replace_placeholders(doc):
    """Replace template placeholders with project-specific report metadata."""
    replacements = {
        "<Full Name of the Student>": STUDENT_NAME,
        "<Month of Submission like June, 2024>": "August 2026",
        "<Registered Scaler Email ID>": STUDENT_EMAIL,
        "DD/MM/YYYY <Date of Submission>": "02/08/2026",
        "< Project Module start date >": MODULE_START_DATE,
        "< Module end date >": MODULE_END_DATE,
        "<Full Name of the Candidate>": STUDENT_NAME,
        "<Signature of the Candidate>": "[STUDENT SIGNATURE]",
        "Date: XX Month 20XX": "Date: 02 August 2026",
    }
    for paragraph in doc.paragraphs:
        original = paragraph.text
        if original.strip() == "Applied Software Project Report":
            for run in paragraph.runs:
                if not run._r.xpath(".//w:drawing"):
                    run.text = ""
            paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
            font(
                paragraph.add_run("AI-Powered Voice Campaign\nOrchestration Platform"),
                16,
                True,
            )
            continue
        updated = original
        for old, new in replacements.items():
            updated = updated.replace(old, new)
        if updated != original:
            for run in paragraph.runs:
                run.text = ""
            font(
                paragraph.add_run(updated),
                12,
                paragraph.alignment == WD_ALIGN_PARAGRAPH.CENTER,
            )
        if original.startswith("<Insert a Paragraph"):
            for run in paragraph.runs:
                run.text = ""
            font(
                paragraph.add_run(
                    "I express my sincere gratitude to my project supervisor, Scaler instructors, peers, and family for their guidance and encouragement. Their feedback helped shape the system boundaries, testing approach, and documentation of this applied software project. I also acknowledge the official technical documentation of Spring, MongoDB, Redis, Exotel, OpenAI, and ElevenLabs, which was consulted while designing the integrations."
                ),
                12,
            )
            paragraph.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
            paragraph.paragraph_format.line_spacing = 1.5


def add_front_lists(report):
    """Add the table of contents plus list-of-tables and list-of-figures pages."""
    report.toc(TOC_ENTRIES)
    report.page("List of Tables")
    tables = [
        "Module responsibilities",
        "Stakeholder requirements",
        "Functional requirements",
        "Non-functional requirements",
        "Core use cases",
        "Design patterns",
        "Agent document fields",
        "Campaign document fields",
        "Lead document fields",
        "Redis key catalogue",
        "Failure handling policy",
        "REST API catalogue",
        "Operational failure modes",
        "Security controls",
        "Automated test results",
        "Technology selection",
        "Configuration variables",
        "Detailed test cases",
        "Risk register",
    ]
    for i, title in enumerate(tables, 1):
        report.body(f"Table {i:02d}: {title}")
    report.page("List of Figures")
    figures = [
        "Three-module platform architecture",
        "Outbound call processing sequence",
        "Persistence and Redis key model",
        "Reference cloud deployment",
    ]
    for i, title in enumerate(figures, 1):
        report.body(f"Figure {i:02d}: {title}")


TOC_ENTRIES = [
    "Abstract",
    "1. Project Description",
    "2. Requirement Gathering",
    "3. System Architecture",
    "4. Class Design",
    "5. Database Schema Design",
    "6. Feature Development Process",
    "7. API Design",
    "8. Performance and Reliability",
    "9. Security and Privacy",
    "10. Testing and Validation",
    "11. Deployment Flow",
    "12. Technologies Used",
    "13. Conclusion",
    "References",
    "Appendix A - API Examples",
    "Appendix B - Data Dictionary",
    "Appendix C - Test Catalogue",
    "Appendix D - Operations Runbook",
    "Appendix E - Future Roadmap",
]


def add_content(r):
    """Write the full project report narrative into the prepared Word document."""
    r.page("Abstract")
    r.body(
        "This applied software project presents an AI-powered voice campaign orchestration platform implemented as a Java 21 and Spring Boot multi-module repository. The platform addresses a practical operational problem: organisations need to configure conversational agents, select an AI provider, schedule lawful and time-bounded calls to leads, track retries, and maintain live call context without mixing durable business data with transient media-session state. The solution separates these concerns into agent-management, campaign-management, and calling-service modules."
    )
    r.body(
        "Agent and campaign records are stored in MongoDB because their configuration structures evolve and include nested prompts, tools, retry policies, and lead attributes. Redis is used for cached agent reads, a sorted-set queue of due lead attempts, scheduler coordination, and time-limited live call sessions. Exotel is isolated behind a telephony gateway. AI conversations are routed through provider adapters for OpenAI Realtime, ElevenLabs Agents, or an OpenAI chat-completion pipeline with ElevenLabs speech-to-text and text-to-speech models. The repository includes Docker-based local infrastructure, environment-based secret handling, validation, CSV lead import, analytics, and automated domain tests."
    )
    r.body(
        "The completed implementation demonstrates modular design, strategy-based provider routing, exponential retry calculation, campaign time-zone enforcement, and callback-driven status transitions. Nine automated tests pass across the three modules. External provider calls are disabled by default so the project can be reviewed without incurring charges or placing real calls. The resulting design is suitable as a demonstrable backend foundation and identifies clear production extensions for authentication, message brokering, audio streaming, audit trails, and observability."
    )

    r.page("1. Project Description")
    r.heading("1.1 Background and problem statement")
    r.body(
        "Voice campaigns combine configuration management, bulk scheduling, telephony, real-time media, and post-call analytics. Treating these as one application creates tight coupling: a slow provider can block lead ingestion, transient WebSocket state can leak into durable storage, and a deployment needed for call-media changes can interrupt campaign administration. The project therefore applies separation of concerns at service and persistence levels."
    )
    r.body(
        "The target users are administrators who design voice agents and campaigns, campaign operators who upload lead data and monitor outcomes, and integration components that receive telephony callbacks. A lead should be dialled only when its campaign is active, its local date is valid, and its current local time falls inside the daily call window. A failed or unanswered call may be retried according to an explicit policy, while an answered or exhausted lead must not be scheduled again."
    )
    r.table(
        "Module responsibilities",
        ["Module", "Primary responsibility", "Storage"],
        [
            [
                "agent-management",
                "Create, activate, and retrieve AI agent definitions",
                "MongoDB + Redis cache",
            ],
            [
                "campaign-management",
                "Campaign windows, lead intake, retry queue, analytics",
                "MongoDB + Redis sorted set",
            ],
            [
                "calling-service",
                "Live sessions, telephony initiation, callbacks, AI routing",
                "Redis with TTL",
            ],
        ],
        [1.5, 3.4, 1.4],
    )

    r.page("1.2 Objectives, scope, and success criteria", level=2)
    r.body(
        "The primary objective is to deliver a reviewer-friendly Spring Boot repository that shows the end-to-end control flow without requiring paid credentials. Success is defined by clear module boundaries, compilable code, deterministic unit tests, safe configuration, and traceable API operations. The system must represent three AI execution modes while keeping third-party details behind adapters."
    )
    r.bullets(
        [
            "Create and activate an agent with prompt, first message, tools, model, voice, STT/TTS, and provider settings.",
            "Create a time-zone aware inbound or outbound campaign linked to an agent and caller number.",
            "Accept individual leads and CSV batches, preserving optional custom attributes.",
            "Place due leads in a Redis sorted set and apply bounded exponential retry delays.",
            "Initiate Exotel calls, store live sessions only in Redis, consume callbacks, and update lead analytics.",
            "Run locally with Docker Compose and keep all API secrets outside source control.",
        ]
    )
    r.body(
        "The academic implementation intentionally excludes a browser user interface, billing, production-grade user authentication, raw audio bridging, and deployment to a paid cloud account. These are documented extension points rather than hidden gaps. This scope keeps the project executable and explainable while demonstrating the core backend architecture."
    )

    r.page("1.3 Development methodology and originality", level=2)
    r.body(
        "Development followed an incremental vertical-slice approach. The repository was first divided into three Maven modules. Each module then received a minimal executable Spring Boot application, domain model, persistence boundary, service layer, and controller. Cross-module interactions were introduced only after the domain types compiled. Unit tests were added around decisions that are easy to regress: time-window evaluation, retry delay calculation, CSV quoting, service mapping, and AI provider selection."
    )
    r.body(
        "Two earlier applications supplied by the author were inspected only for architectural reference, including the use of provider factories, retry strategies, scheduler locking, and callback processing. The submitted code uses a new package structure, new data model, new controllers, new algorithms, and new documentation. No source file from the reference projects is copied into this repository. Third-party documentation is acknowledged in the references section."
    )
    r.body(
        "Git history should be presented as meaningful milestones rather than a single final snapshot. Recommended commits separate the initial Maven setup, agent APIs, campaign scheduling, calling integration, tests, documentation, and report artifacts. This makes the evolution understandable to reviewers and supports the course requirement for periodic commits."
    )

    r.page("2. Requirement Gathering")
    r.heading("2.1 Stakeholders and user roles")
    r.body(
        "Requirement gathering began by converting the narrative workflow into actors and state transitions. The administrator owns configuration quality; the campaign operator owns lead quality and timing; the telephony provider owns PSTN connection events; and the AI provider owns conversational inference. The platform itself is responsible for validation, orchestration, retry safety, and state visibility."
    )
    r.table(
        "Stakeholder requirements",
        ["Stakeholder", "Need", "System response"],
        [
            [
                "Administrator",
                "Configure an agent without code changes",
                "Validated agent API and provider enum",
            ],
            [
                "Campaign operator",
                "Upload and monitor leads",
                "CSV import, retry queue, analytics",
            ],
            [
                "Lead / call recipient",
                "Calls only in acceptable windows",
                "Time-zone and daily-window checks",
            ],
            [
                "Reviewer / developer",
                "Run safely without paid APIs",
                "Providers disabled by default; Docker infrastructure",
            ],
            [
                "Operations team",
                "Diagnose a live call",
                "Redis session identifier and provider call ID",
            ],
        ],
        [1.5, 2.1, 2.7],
    )

    r.page("2.2 Functional requirements", level=2)
    r.table(
        "Functional requirements",
        ["ID", "Requirement", "Priority"],
        [
            ["FR-01", "Create and retrieve agent configuration", "Must"],
            ["FR-02", "Activate an agent after configuration", "Must"],
            ["FR-03", "Create and activate a campaign", "Must"],
            ["FR-04", "Import leads through JSON and CSV", "Must"],
            ["FR-05", "Queue due leads and enforce calling windows", "Must"],
            ["FR-06", "Calculate bounded retries for failed outcomes", "Must"],
            ["FR-07", "Initiate an outbound Exotel call", "Must"],
            ["FR-08", "Route the configured AI provider", "Must"],
            ["FR-09", "Store live session state with expiry", "Must"],
            ["FR-10", "Expose campaign analytics", "Must"],
            ["FR-11", "Accept inbound-call mappings", "Could"],
            ["FR-12", "Provide a graphical dashboard", "Future"],
        ],
        [0.7, 4.6, 1.0],
    )
    r.body(
        "A functional requirement is considered implemented when a corresponding controller or service path exists and the core decision can be exercised without embedding credentials in code. Provider-specific network execution is protected by configuration flags. This prevents an evaluator from accidentally initiating a paid conversation or telephone call."
    )

    r.page("2.3 Non-functional requirements", level=2)
    r.table(
        "Non-functional requirements",
        ["Quality", "Requirement", "Design response"],
        [
            [
                "Security",
                "No committed credentials or client-exposed provider keys",
                "Environment variables and .env exclusion",
            ],
            [
                "Reliability",
                "No unbounded retries or immortal sessions",
                "Maximum attempts, capped delay, Redis TTL",
            ],
            [
                "Scalability",
                "Campaign scanning must not require full collection scans",
                "Redis due-lead sorted set",
            ],
            [
                "Maintainability",
                "Providers must be replaceable",
                "Gateway and strategy interfaces",
            ],
            [
                "Auditability",
                "Business outcomes remain durable",
                "MongoDB lead status and attempt counters",
            ],
            [
                "Portability",
                "Local review requires minimal setup",
                "Java, Maven, Docker Compose",
            ],
            [
                "Privacy",
                "Avoid durable raw live-session media",
                "Calling module persists only Redis metadata",
            ],
        ],
        [1.2, 2.6, 2.5],
    )
    r.body(
        "The design prioritises correctness of control state over maximum throughput. The scheduler currently processes fifty due lead identifiers per iteration. This batch size is explicit and can be tuned after load measurement. Production requirements would additionally include service-level objectives, distributed tracing, regional data residency, consent records, and formal retention rules."
    )

    r.page("2.4 Use cases and acceptance scenarios", level=2)
    r.table(
        "Core use cases",
        ["Use case", "Precondition", "Successful outcome"],
        [
            [
                "Create agent",
                "Administrator has valid provider details",
                "DRAFT agent stored and cacheable",
            ],
            [
                "Activate campaign",
                "Dates, times, agent, and retry policy supplied",
                "ACTIVE campaign accepts dispatch",
            ],
            [
                "Import leads",
                "CSV has phone_number header",
                "Valid rows saved and queued",
            ],
            [
                "Dispatch lead",
                "Lead due and inside local window",
                "Call request sent and attempt incremented",
            ],
            [
                "Retry lead",
                "Callback indicates failure/no answer",
                "Next attempt scheduled or exhausted",
            ],
            [
                "Inspect analytics",
                "Campaign exists",
                "Totals and outcome counts returned",
            ],
        ],
        [1.5, 2.25, 2.55],
    )
    r.body(
        "A negative acceptance scenario is equally important: a lead due at 20:00 local time for a campaign ending at 18:00 must not be called. The scheduler requeues it for later evaluation rather than dropping it. A lead that has reached maxAttempts becomes EXHAUSTED, making the terminal outcome explicit and preventing an infinite loop."
    )

    r.page("3. System Architecture")
    r.figure("architecture.png", "Three-module platform architecture")
    r.body(
        "The architecture uses independently executable Spring Boot modules within one Maven reactor. This balances separation with submission simplicity: reviewers can build everything from the root but start only the service they are examining. Each service owns its domain classes and repository boundary; no module imports another module's Java classes. Cross-service communication uses versioned HTTP endpoints and small request records."
    )
    r.body(
        "MongoDB is shared at infrastructure level in the local environment but collections are owned logically by services. Redis supports three distinct patterns: read-through caching, a sorted set ordered by due epoch milliseconds, and typed live-session values with expiry. Keeping these patterns separate by key prefix avoids accidental coupling."
    )

    r.page("3.2 End-to-end outbound workflow", level=2)
    r.figure("outbound-sequence.png", "Outbound call processing sequence")
    r.body(
        "The scheduler removes a bounded batch of due identifiers from the Redis sorted set. It loads each lead and campaign from MongoDB, checks the campaign time window using ZoneId, increments the attempt counter, and dispatches a small outbound-call request. Calling-service retrieves the current agent configuration, asks the provider router to bootstrap the correct AI mode, requests Exotel to connect the call, and stores the combined live session for three hours."
    )
    r.body(
        "Exotel status callbacks carry the custom session identifier. Calling-service maps provider-specific strings into the platform's CallStatus enum and notifies campaign-management for terminal outcomes. Failed and unanswered results reuse the campaign retry policy; completed calls contribute to answered analytics. This callback-driven flow avoids holding an HTTP request open for the duration of a call."
    )

    r.page("3.3 Third-party integration boundaries", level=2)
    r.body(
        "ExotelGateway is the only class that knows the telephony URL, Basic Authentication credentials, form encoding, account SID, callback URL, and response shape. When EXOTEL_ENABLED is false, it returns a local provider identifier. This supports demonstrations and unit tests while preserving the exact location for production integration."
    )
    r.body(
        "AI provider selection uses AgentManagementClient, AiProviderRouter, and three provider implementations. OpenAiRealtimeProvider produces a realtime session reference for the media bridge. ElevenAgentsProvider validates externalAgentId and optionally obtains a short-lived signed WebSocket URL through the official ElevenLabs endpoint. OpenAiChatCompletionProvider represents the pipelined STT -> LLM -> TTS mode. A production media bridge would consume these bootstrap descriptors and stream audio frames bidirectionally."
    )
    r.body(
        "Network calls are deliberately not spread through controllers. This permits retries, circuit breakers, observability, and provider-specific security policies to be added at one boundary. It also allows fake gateways to be injected during tests."
    )

    r.page("3.4 State ownership and consistency", level=2)
    r.figure("data-model.png", "Persistence and Redis key model")
    r.body(
        "Durable and ephemeral data are separated according to recovery needs. If Redis is restarted, agent cache entries can be reconstructed from MongoDB and due lead entries can be repopulated from PENDING leads. Active calls may lose in-memory context, which is an accepted limitation of the academic build; production would use Redis persistence, replication, and provider reconciliation."
    )
    r.body(
        "The campaign module updates attempt state before dispatch. This prevents an immediate duplicate scheduler pass from treating a lead as untouched. A production version should add an idempotency key composed of campaignId, leadId, and attempt number to both the calling request and provider gateway. Callback processing should similarly store the last provider event identifier to reject duplicates."
    )

    r.page("4. Class Design")
    r.heading("4.1 Agent-management classes")
    r.body(
        "AgentConfiguration is the aggregate root for an AI agent. It contains the provider enum, lifecycle status, system prompt, first message, model identifiers, voice identifier, tool definitions, and provider-specific settings. ToolDefinition stores a name, description, and JSON-like input schema. Spring Data optimistic versioning is represented by @Version, enabling later conflict detection when multiple administrators edit an agent."
    )
    r.body(
        "AgentController handles transport validation. AgentService maps requests, owns lifecycle transitions, and applies cache annotations. AgentRepository is a Spring Data MongoRepository. This Controller -> Service -> Repository flow keeps persistence logic out of the HTTP layer and mirrors a conventional layered architecture that is easy to review and extend."
    )

    r.page("4.2 Campaign-management classes", level=2)
    r.body(
        "Campaign owns its date range, local daily window, time zone, caller number, selected agent, status, and RetryPolicy. The isCallableAt method is domain logic: it converts an Instant into the campaign ZoneId and evaluates date, time, and active status together. Lead owns campaign identity, contact details, arbitrary import attributes, outcome status, attempt count, and next/last attempt timestamps."
    )
    r.body(
        "RetryQueue hides Redis sorted-set commands. CampaignService performs validation, lead creation, attempt transitions, retry decisions, and analytics aggregation. LeadCsvImporter isolates file parsing and returns both accepted and rejected row counts. DueLeadScheduler is an application coordinator rather than a domain object: every fifteen seconds it consumes up to fifty due identifiers and delegates decisions to services."
    )

    r.page("4.3 Calling-service classes", level=2)
    r.body(
        "CallOrchestrator is the central application service for call initiation and status change. LiveSessionStore owns typed Redis serialization. ExotelGateway and CampaignResultNotifier own external calls. AgentManagementClient loads the current agent snapshot. AiProviderRouter selects one of the provider implementations by declared support rather than a controller switch statement."
    )
    r.body(
        "LiveCallSession is an immutable record. Each callback produces a new record with the mapped status while preserving identity, telephone numbers, provider identifiers, start time, and expiry. Immutability reduces partial-update errors in the transient state model and makes the transition visible in code."
    )

    r.page("4.4 Important design patterns", level=2)
    r.table(
        "Design patterns",
        ["Pattern", "Location", "Benefit"],
        [
            [
                "Strategy",
                "AI provider implementations and retry policy",
                "Provider or algorithm changes stay local",
            ],
            [
                "Gateway / Adapter",
                "ExotelGateway, AgentManagementClient",
                "External API details are isolated",
            ],
            [
                "Repository",
                "Mongo repositories and LiveSessionStore",
                "Storage access is replaceable",
            ],
            [
                "Application Service",
                "AgentService, CampaignService, CallOrchestrator",
                "Use-case orchestration is centralised",
            ],
            [
                "Immutable value object",
                "RetryPolicy and request/response records",
                "Safer validation and transfer",
            ],
            [
                "Cache-aside",
                "AgentService cache annotations",
                "Fast repeated agent reads",
            ],
        ],
        [1.35, 2.5, 2.55],
    )
    r.body(
        "These patterns are applied where they reduce coupling; the project does not add interfaces to every class. Repository interfaces are provided by Spring Data, while small deterministic domain methods remain concrete. This keeps the code understandable for academic review."
    )

    r.page("5. Database Schema Design")
    r.heading("5.1 MongoDB collections")
    r.table(
        "Agent document fields",
        ["Field", "Type", "Purpose"],
        [
            ["id", "String", "Document identity"],
            ["provider", "Enum", "AI execution mode"],
            ["systemPrompt", "String", "Conversation policy"],
            ["firstMessage", "String", "Opening utterance"],
            ["model/sttModel/ttsModel", "String", "Model selections"],
            ["tools", "Array", "Callable tool schemas"],
            ["providerSettings", "Map", "Provider-specific non-secret settings"],
            ["status/version", "Enum/Long", "Lifecycle and optimistic concurrency"],
        ],
        [1.8, 1.2, 3.4],
    )
    r.body(
        "The agent collection uses a document structure because tools and provider settings are naturally nested and vary by provider. Secret API keys are not fields in this collection. A recommended index is {status:1, updatedAt:-1}; name can receive a case-insensitive index if search is added."
    )

    r.page("5.2 Campaign and lead documents", level=2)
    r.table(
        "Campaign document fields",
        ["Field", "Purpose"],
        [
            ["agentId", "References the selected active agent"],
            ["callerPhoneNumber", "Verified Exotel caller identifier"],
            ["startDate/endDate", "Inclusive campaign date boundary"],
            ["dailyStartTime/dailyEndTime", "Local daily calling window"],
            ["timezone", "IANA zone used for evaluation"],
            ["retryPolicy", "Maximum attempts and backoff parameters"],
            ["status", "Draft, active, paused, completed, archived"],
        ],
        [2.2, 4.2],
    )
    r.table(
        "Lead document fields",
        ["Field", "Purpose"],
        [
            ["campaignId", "Owning campaign"],
            ["phoneNumber/name", "Lead identity and destination"],
            ["attributes", "Additional CSV columns"],
            ["status", "Current workflow outcome"],
            ["attempts", "Number of dispatch attempts"],
            ["nextAttemptAt/lastAttemptAt", "Scheduling and audit timestamps"],
        ],
        [2.2, 4.2],
    )

    r.page("5.3 Redis structures and expiry", level=2)
    r.table(
        "Redis key catalogue",
        ["Key pattern", "Data type", "Lifetime / score", "Recovery"],
        [
            ["agent-config::{id}", "JSON cache", "30-minute TTL", "Reload MongoDB"],
            [
                "campaign:due-leads",
                "Sorted set",
                "Epoch-ms score",
                "Rebuild from pending leads",
            ],
            [
                "live-call::{uuid}",
                "JSON value",
                "3-hour TTL",
                "Provider reconciliation",
            ],
            ["scheduler-lock::{name}", "String", "Short TTL (future)", "Allow expiry"],
        ],
        [2.0, 1.1, 1.7, 1.7],
    )
    r.body(
        "The sorted set is appropriate because rangeByScore retrieves only work that is due. It avoids scanning every lead document at each scheduler interval. Removal occurs when a batch is claimed. A distributed production scheduler should claim entries atomically with a Lua script or move them to a processing set so a crash between claim and dispatch is recoverable."
    )

    r.page("5.4 Consistency, indexing, and retention", level=2)
    r.body(
        "MongoDB and Redis are not updated in one transaction. The design therefore uses recoverable state transitions. MongoDB remains the source of truth for lead outcomes, while Redis is a scheduling accelerator. A reconciliation job can query PENDING leads whose nextAttemptAt is in the past and reinsert missing sorted-set members. This is more practical than attempting a distributed transaction across the two stores."
    )
    r.bullets(
        [
            "Create a compound lead index on campaignId + status + nextAttemptAt.",
            "Create a campaign index on status + endDate for lifecycle processing.",
            "Retain campaign outcome aggregates according to business policy; avoid retaining raw audio by default.",
            "Encrypt MongoDB and Redis traffic in production and enable managed backups.",
            "Apply TTL only to transient Redis keys, never to authoritative campaign or lead documents.",
        ]
    )

    r.page("6. Feature Development Process")
    r.heading("6.1 Agent creation workflow")
    r.body(
        "Agent creation starts with a validated POST request. The controller rejects missing name, provider, prompt, first message, or model. AgentService maps the request into AgentConfiguration with DRAFT status and writes it to MongoDB. The saved value is placed in the agent-config cache. A separate activation endpoint makes lifecycle intent explicit, preventing partially configured agents from being treated as ready."
    )
    r.body(
        "Provider settings are intentionally flexible but non-secret. For ELEVEN_AGENTS, externalAgentId identifies the corresponding remote agent. For OpenAI modes, the model and optional voice pipeline models are first-class fields. Tool definitions use a JSON-schema-like input map so an agent can describe callbacks without coupling the database to a fixed set of tools."
    )

    r.page("6.2 Campaign creation and lead intake", level=2)
    r.body(
        "Campaign creation validates chronological ordering before persistence. Activation is a distinct operation. Leads can be submitted individually as JSON or imported through multipart CSV. The importer requires phone_number, treats name as optional, and preserves remaining columns as attributes. Quoted commas and escaped quotes are handled without adding a large parsing dependency."
    )
    r.body(
        "Every accepted lead receives nextAttemptAt = now and is inserted into the Redis due queue. Invalid rows are reported with line numbers; they do not prevent valid rows in the same file from being accepted. Production intake should add E.164 validation, deduplication keys, consent flags, file-size limits, antivirus scanning, and background processing for very large uploads."
    )

    r.page("6.3 Retry scheduling feature", level=2)
    r.body(
        "RetryPolicy calculates delay = initialDelayMinutes x multiplier^(attemptsCompleted - 1). The result is capped at maxDelayMinutes and the lead is never retried after maxAttempts. For example, a policy of 10 minutes, multiplier 2, maximum delay 60, and five attempts yields 10, 20, 40, and 60 minute waits. This provides progressively more spacing without an unbounded delay."
    )
    r.body(
        "When a terminal callback is NO_ANSWER or FAILED, CampaignService evaluates the attempt count. Eligible leads return to PENDING, receive a new nextAttemptAt, and re-enter the sorted set. Otherwise the status becomes EXHAUSTED. ANSWERED leads remain terminal. The algorithm is tested for both exponential progression and maximum-delay capping."
    )
    r.table(
        "Failure handling policy",
        ["Outcome", "Retry?", "Next state"],
        [
            ["COMPLETED / ANSWERED", "No", "ANSWERED"],
            ["NO_ANSWER below max", "Yes", "PENDING with nextAttemptAt"],
            ["FAILED below max", "Yes", "PENDING with nextAttemptAt"],
            ["NO_ANSWER/FAILED at max", "No", "EXHAUSTED"],
            ["DO_NOT_CALL", "No", "DO_NOT_CALL"],
        ],
        [2.0, 1.1, 3.3],
    )

    r.page("6.4 Live call session feature", level=2)
    r.body(
        "The calling module intentionally has no MongoDB dependency. CallOrchestrator creates a UUID, loads the agent snapshot, bootstraps the AI provider, asks Exotel to initiate the telephone call, and writes LiveCallSession to Redis with a three-hour TTL. The session stores identifiers and routing state, not raw audio or API keys."
    )
    r.body(
        "Callback mapping normalises provider strings such as ringing, in-progress, completed, no-answer, and busy into CallStatus. Terminal outcomes are sent back to campaign-management. A GET endpoint exposes the current session without mutating it, which is useful for diagnostics during an active call."
    )

    r.page("6.5 Campaign analytics feature", level=2)
    r.body(
        "The analytics endpoint computes total leads, attempted leads, answered leads, no-answer leads, and pending leads from durable lead records. This makes the feature correct even if transient Redis state expires. The current implementation performs an in-memory aggregation for clarity. At higher scale, MongoDB aggregation pipelines or incrementally maintained campaign counters should replace it."
    )
    r.body(
        "A dashboard can derive answer rate as answered / attempted and completion rate as terminal / total. Further metrics should distinguish provider API failure, invalid number, busy, machine detection, short hang-up, transfer, average duration, cost, latency, and AI evaluation. These outcomes require richer callback and post-call data than the academic core stores."
    )

    r.page("7. API Design")
    r.table(
        "REST API catalogue",
        ["Method", "Path", "Purpose"],
        [
            ["POST", "/api/v1/agents", "Create agent"],
            ["GET", "/api/v1/agents/{id}", "Read agent"],
            ["POST", "/api/v1/agents/{id}/activate", "Activate agent"],
            ["POST", "/api/v1/campaigns", "Create campaign"],
            ["POST", "/api/v1/campaigns/{id}/activate", "Activate campaign"],
            ["POST", "/api/v1/campaigns/{id}/leads", "Add one lead"],
            ["POST", "/api/v1/campaigns/{id}/leads/import", "Import CSV"],
            ["GET", "/api/v1/campaigns/{id}/analytics", "Campaign metrics"],
            ["POST", "/api/v1/calls/outbound", "Start call"],
            ["POST", "/api/v1/calls/exotel/status", "Provider callback"],
            ["GET", "/api/v1/calls/{sessionId}", "Inspect live session"],
        ],
        [0.8, 3.3, 2.3],
    )
    r.body(
        "All public paths are versioned with /api/v1 so a future incompatible representation can coexist. Request records use Jakarta validation annotations and domain services enforce cross-field rules. HTTP 201 is returned for newly created resources. The campaign module returns structured 400 responses for validation and illegal arguments."
    )

    r.page("7.2 Validation, errors, and compatibility", level=2)
    r.body(
        "Transport validation catches blank fields before service execution. Domain validation checks date ordering and provider-specific configuration. Enum values make accepted states explicit and prevent inconsistent spellings in storage. Provider callbacks are mapped at the boundary instead of leaking external strings into campaign state."
    )
    r.body(
        "Production APIs should add RFC 9457 Problem Details, correlation IDs, pagination, idempotency headers, authentication, role-based authorisation, and OpenAPI documentation. Backward compatibility should be preserved by adding optional fields and new endpoints rather than silently changing existing meanings."
    )

    r.page("8. Performance and Reliability")
    r.heading("8.1 Cache and scheduling optimisation")
    r.body(
        "Agent configuration is read for each live call but changes far less often than it is read. Redis caching reduces MongoDB reads on this path, with a thirty-minute expiry and explicit update on create/activate. The due-lead sorted set changes scheduler complexity from inspecting the entire lead collection to retrieving a bounded range by score."
    )
    r.body(
        "No fabricated latency benchmark is claimed because the external providers, network conditions, and deployment environment were not available for controlled measurement. The optimisation is justified by access-pattern complexity and should be validated in production using p50, p95, and p99 latency, MongoDB query counts, Redis command latency, and calls initiated per minute."
    )

    r.page("8.2 Idempotency and concurrency", level=2)
    r.body(
        "Multiple service instances introduce duplicate-work risk. The reference architecture uses a short-lived Redis scheduler lock and an atomic due-lead claim. The academic build removes claimed identifiers before dispatch and increments attempt state, which demonstrates the flow but cannot guarantee exactly-once delivery during a process crash."
    )
    r.body(
        "A production design should implement at-least-once delivery with idempotent consumers. Each attempt receives a deterministic idempotency key. Calling-service stores that key before contacting Exotel, and callbacks are deduplicated by provider event ID. A processing sorted set with visibility timeout allows abandoned claims to be recovered."
    )

    r.page("8.3 Failure modes and recovery", level=2)
    r.table(
        "Operational failure modes",
        ["Failure", "Current behaviour", "Production enhancement"],
        [
            [
                "MongoDB unavailable",
                "Request fails",
                "Retry + circuit breaker + readiness",
            ],
            [
                "Redis unavailable",
                "Cache/queue/session operation fails",
                "Cluster, persistence, fallback reconciliation",
            ],
            [
                "Exotel timeout",
                "Call initiation fails",
                "Idempotent retry with bounded policy",
            ],
            [
                "Duplicate callback",
                "State may be written again",
                "Provider event deduplication",
            ],
            [
                "Agent service unavailable",
                "Call cannot bootstrap",
                "Short cache and circuit breaker",
            ],
            [
                "Service crash after claim",
                "Lead may need reconciliation",
                "Visibility timeout / message broker",
            ],
        ],
        [1.5, 2.0, 2.9],
    )

    r.page("9. Security and Privacy")
    r.table(
        "Security controls",
        ["Threat", "Implemented control", "Required production control"],
        [
            [
                "Credential disclosure",
                ".env ignored; environment configuration",
                "Secret manager and rotation",
            ],
            [
                "Unplanned paid calls",
                "Provider execution disabled by default",
                "Approval workflow and quotas",
            ],
            [
                "Callback forgery",
                "Narrow callback endpoint",
                "Exotel signature/IP verification",
            ],
            ["Unauthorized administration", "Not in academic scope", "OIDC + RBAC"],
            [
                "Sensitive lead exposure",
                "No secrets in logs by design",
                "Phone masking, audit logs, field encryption",
            ],
            ["Redis session theft", "TTL limits lifetime", "TLS, ACLs, private subnet"],
        ],
        [1.45, 2.15, 2.8],
    )
    r.body(
        "Telephone numbers are personal data. A production platform must document lawful basis and consent, honour do-not-call requests, restrict call windows by jurisdiction, minimise retention, and provide deletion/export workflows. Raw audio and transcripts require separate consent and retention treatment. The submitted system avoids persisting raw live audio and keeps API credentials outside repositories."
    )

    r.page("9.2 Threat model and secure integration", level=2)
    r.body(
        "The primary trust boundaries are the public admin API, provider callback endpoints, inter-service HTTP, Redis/MongoDB connections, and outbound third-party APIs. Every boundary should use TLS in deployment. Admin requests require identity and least-privilege roles. Service-to-service calls require workload identity or mTLS. Callback bodies require provider authenticity verification before state changes."
    )
    r.body(
        "Prompt and tool configuration can also be an attack surface. Tool URLs should be allowlisted, schemas validated, output lengths bounded, and sensitive headers injected server-side. Dynamic variables from lead attributes must be escaped before prompt interpolation. Provider-supplied URLs, including signed WebSocket URLs, should never be logged or returned to unauthorised clients."
    )

    r.page("10. Testing and Validation")
    r.heading("10.1 Automated testing strategy")
    r.body(
        "The Maven reactor executes tests in all three modules. Tests favour deterministic domain behaviour and do not require MongoDB, Redis, Exotel, OpenAI, or ElevenLabs. Mockito isolates AgentRepository in the service mapping test. This keeps the test suite fast enough for every commit while demonstrating that the main decision points compile and behave as intended."
    )
    r.table(
        "Automated test results",
        ["Module", "Test focus", "Tests", "Result"],
        [
            ["agent-management", "Request-to-domain mapping", 1, "Pass"],
            ["campaign-management", "Retry delay, time window, CSV quoting", 6, "Pass"],
            ["calling-service", "AI provider routing and rejection", 2, "Pass"],
            ["Total", "Maven reactor", 9, "BUILD SUCCESS"],
        ],
        [1.65, 2.75, 0.7, 1.1],
    )
    r.body(
        "The latest verified command completed with BUILD SUCCESS on Java 21 and Spring Boot 3.4.3. Future integration tests should use Testcontainers for MongoDB and Redis, MockWebServer or WireMock for providers, and contract tests for the campaign/calling boundary."
    )

    r.page("10.2 Test catalogue and acceptance validation", level=2)
    r.bullets(
        [
            "Agent creation maps provider, prompt, model, and identity fields.",
            "Retry attempt one returns initial delay; later attempts grow exponentially and cap at maximum.",
            "An active campaign accepts an instant inside its IANA-zone window.",
            "A paused campaign and an instant outside daily hours are rejected.",
            "CSV parser retains commas in quotes and unescapes doubled quotation marks.",
            "Provider router selects OpenAI Realtime and rejects unsupported provider names.",
        ]
    )
    r.body(
        "Manual acceptance should additionally start MongoDB and Redis through Docker Compose, run all services, create and activate an agent and campaign, import sample leads, and verify the due-lead key and live-call key in Redis. Paid provider flags should remain false unless test accounts and approved destination numbers are available."
    )

    r.page("11. Deployment Flow")
    r.figure("deployment.png", "Reference cloud deployment")
    r.body(
        "Local deployment uses Docker Compose for MongoDB 7 and Redis 7, while the three Spring Boot services run as separate Java processes. In a cloud deployment each service would be packaged as a container and deployed independently behind an application load balancer or API gateway. MongoDB Atlas and a managed Redis service remove operational burden and provide encryption, backups, replication, and monitoring."
    )

    r.page("11.2 AWS-oriented deployment mapping", level=2)
    r.body(
        "An AWS implementation can place an Application Load Balancer in public subnets and the three services on ECS Fargate or Elastic Beanstalk in private subnets. Security groups permit inbound application traffic only from the load balancer and data-store traffic only from service groups. NAT gateways provide controlled outbound access to Exotel, OpenAI, and ElevenLabs."
    )
    r.body(
        "Secrets Manager stores provider credentials and injects them at runtime. CloudWatch collects structured logs, metrics, and alarms. Route 53 and ACM provide DNS and TLS. Managed Redis can be implemented with ElastiCache, while MongoDB Atlas can be connected through private networking. The callback endpoint must have a stable public HTTPS URL and provider verification controls."
    )

    r.page("11.3 Continuous delivery and observability", level=2)
    r.body(
        "A CI pipeline should run mvn test, static analysis, secret scanning, dependency vulnerability checks, and container image scanning on every pull request. Successful main-branch builds publish versioned images. Deployment proceeds agent-management, campaign-management, then calling-service with health checks and rollback thresholds."
    )
    r.bullets(
        [
            "Metrics: due queue depth, calls started, provider errors, callback lag, retry rate, answer rate, active sessions.",
            "Logs: JSON format with correlation ID, campaign ID, lead ID, masked phone, session ID, and provider call ID.",
            "Traces: propagate traceparent across inter-service calls and annotate third-party latency.",
            "Alerts: stalled queue, callback error rate, Redis memory pressure, MongoDB latency, and high failed-call ratio.",
        ]
    )

    r.page("12. Technologies Used")
    r.table(
        "Technology selection",
        ["Technology", "Use", "Reason"],
        [
            ["Java 21", "Language", "Strong typing, records, mature ecosystem"],
            [
                "Spring Boot 3.4.3",
                "Service framework",
                "Web, validation, configuration, testing",
            ],
            [
                "Spring Data MongoDB",
                "Durable persistence",
                "Document mapping and repositories",
            ],
            [
                "Spring Data Redis",
                "Cache, queue, sessions",
                "TTL and sorted-set operations",
            ],
            ["MongoDB 7", "Agents, campaigns, leads", "Flexible nested documents"],
            ["Redis 7", "Ephemeral and scheduled state", "Low latency and expiry"],
            ["Maven", "Multi-module build", "Single reactor and dependency management"],
            ["Docker Compose", "Local infrastructure", "Repeatable reviewer setup"],
        ],
        [1.8, 2.0, 2.6],
    )
    r.body(
        "Exotel supplies the telephony control plane. OpenAI Realtime supports low-latency multimodal conversation, ElevenLabs Agents supplies a managed conversational voice path, and OpenAI chat completion with ElevenLabs STT/TTS represents a composable pipeline. Adapters protect the domain model from provider changes."
    )

    r.page("13. Conclusion")
    r.heading("13.1 Key takeaways")
    r.body(
        "The project demonstrates that AI voice campaigns are primarily an orchestration and state-management problem, not only an AI API call. Separating durable agent/campaign records from transient call sessions makes recovery rules explicit. Time-zone aware scheduling, bounded retries, callback mapping, and provider isolation are necessary for a system that can be reasoned about and safely extended."
    )
    r.body(
        "The implementation applies Spring Boot modularity, MongoDB document modelling, Redis caching and sorted sets, strategy routing, gateway isolation, validation, Docker-based local infrastructure, and unit testing. The resulting repository is deliberately transparent: external execution is disabled by default, limitations are documented, and no benchmark or production guarantee is fabricated."
    )

    r.page("13.2 Limitations and future improvement", level=2)
    r.body(
        "The current repository is a strong backend foundation but not a complete production call centre. It does not stream audio between Exotel and the AI provider, authenticate administrators, verify callbacks, execute a distributed queue protocol, store detailed call records, or deploy a dashboard. Analytics are computed from the current lead collection rather than an optimised aggregation pipeline."
    )
    r.body(
        "The next implementation phase should add Spring Security with OIDC, a message broker, atomic Redis claims, provider circuit breakers, WebSocket media bridging, transcript and recording governance, OpenAPI documentation, Testcontainers integration suites, and a frontend. These extensions fit the existing boundaries without merging the three modules."
    )

    r.page("References")
    for reference in [
        "Spring. Spring Boot Reference Documentation. https://docs.spring.io/spring-boot/ (accessed 02 August 2026).",
        "MongoDB. MongoDB Manual: Data Modeling and Indexes. https://www.mongodb.com/docs/manual/ (accessed 02 August 2026).",
        "Redis. Redis Documentation: Sorted Sets and Key Expiration. https://redis.io/docs/latest/ (accessed 02 August 2026).",
        "OpenAI. Realtime API Reference. https://platform.openai.com/docs/api-reference/realtime (accessed 02 August 2026).",
        "ElevenLabs. ElevenAgents WebSocket and Signed URL Documentation. https://elevenlabs.io/docs/eleven-agents/libraries/web-sockets (accessed 02 August 2026).",
        "Exotel. Developer API Documentation. https://developer.exotel.com/ (accessed 02 August 2026).",
        "Fowler, Martin. Patterns of Enterprise Application Architecture. Addison-Wesley, 2002.",
        "Newman, Sam. Building Microservices, 2nd edition. O'Reilly Media, 2021.",
    ]:
        r.body(reference)

    r.page("Appendix A - API Examples")
    r.heading("A.1 Create an agent")
    r.body(
        'POST /api/v1/agents with JSON fields name, description, provider, systemPrompt, firstMessage, model, optional sttModel, ttsModel, voiceId, tools, and providerSettings. A valid ELEVEN_AGENTS configuration includes {"externalAgentId":"agent_..."} in providerSettings. The response is the stored DRAFT configuration with generated identity and optimistic version metadata.'
    )
    r.heading("A.2 Create a campaign")
    r.body(
        'POST /api/v1/campaigns includes agentId, callerPhoneNumber, inclusive startDate/endDate, dailyStartTime/dailyEndTime, timezone, and retryPolicy. Example policy: {"maxAttempts":4,"initialDelayMinutes":15,"multiplier":2.0,"maxDelayMinutes":240}. Activate using POST /api/v1/campaigns/{id}/activate.'
    )
    r.heading("A.3 Import leads")
    r.body(
        "POST multipart form data to /api/v1/campaigns/{id}/leads/import using part name file. The first row must include phone_number and may include name plus any custom columns. The response reports imported, rejected, and row-level errors."
    )

    r.page("Appendix B - Data Dictionary")
    r.table(
        "Configuration variables",
        ["Variable", "Default", "Purpose"],
        [
            [
                "MONGODB_URI",
                "mongodb://localhost:27017/voice_platform",
                "Durable database",
            ],
            ["REDIS_HOST / REDIS_PORT", "localhost / 6379", "Redis connection"],
            ["EXOTEL_ENABLED", "false", "Permit paid telephony request"],
            ["EXOTEL_SID/API_KEY/API_TOKEN", "empty", "Exotel authentication"],
            ["AI_PROVIDERS_REMOTE_ENABLED", "false", "Permit remote AI bootstrap"],
            ["OPENAI_API_KEY", "empty", "OpenAI server credential"],
            ["ELEVENLABS_API_KEY", "empty", "ElevenLabs server credential"],
            ["CALLING_SERVICE_ENABLED", "false", "Campaign-to-calling dispatch"],
            ["CAMPAIGN_SERVICE_ENABLED", "false", "Terminal result notification"],
        ],
        [2.4, 1.4, 2.5],
    )
    r.body(
        "The safe defaults are intentional. A reviewer can start the repository without credentials, create domain records, and execute tests. Integration flags must be enabled only after corresponding service URLs and credentials are configured."
    )

    r.page("Appendix C - Test Catalogue")
    r.table(
        "Detailed test cases",
        ["ID", "Given", "When", "Expected"],
        [
            [
                "T-01",
                "Agent create request",
                "Service maps request",
                "Fields preserved",
            ],
            ["T-02", "Retry attempt 1", "Delay calculated", "Initial delay"],
            ["T-03", "Retry attempt 10", "Delay calculated", "Capped maximum"],
            ["T-04", "Active campaign inside window", "isCallableAt", "true"],
            ["T-05", "Active campaign after hours", "isCallableAt", "false"],
            ["T-06", "Paused campaign inside hours", "isCallableAt", "false"],
            ["T-07", "Quoted CSV", "parseLine", "Comma retained"],
            ["T-08", "Realtime agent", "Router bootstrap", "Realtime provider"],
            [
                "T-09",
                "Unknown provider",
                "Router bootstrap",
                "IllegalArgumentException",
            ],
        ],
        [0.65, 2.0, 1.6, 2.1],
    )

    r.page("Appendix D - Operations Runbook")
    r.bullets(
        [
            "Copy .env.example to .env and fill only required credentials.",
            "Run docker compose up -d and confirm MongoDB 27017 and Redis 6379 are healthy.",
            "Run mvn test with Java 21 before starting services.",
            "Start agent-management on 8081, campaign-management on 8082, and calling-service on 8083.",
            "Keep external provider flags false during local smoke tests.",
            "Create and activate an agent before creating a campaign.",
            "Inspect queue depth using the campaign:due-leads sorted-set cardinality.",
            "Inspect a live session only by UUID and avoid logging signed URLs.",
            "On provider failure, disable remote flags, preserve logs, and reconcile pending leads.",
        ]
    )
    r.body(
        "For shutdown, stop application processes first and then Docker infrastructure. MongoDB and Redis named volumes preserve local state. Do not include .env, provider credentials, target directories, or live lead exports in the submitted ZIP."
    )

    r.page("Appendix E - Future Roadmap")
    r.table(
        "Risk register",
        ["Risk", "Impact", "Mitigation / roadmap"],
        [
            ["Duplicate calls", "High", "Idempotency keys and atomic claims"],
            ["Provider outage", "High", "Circuit breaker and provider fallback"],
            [
                "Incorrect local-time call",
                "High",
                "Jurisdiction tests and holiday calendars",
            ],
            ["Credential leakage", "High", "Managed secrets and automated scanning"],
            [
                "Large CSV overload",
                "Medium",
                "Object storage and asynchronous ingestion",
            ],
            [
                "Analytics scan cost",
                "Medium",
                "Mongo aggregation and materialised counters",
            ],
            ["Redis session loss", "Medium", "Replication and provider reconciliation"],
            ["Prompt/tool abuse", "High", "Tool allowlists, schema validation, audit"],
        ],
        [1.6, 1.0, 3.8],
    )
    r.body(
        "The roadmap is prioritised by safety and recoverability. Authentication, callback verification, idempotency, and consent enforcement should precede higher-volume features. Audio bridging and dashboard work should follow once the control-plane state model is protected by integration tests and operational telemetry."
    )


def build(template, output, toc_pages):
    """Generate diagrams, copy the template, populate content, and save the final report."""
    DOCS.mkdir(exist_ok=True)
    make_diagrams()
    shutil.copy2(template, output)
    doc = Document(output)
    replace_placeholders(doc)
    clear_after(doc, "Table of Contents")
    section = doc.sections[0]
    section.left_margin = Inches(1.25)
    section.right_margin = Inches(1.25)
    section.top_margin = Inches(1)
    section.bottom_margin = Inches(1)
    section.different_first_page_header_footer = True
    if not section.footer.paragraphs:
        section.footer.add_paragraph()
    footer = section.footer.paragraphs[0]
    for run in footer.runs:
        run.text = ""
    add_page_number(footer)
    first_footer = section.first_page_footer
    first_paragraph = (
        first_footer.paragraphs[0]
        if first_footer.paragraphs
        else first_footer.add_paragraph()
    )
    for run in first_paragraph.runs:
        run.text = ""
    first_paragraph.alignment = WD_ALIGN_PARAGRAPH.LEFT
    font(
        first_paragraph.add_run(
            f"© The project report of {STUDENT_NAME} is approved, and it is acceptable in quality and form for publication electronically"
        ),
        10,
    )
    normal = doc.styles["Normal"]
    normal.font.name = "Times New Roman"
    normal.font.size = Pt(12)
    normal._element.rPr.rFonts.set(qn("w:ascii"), "Times New Roman")
    normal._element.rPr.rFonts.set(qn("w:hAnsi"), "Times New Roman")
    report = Report(doc, toc_pages)
    add_front_lists(report)
    add_content(report)
    alt_texts = [
        "WOOLF logo",
        "Scaler logo",
        "Three-module platform architecture",
        "Outbound call processing sequence",
        "Persistence and Redis key model",
        "Reference cloud deployment",
    ]
    for shape, alt_text in zip(doc.inline_shapes, alt_texts):
        shape._inline.docPr.set("descr", alt_text)
        shape._inline.docPr.set("title", alt_text)
    for drawing_property in doc._element.xpath(".//wp:docPr"):
        if not drawing_property.get("descr"):
            source_name = drawing_property.get("name", "")
            fallback = "WOOLF logo" if "image3" in source_name else "Scaler logo"
            drawing_property.set("descr", fallback)
            drawing_property.set("title", fallback)
    settings = doc.settings._element
    update = settings.find(qn("w:updateFields"))
    if update is None:
        update = OxmlElement("w:updateFields")
        settings.append(update)
    update.set(qn("w:val"), "true")
    doc.core_properties.title = "AI-Powered Voice Campaign Orchestration Platform"
    doc.core_properties.subject = "Applied Software Project Report"
    doc.core_properties.author = STUDENT_NAME
    doc.save(output)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--template", required=True, type=Path)
    parser.add_argument("--output", required=True, type=Path)
    parser.add_argument("--toc-json", type=Path)
    args = parser.parse_args()
    pages = (
        json.loads(args.toc_json.read_text())
        if args.toc_json and args.toc_json.exists()
        else {}
    )
    build(args.template, args.output, pages)
